package com.gregtechceu.gtceu.client.bloom;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.SectionPos;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * The actual rendering logic for bloom.
 * <p>
 * After the translucent particles, as before 26.1: the bloom target is cleared and given a copy of the level's depth,
 * the bloom effects and the block faces with bloom are drawn into it, the post chain turns it into the bloom, and the
 * result is blended onto the main target.
 */
@ApiStatus.Internal
@UtilityClass
public class BloomRenderer {

    private static @Nullable MultiBufferSource.BufferSource effectBuffers;

    static void renderBloom(Matrix4fc modelViewMatrix) {
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.getMainRenderTarget();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("gtceu:bloom");

        BloomSectionMeshes.uploadBuilt();
        BloomPostChain chain = BloomShaderManager.chain(main);
        if (chain == null) {
            profiler.pop();
            return;
        }

        TextureTarget bloomTarget = chain.finalTarget();
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.clearColorAndDepthTextures(bloomTarget.getColorTexture(), 0, bloomTarget.getDepthTexture(), 1.0);
        bloomTarget.copyDepthFrom(main);

        Camera camera = minecraft.gameRenderer.getMainCamera();
        renderSpecialBloom(camera, bloomTarget, profiler);
        renderBlockBloom(camera, modelViewMatrix, bloomTarget, profiler);

        profiler.push("processPostEffect");
        chain.process(main);
        bloomTarget.blitAndBlendToTexture(main.getColorTextureView());
        profiler.pop();

        profiler.pop();
    }

    private static void renderSpecialBloom(Camera camera, TextureTarget bloomTarget, ProfilerFiller profiler) {
        profiler.push("special");

        BloomHandler.BLOOM_RENDER_LOCK.writeLock().lock();
        try {
            BloomHandler.initializeScheduledRenders();
        } finally {
            BloomHandler.BLOOM_RENDER_LOCK.writeLock().unlock();
        }
        if (!BloomHandler.BLOOM_RENDERS.isEmpty()) {
            EffectRenderContext context = EffectRenderContext.getInstance().update(camera, camera.getCullFrustum(),
                    Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
            if (effectBuffers == null) {
                effectBuffers = MultiBufferSource.immediate(new ByteBufferBuilder(256 * 1024));
            }
            MultiBufferSource.BufferSource buffers = effectBuffers;
            PoseStack poseStack = new PoseStack();

            GpuTextureView colorOverride = RenderSystem.outputColorTextureOverride;
            GpuTextureView depthOverride = RenderSystem.outputDepthTextureOverride;
            RenderSystem.outputColorTextureOverride = bloomTarget.getColorTextureView();
            RenderSystem.outputDepthTextureOverride = bloomTarget.getDepthTextureView();
            BloomHandler.BLOOM_RENDER_LOCK.readLock().lock();
            try {
                BloomHandler.BLOOM_RENDERS.forEach((renderSetup, list) -> list.draw(poseStack, buffers, context));
            } finally {
                BloomHandler.BLOOM_RENDER_LOCK.readLock().unlock();
                RenderSystem.outputColorTextureOverride = colorOverride;
                RenderSystem.outputDepthTextureOverride = depthOverride;
            }

            BloomHandler.BLOOM_RENDER_LOCK.writeLock().lock();
            try {
                BloomHandler.removeInvalidatedRenders();
            } finally {
                BloomHandler.BLOOM_RENDER_LOCK.writeLock().unlock();
            }
        }

        profiler.pop();
    }

    private static void renderBlockBloom(Camera camera, Matrix4fc modelViewMatrix, TextureTarget bloomTarget,
                                         ProfilerFiller profiler) {
        profiler.push("blocks");
        List<BloomSectionMeshes.SectionMesh> meshes = BloomSectionMeshes.visibleMeshes(camera.getCullFrustum());
        if (meshes.isEmpty()) {
            profiler.pop();
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        GpuTextureView blockAtlas = minecraft.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS)
                .getTextureView();
        int atlasWidth = blockAtlas.getWidth(0);
        int atlasHeight = blockAtlas.getHeight(0);

        int maxIndexCount = 0;
        DynamicUniforms.ChunkSectionInfo[] infos = new DynamicUniforms.ChunkSectionInfo[meshes.size()];
        for (int i = 0; i < meshes.size(); i++) {
            BloomSectionMeshes.SectionMesh mesh = meshes.get(i);
            SectionPos pos = SectionPos.of(mesh.sectionNode());
            infos[i] = new DynamicUniforms.ChunkSectionInfo(new Matrix4f(modelViewMatrix), pos.minBlockX(),
                    pos.minBlockY(), pos.minBlockZ(), 1.0F, atlasWidth, atlasHeight);
            maxIndexCount = Math.max(maxIndexCount, mesh.indexCount());
        }
        GpuBufferSlice[] sectionUniforms = RenderSystem.getDynamicUniforms().writeChunkSections(infos);

        RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer indexBuffer = autoIndices.getBuffer(maxIndexCount);

        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "GT block bloom", bloomTarget.getColorTextureView(), OptionalInt.empty(),
                bloomTarget.getDepthTextureView(), OptionalDouble.empty())) {
            // with Sodium the faces come from its chunk meshing, as GT's Sodium chunk pass drew them before 26.1
            renderPass.setPipeline(GTCEu.Mods.isSodiumLoaded() ? GTRenderTypes.BLOOM_BLOCK_SODIUM_PIPELINE :
                    GTRenderTypes.BLOOM_BLOCK_PIPELINE);
            RenderSystem.bindDefaultUniforms(renderPass);
            // the mipmapped block sheet as GT drew bloom before 26.1: nearest texels, linear between mip levels
            renderPass.bindTexture("Sampler0", blockAtlas,
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, true));
            renderPass.bindTexture("Sampler2", minecraft.gameRenderer.lightmap(),
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            renderPass.setIndexBuffer(indexBuffer, autoIndices.type());

            for (int i = 0; i < meshes.size(); i++) {
                BloomSectionMeshes.SectionMesh mesh = meshes.get(i);
                renderPass.setUniform("ChunkSection", sectionUniforms[i]);
                renderPass.setVertexBuffer(0, mesh.vertexBuffer());
                renderPass.drawIndexed(0, 0, mesh.indexCount(), 1);
            }
        }
        profiler.pop();
    }
}
