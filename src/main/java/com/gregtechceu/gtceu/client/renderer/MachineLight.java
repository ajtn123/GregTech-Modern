// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.client.renderer;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.bloom.BloomShaderManager;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * GTO machine effects use the native additive and triangle-strip passes without shaders. Shader packs can treat
 * lightning as pure white and untextured surfaces as flat shaded. Supply full entity vertices in those passes.
 */
public final class MachineLight extends VertexConsumerWrapper {

    private static final class Layers {

        static final Identifier WHITE = GTCEu.id("textures/misc/machine_light.png");
        static final RenderType GLOW = RenderTypes.entityTranslucentEmissive(WHITE, false);
        static final RenderType TINT = RenderTypes.entityTranslucent(WHITE, false);
        static final RenderType SURFACE = RenderTypes.entityCutout(WHITE, false);
    }

    private int corner;

    /** Wrap a textured entity quad buffer for position and color input. */
    public MachineLight(VertexConsumer consumer) {
        super(consumer);
    }

    public static VertexConsumer glow(MultiBufferSource buffers) {
        return BloomShaderManager.isShaderPackActive() ? new MachineLight(buffers.getBuffer(Layers.GLOW)) :
                buffers.getBuffer(GTRenderTypes.assemblyLine());
    }

    /** Non-additive, two-sided guides, including the digital miner's selected area. */
    public static VertexConsumer tinted(MultiBufferSource buffers) {
        return new MachineLight(buffers.getBuffer(Layers.TINT));
    }

    public static Strip solid(MultiBufferSource buffers) {
        return BloomShaderManager.isShaderPackActive() ? new Strip(buffers.getBuffer(Layers.SURFACE), true) :
                new Strip(buffers.getBuffer(GTRenderTypes.lightRing()));
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        // Keep an actual UV area for shaders deriving tangents from texture coordinates.
        vertex(parent, x, y, z, corner, 0, 1, 0);
        corner = (corner + 1) & 3;
        return this;
    }

    private static VertexConsumer vertex(VertexConsumer target, float x, float y, float z, int corner,
                                         float nx, float ny, float nz) {
        return target.addVertex(x, y, z).setUv(corner < 2 ? 0.25F : 0.75F, corner == 0 || corner == 3 ? 0.25F : 0.75F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(nx, ny, nz);
    }

    /** Two adjacent pairs form a quad. The first and last flags isolate rows, even in a shared batch. */
    public static final class Strip {

        private final VertexConsumer target;
        private final Point[] points;
        private int count;

        public Strip(VertexConsumer target) {
            this(target, false);
        }

        /** Set quads for a textured entity buffer, or leave it off for an untextured triangle strip. */
        public Strip(VertexConsumer target, boolean quads) {
            this.target = target;
            points = quads ? new Point[] { new Point(), new Point(), new Point(), new Point() } : null;
        }

        public void point(Matrix4f pose, float x, float y, float z, int color, boolean first, boolean last) {
            if (points == null) {
                target.addVertex(pose, x, y, z).setColor(color);
                if (first || last) target.addVertex(pose, x, y, z).setColor(color);
                return;
            }
            if (first) count = 0;
            Point point = points[count++ & 3];
            pose.transformPosition(x, y, z, point.pos);
            point.color = color;
            if (count >= 4 && (count & 1) == 0) {
                face(points[count & 3], points[(count + 1) & 3], points[(count + 3) & 3], points[(count + 2) & 3]);
            }
        }

        private void face(Point a, Point b, Point c, Point d) {
            // Use both diagonals. One of the two edges can be zero at the poles of a sphere.
            float ux = c.pos.x - a.pos.x, uy = c.pos.y - a.pos.y, uz = c.pos.z - a.pos.z;
            float vx = d.pos.x - b.pos.x, vy = d.pos.y - b.pos.y, vz = d.pos.z - b.pos.z;
            float x = uy * vz - uz * vy, y = uz * vx - ux * vz, z = ux * vy - uy * vx;
            float length = (float) Math.sqrt(x * x + y * y + z * z);
            if (length < 1e-12F) return;
            x /= length;
            y /= length;
            z /= length;
            a.emit(target, 0, x, y, z);
            b.emit(target, 1, x, y, z);
            c.emit(target, 2, x, y, z);
            d.emit(target, 3, x, y, z);
        }

        private static final class Point {

            final Vector3f pos = new Vector3f();
            int color;

            void emit(VertexConsumer target, int corner, float nx, float ny, float nz) {
                vertex(target, pos.x, pos.y, pos.z, corner, nx, ny, nz).setColor(color);
            }
        }
    }
}
