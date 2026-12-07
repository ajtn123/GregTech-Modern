package com.gregtechceu.gtceu.client.bloom;

import com.gregtechceu.gtceu.client.util.TextureMetadataHelper;

import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.AABB;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * GT's own meshes of the block faces with bloom, one per chunk section.
 * <p>
 * Before 26.1 GT had two ways to collect these faces: a bloom chunk layer of its own (with Sodium) and a "safe mode"
 * that copied the faces into per-section buffers while a section was compiled. 26.1 has a fixed set of chunk layers,
 * so only the copying is left, for both vanilla's section compiler and Sodium's chunk mesher. While a section is
 * compiled on a worker thread, its faces with bloom are copied into a {@link Builder}; the finished mesh is handed to
 * the render thread, which uploads it and draws it into the bloom target.
 */
@ApiStatus.Internal
public final class BloomSectionMeshes {

    private static final AtomicLong BUILD_COUNTER = new AtomicLong();
    private static final ThreadLocal<@Nullable Builder> CURRENT = new ThreadLocal<>();
    private static final Queue<BuiltMesh> BUILT = new ConcurrentLinkedQueue<>();

    // render thread only
    private static final Long2ObjectOpenHashMap<SectionMesh> MESHES = new Long2ObjectOpenHashMap<>();
    private static final Long2LongOpenHashMap LATEST_BUILD = new Long2LongOpenHashMap();

    private BloomSectionMeshes() {}

    /**
     * Starts collecting the faces with bloom of a section on this thread; call {@link #end} when its compile ends.
     */
    public static void begin(long sectionNode) {
        if (!BloomShaderManager.isBloomActive()) {
            CURRENT.remove();
            return;
        }
        CURRENT.set(new Builder(sectionNode, BUILD_COUNTER.incrementAndGet()));
    }

    /**
     * @return the collector of the section compiled on this thread, or {@code null} if bloom is off
     */
    public static @Nullable Builder current() {
        return CURRENT.get();
    }

    /**
     * Ends collecting the faces of the section compiled on this thread.
     *
     * @param completed whether the compile completed; the faces of a cancelled or failed compile are dropped
     */
    public static void end(boolean completed) {
        Builder builder = CURRENT.get();
        CURRENT.remove();
        if (builder == null) return;

        if (!completed) {
            builder.close();
            return;
        }
        MeshData mesh = builder.bufferBuilder != null ? builder.bufferBuilder.build() : null;
        BUILT.add(new BuiltMesh(builder.sectionNode, builder.buildId, mesh, builder.bytes));
    }

    /**
     * Wraps a vanilla section compiler output so that it also copies the faces with bloom into the current section's
     * mesh.
     */
    public static BlockQuadOutput wrap(BlockQuadOutput output) {
        Builder builder = CURRENT.get();
        if (builder == null) return output;

        int[] ambientLights = new int[4];
        return (x, y, z, quad, instance) -> {
            output.put(x, y, z, quad, instance);
            builder.putIfBloom(x, y, z, quad, instance, ambientLights);
        };
    }

    /** Uploads the meshes compiled since the last frame. Render thread only. */
    static void uploadBuilt() {
        BuiltMesh built;
        while ((built = BUILT.poll()) != null) {
            long node = built.sectionNode();
            if (LATEST_BUILD.get(node) > built.buildId()) {
                // a later compile of this section was already uploaded
                built.close();
                continue;
            }
            LATEST_BUILD.put(node, built.buildId());

            SectionMesh old = MESHES.remove(node);
            if (old != null) old.close();

            MeshData mesh = built.mesh();
            if (mesh != null) {
                GpuBuffer vertexBuffer = RenderSystem.getDevice().createBuffer(
                        () -> "GT bloom section " + SectionPos.of(node), GpuBuffer.USAGE_VERTEX,
                        mesh.vertexBuffer());
                MESHES.put(node, new SectionMesh(node, vertexBuffer, mesh.drawState().indexCount()));
            }
            built.close();
        }
    }

    /** @return the uploaded meshes in the frustum. Render thread only. */
    static List<SectionMesh> visibleMeshes(Frustum frustum) {
        List<SectionMesh> meshes = new ArrayList<>();
        for (SectionMesh mesh : MESHES.values()) {
            SectionPos pos = SectionPos.of(mesh.sectionNode());
            if (frustum.isVisible(new AABB(pos.minBlockX(), pos.minBlockY(), pos.minBlockZ(),
                    pos.minBlockX() + 16, pos.minBlockY() + 16, pos.minBlockZ() + 16))) {
                meshes.add(mesh);
            }
        }
        return meshes;
    }

    /** Drops the meshes of the sections of a chunk. Render thread only. */
    static void removeChunk(int chunkX, int chunkZ, int minSectionY, int maxSectionY) {
        for (int y = minSectionY; y <= maxSectionY; y++) {
            long node = SectionPos.asLong(chunkX, y, chunkZ);
            SectionMesh mesh = MESHES.remove(node);
            if (mesh != null) mesh.close();
        }
    }

    /** Drops all meshes, such as when the level unloads or bloom is turned off. Render thread only. */
    static void clear() {
        MESHES.values().forEach(SectionMesh::close);
        MESHES.clear();
        BuiltMesh built;
        while ((built = BUILT.poll()) != null) {
            built.close();
        }
        // builds still running are newer than this; let them through
        LATEST_BUILD.clear();
    }

    /** Collects the faces with bloom of one section, in the {@link DefaultVertexFormat#BLOCK} format. */
    public static final class Builder {

        private final long sectionNode;
        private final long buildId;
        private @Nullable ByteBufferBuilder bytes;
        private @Nullable BufferBuilder bufferBuilder;

        private Builder(long sectionNode, long buildId) {
            this.sectionNode = sectionNode;
            this.buildId = buildId;
        }

        private BufferBuilder buffer() {
            if (bufferBuilder == null) {
                bytes = new ByteBufferBuilder(DefaultVertexFormat.BLOCK.getVertexSize() * 4 * 64);
                bufferBuilder = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            }
            return bufferBuilder;
        }

        private void putIfBloom(float x, float y, float z, BakedQuad quad, QuadInstance instance,
                                int[] ambientLights) {
            for (int i = 0; i < 4; i++) {
                ambientLights[i] = instance.getLightCoords(i);
            }
            if (TextureMetadataHelper.hasBloom(quad, ambientLights)) {
                buffer().putBlockBakedQuad(x, y, z, quad, instance);
            }
        }

        /**
         * Adds a vertex of a face with bloom.
         *
         * @param x     position relative to the section
         * @param color ARGB color, shading included
         */
        public void addVertex(float x, float y, float z, int color, float u, float v, int packedLight) {
            buffer().addVertex(x, y, z).setColor(color).setUv(u, v).setLight(packedLight);
        }

        private void close() {
            if (bytes != null) bytes.close();
        }
    }

    private record BuiltMesh(long sectionNode, long buildId, @Nullable MeshData mesh,
                             @Nullable ByteBufferBuilder bytes) {

        void close() {
            if (mesh != null) mesh.close();
            if (bytes != null) bytes.close();
        }
    }

    record SectionMesh(long sectionNode, GpuBuffer vertexBuffer, int indexCount) {

        void close() {
            vertexBuffer.close();
        }
    }
}
