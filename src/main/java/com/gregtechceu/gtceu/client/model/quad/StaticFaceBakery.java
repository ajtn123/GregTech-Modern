package com.gregtechceu.gtceu.client.model.quad;

import com.gregtechceu.gtceu.client.util.TintIndices;

import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.ExtraFaceData;

import com.mojang.blaze3d.platform.Transparency;
import com.mojang.math.Quadrant;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class StaticFaceBakery {

    public static final AABB BLOCK = new AABB(0, 0, 0, 1, 1, 1);

    public static final AABB COVER_OVERLAY = BLOCK.inflate(0.014);
    public static final AABB OUTPUT_OVERLAY = BLOCK.inflate(0.018);
    public static final AABB AUTO_OUTPUT_OVERLAY = BLOCK.inflate(0.022);

    /** Runtime quads are not interned; vectors and material infos are used as given. */
    private static final ModelBaker.Interner INTERNER = new ModelBaker.Interner() {

        @Override
        public Vector3fc vector(Vector3fc vector) {
            return vector;
        }

        @Override
        public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo material) {
            return material;
        }
    };

    public static AABB createFaceCube(Direction face, double thickness) {
        return switch (face) {
            case DOWN -> new AABB(0, 0, 0, 1, thickness, 1);
            case UP -> new AABB(0, 1.0 - thickness, 0, 1, 1, 1);
            case NORTH -> new AABB(0, 0, 0, 1, 1, thickness);
            case SOUTH -> new AABB(0, 0, 1.0 - thickness, 1, 1, 1);
            case WEST -> new AABB(0, 0, 0, thickness, 1, 1);
            case EAST -> new AABB(1.0 - thickness, 0, 0, 1, 1, 1);
        };
    }

    /**
     * bake a quad of specific face.
     *
     * @param cube       cube model
     * @param face       face of the quad
     * @param sprite     texture
     * @param cubeUV     whether to map the texture onto the cube's extent instead of the whole face
     * @param rotation   additional rotation
     * @param tintIndex  tint color index
     * @param emissivity emissivity
     * @param cull       whether cull the face
     * @param shade      whether shade the face
     */
    public static BakedQuad bakeFace(AABB cube, Direction face, TextureAtlasSprite sprite, boolean cubeUV,
                                     ModelState rotation, int tintIndex, int emissivity, boolean cull, boolean shade) {
        Vector3f posFrom = new Vector3f((float) cube.minX * 16f, (float) cube.minY * 16f, (float) cube.minZ * 16f);
        Vector3f posTo = new Vector3f((float) cube.maxX * 16f, (float) cube.maxY * 16f, (float) cube.maxZ * 16f);
        CuboidFace.UVs uvs;
        if (cubeUV) {
            uvs = switch (face) {
                case UP -> new CuboidFace.UVs(posFrom.x(), posFrom.z(), posTo.x(), posTo.z());
                case DOWN -> new CuboidFace.UVs(posFrom.x(), posTo.z(), posTo.x(), posFrom.z());
                case NORTH -> new CuboidFace.UVs(posTo.x(), posTo.y(), posFrom.x(), posFrom.y());
                case SOUTH -> new CuboidFace.UVs(posFrom.x(), posTo.y(), posTo.x(), posFrom.y());
                case WEST -> new CuboidFace.UVs(posFrom.z(), posTo.y(), posTo.z(), posFrom.y());
                case EAST -> new CuboidFace.UVs(posTo.z(), posTo.y(), posFrom.z(), posFrom.y());
            };
        } else {
            uvs = new CuboidFace.UVs(0.0F, 0.0F, 16.0F, 16.0F);
        }

        return bakeQuad(posFrom, posTo,
                new CuboidFace(cull ? face : null, tintIndex, sprite.contents().name().toString(), uvs, Quadrant.R0),
                sprite,
                face,
                rotation,
                null,
                shade,
                emissivity);
    }

    public static BakedQuad bakeFace(AABB cube, Direction face, TextureAtlasSprite sprite, ModelState rotation,
                                     int tintIndex, int emissivity, boolean cull, boolean shade) {
        return bakeFace(cube, face, sprite, false, rotation, tintIndex, emissivity, cull, shade);
    }

    public static BakedQuad bakeFace(Direction face, TextureAtlasSprite sprite, ModelState rotation, int tintIndex,
                                     int emissivity, boolean cull, boolean shade) {
        return bakeFace(BLOCK, face, sprite, rotation, tintIndex, emissivity, cull, shade);
    }

    public static BakedQuad bakeFace(Direction face, TextureAtlasSprite sprite, ModelState rotation,
                                     int tintIndex, int emissivity) {
        return bakeFace(face, sprite, rotation, tintIndex, emissivity, true, true);
    }

    public static BakedQuad bakeFace(Direction face, TextureAtlasSprite sprite, ModelState rotation, int tintIndex) {
        return bakeFace(face, sprite, rotation, tintIndex, 0);
    }

    public static BakedQuad bakeFace(Direction face, TextureAtlasSprite sprite, ModelState rotation) {
        return bakeFace(face, sprite, rotation, -1);
    }

    public static BakedQuad bakeFace(Direction face, TextureAtlasSprite sprite) {
        return bakeFace(face, sprite, BlockModelRotation.IDENTITY);
    }

    public static BakedQuad bakeFace(AABB cube, Direction face, TextureAtlasSprite sprite, boolean cubeUV) {
        return bakeFace(cube, face, sprite, cubeUV, BlockModelRotation.IDENTITY, -1, 0, true, true);
    }

    public static BakedQuad bakeFace(AABB cube, Direction face, TextureAtlasSprite sprite) {
        return bakeFace(cube, face, sprite, false);
    }

    /**
     * Bakes a model face with vanilla's {@link FaceBakery}, outside of model baking.
     *
     * @param posFrom    the element's lower corner, in pixels
     * @param posTo      the element's upper corner, in pixels
     * @param emissivity the minimum light emission of the quad
     */
    public static BakedQuad bakeQuad(Vector3fc posFrom, Vector3fc posTo,
                                     CuboidFace face, TextureAtlasSprite sprite, Direction facing,
                                     ModelState transform, @Nullable CuboidRotation partRotation,
                                     boolean shade, int emissivity) {
        CuboidFace.UVs uvs = face.uvs();
        if (uvs == null) {
            uvs = FaceBakery.defaultFaceUV(posFrom, posTo, facing);
        }

        Transparency transparency = sprite.contents().computeTransparency(
                Math.min(uvs.minU(), uvs.maxU()) / 16.0F,
                Math.min(uvs.minV(), uvs.maxV()) / 16.0F,
                Math.max(uvs.minU(), uvs.maxU()) / 16.0F,
                Math.max(uvs.minV(), uvs.maxV()) / 16.0F);
        ExtraFaceData data = face.faceData();
        BakedQuad.MaterialInfo materialInfo = BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false),
                transparency, TintIndices.normalize(face.tintIndex()), shade,
                Math.max(emissivity, data.lightEmission()), data.ambientOcclusion());

        BakedQuad quad = FaceBakery.bakeQuad(INTERNER, posFrom, posTo, uvs, face.rotation(), materialInfo, facing,
                transform, partRotation, data);
        return quad.gtceu$setTextureKey(face.texture());
    }
}
