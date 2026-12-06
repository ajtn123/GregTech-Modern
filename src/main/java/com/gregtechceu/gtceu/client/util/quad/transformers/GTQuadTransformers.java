package com.gregtechceu.gtceu.client.util.quad.transformers;

import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.model.quad.MutableQuad;

public final class GTQuadTransformers {

    public static GTQuadTransformer offset(float by) {
        return offset(by, by, by);
    }

    /**
     * Moves each vertex outwards, along the directions of the faces its corner touches.
     */
    public static GTQuadTransformer offset(float xOffset, float yOffset, float zOffset) {
        if (xOffset == 0.0f && yOffset == 0.0f && zOffset == 0.0f) return GTQuadTransformer.IDENTITY;

        return GTQuadTransformer.mutating(quad -> {
            FaceInfo faceInfo = FaceInfo.fromFacing(quad.direction());
            for (int i = 0; i < 4; i++) {
                FaceInfo.VertexInfo normal = faceInfo.getVertexInfo(i);
                int xNormal = step(normal.xFace());
                int yNormal = step(normal.yFace());
                int zNormal = step(normal.zFace());
                quad.setPosition(i, quad.x(i) + xOffset * xNormal, quad.y(i) + yOffset * yNormal,
                        quad.z(i) + zOffset * zNormal);
            }
        });
    }

    private static int step(FaceInfo.Extent extent) {
        return switch (extent) {
            case MIN_X, MIN_Y, MIN_Z -> -1;
            case MAX_X, MAX_Y, MAX_Z -> 1;
        };
    }

    /**
     * @return the quad with the same sprite-relative UVs on another sprite
     */
    public static BakedQuad setSprite(BakedQuad quad, TextureAtlasSprite sprite) {
        MutableQuad mutable = new MutableQuad().setFrom(quad)
                .setSpriteAndMoveUv(new Material.Baked(sprite, false));
        return copyMetadata(quad, mutable.toBakedQuad());
    }

    public static BakedQuad setColor(BakedQuad quad, int argbColor, boolean clearTintIndex) {
        MutableQuad mutable = new MutableQuad().setFrom(quad);
        for (int i = 0; i < 4; i++) {
            mutable.setColor(i, ARGB.multiply(mutable.color(i), argbColor));
        }
        if (clearTintIndex) mutable.setTintIndex(-1);
        return copyMetadata(quad, mutable.toBakedQuad());
    }

    /**
     * Rotates the UVs so the vertex with the lowest UV comes first.
     */
    public static GTQuadTransformer derotate() {
        return GTQuadTransformer.mutating(quad -> {
            int start = 0;
            float minU = Float.MAX_VALUE, minV = Float.MAX_VALUE;
            long[] uvs = new long[4];
            for (int i = 0; i < 4; i++) {
                uvs[i] = quad.packedUv(i);
                float u = quad.u(i);
                float v = quad.v(i);
                if (u <= minU && v <= minV) {
                    minU = Math.min(minU, u);
                    minV = Math.min(minV, v);
                    start = i;
                }
            }
            for (int i = 0; i < 4; i++) {
                quad.setPackedUv(i, uvs[(i + start) % 4]);
            }
        });
    }

    /**
     * Copies GT's quad metadata, which is not part of the quad record.
     */
    public static BakedQuad copyMetadata(BakedQuad from, BakedQuad to) {
        if (from == to) return to;
        return to.gtceu$setTextureKey(from.gtceu$getTextureKey())
                .gtceu$setFaceLayer(from.gtceu$getFaceLayer());
    }

    private GTQuadTransformers() {}
}
