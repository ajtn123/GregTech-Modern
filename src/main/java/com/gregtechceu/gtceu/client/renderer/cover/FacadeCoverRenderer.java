package com.gregtechceu.gtceu.client.renderer.cover;

import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.client.model.BlockStateModelView;
import com.gregtechceu.gtceu.client.model.FaceLayer;
import com.gregtechceu.gtceu.client.model.GTBakedModel;
import com.gregtechceu.gtceu.client.model.quad.MeshBuilder;
import com.gregtechceu.gtceu.client.model.quad.MutableQuadView;
import com.gregtechceu.gtceu.client.model.quad.StaticFaceBakery;
import com.gregtechceu.gtceu.client.model.quad.transform.QuadTransform;
import com.gregtechceu.gtceu.client.util.quad.transformers.QuadPositionForcer;
import com.gregtechceu.gtceu.client.util.quad.transformers.QuadReInterpolator;
import com.gregtechceu.gtceu.client.util.quad.transformers.QuadTinter;
import com.gregtechceu.gtceu.common.cover.FacadeCover;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.model.data.ModelData;

import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Renders a facade: the faces of the facade's block that look out of the cover's side, clamped onto the cover plate.
 * The quads keep the chunk layer of the facade block's quads, so glass facades stay translucent.
 */
public class FacadeCoverRenderer implements ICoverRenderer {

    private static final double FACADE_PLANE_BACK = 1.0 / 16;

    // spotless:off
    private static final Map<Direction, QuadTransform> FACADE_PLANE_TRANSFORMERS = createFacadePlaneTransformers(FACADE_PLANE_BACK);
    private static final Map<Direction, QuadTransform> FULL_BLOCK_HOLDER_FACADE_PLANE_TRANSFORMERS = createFacadePlaneTransformers(0);

    private static Map<Direction, QuadTransform> createFacadePlaneTransformers(double thickness) {
        Map<Direction, QuadTransform> transformers = new EnumMap<>(Direction.class);
        for (Direction dir : GTUtil.DIRECTIONS) {
            // All faces are slightly under a full block's size to never show the beginning of
            // the second row of pixels of the block's texture and to combat Z-fighting.
            transformers.put(dir, new QuadPositionForcer(StaticFaceBakery.createFaceCube(dir, thickness)));
        }
        return transformers;
    }
    // spotless:on

    public static final FacadeCoverRenderer INSTANCE = new FacadeCoverRenderer();

    /** The item quads of each facade block state, built on first use. */
    private static final Map<BlockState, List<BakedQuad>> ITEM_QUADS = new ConcurrentHashMap<>();

    private FacadeCoverRenderer() {}

    public static void clearItemModelCache() {
        ITEM_QUADS.clear();
    }

    /**
     * @return the model of the facade's block, or {@code null} if the block has no block model
     */
    @OnlyIn(Dist.CLIENT)
    public static @Nullable GTBakedModel getFacadeModel(BlockState facadeState) {
        if (facadeState.getRenderShape() != RenderShape.MODEL) return null;
        return BlockStateModelView.forState(facadeState);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderCover(List<BakedQuad> quads, @Nullable Direction cullFace, RandomSource rand,
                            CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                            ModelData modelData, @Nullable ChunkSectionLayer renderType) {
        if (!(coverBehavior instanceof FacadeCover facadeCover)) {
            return;
        }
        BlockState facadeState = facadeCover.getFacadeState();
        GTBakedModel facadeModel = getFacadeModel(facadeState);
        if (facadeModel == null) {
            return;
        }

        Direction attachedSide = coverBehavior.attachedSide;
        if (cullFace != attachedSide && (cullFace != null || !coverBehavior.coverHolder.shouldRenderBackSide())) {
            return;
        }

        ModelData facadeData = facadeModel.getModelData(level, pos, facadeState, modelData);
        boolean fullBlockHolder = coverBehavior.coverHolder.getCoverPlateThickness() <= 0;
        QuadTransform clamper = (fullBlockHolder ? FULL_BLOCK_HOLDER_FACADE_PLANE_TRANSFORMERS :
                FACADE_PLANE_TRANSFORMERS).get(attachedSide);

        // always add unculled faces
        Map<Direction, List<BakedQuad>> facadeQuads = new IdentityHashMap<>();
        facadeQuads.put(null, facadeModel.getQuads(facadeState, null, rand, facadeData, renderType));
        if (cullFace != null) {
            // if a cullface is given, only draw that + unculled faces
            facadeQuads.put(cullFace, facadeModel.getQuads(facadeState, cullFace, rand, facadeData, renderType));
        } else {
            // add all culled faces if no cullface is given
            for (Direction face : GTUtil.DIRECTIONS) {
                facadeQuads.put(face, facadeModel.getQuads(facadeState, face, rand, facadeData, renderType));
            }
        }

        boolean onlyAttachedSide = fullBlockHolder || coverBehavior.shouldRenderPlate() ||
                !coverBehavior.coverHolder.shouldRenderBackSide();
        for (var entry : facadeQuads.entrySet()) {
            for (BakedQuad quad : entry.getValue()) {
                // skip quads that aren't oriented correctly
                if (onlyAttachedSide && quad.direction() != attachedSide) continue;

                int tint = getTint(facadeState, level, pos, quad.materialInfo().tintIndex());
                quads.add(clampQuad(quad, entry.getKey(), clamper, tint));
            }
        }
    }

    @Override
    public ModelData getModelData(CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                                  ModelData holderModelData) {
        if (!(coverBehavior instanceof FacadeCover facadeCover)) {
            return ModelData.EMPTY;
        }
        BlockState facadeState = facadeCover.getFacadeState();
        GTBakedModel facadeModel = getFacadeModel(facadeState);
        if (facadeModel == null) {
            return ModelData.EMPTY;
        }
        return facadeModel.getModelData(level, pos, facadeState, holderModelData);
    }

    @Override
    public Set<ChunkSectionLayer> getLayers(CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                                            RandomSource rand, ModelData modelData) {
        if (!(coverBehavior instanceof FacadeCover facadeCover)) {
            return EnumSet.noneOf(ChunkSectionLayer.class);
        }
        BlockState facadeState = facadeCover.getFacadeState();
        GTBakedModel facadeModel = getFacadeModel(facadeState);
        if (facadeModel == null) {
            return EnumSet.noneOf(ChunkSectionLayer.class);
        }

        Set<ChunkSectionLayer> layers = EnumSet.noneOf(ChunkSectionLayer.class);
        for (BakedQuad quad : facadeModel.getQuads(facadeState, null, rand, modelData, null)) {
            layers.add(quad.materialInfo().layer());
        }
        for (Direction face : GTUtil.DIRECTIONS) {
            for (BakedQuad quad : facadeModel.getQuads(facadeState, face, rand, modelData, null)) {
                layers.add(quad.materialInfo().layer());
            }
        }
        return layers;
    }

    /**
     * @return whether the facade hides the holder's face completely, so the face need not be drawn
     */
    static boolean occludesFullBlockFace(FacadeCover facade, Set<ChunkSectionLayer> layers) {
        return facade.shouldRenderPlate() && layers.equals(EnumSet.of(ChunkSectionLayer.SOLID));
    }

    @Override
    public boolean shouldRenderBackPlateForSide(CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                                                @Nullable Direction side) {
        // skip rendering the cover baseplate for the attachment side
        return side != coverBehavior.attachedSide;
    }

    /**
     * @return the facade's quads for the facade item: the facade block's north faces on the cover plate
     */
    @OnlyIn(Dist.CLIENT)
    public static List<BakedQuad> getItemQuads(BlockState facadeState) {
        return ITEM_QUADS.computeIfAbsent(facadeState, FacadeCoverRenderer::buildItemQuads);
    }

    private static List<BakedQuad> buildItemQuads(BlockState facadeState) {
        GTBakedModel facadeModel = getFacadeModel(facadeState);
        if (facadeModel == null) return List.of();

        RandomSource rand = RandomSource.create(42L);
        QuadTransform clamper = FACADE_PLANE_TRANSFORMERS.get(Direction.NORTH);
        List<BakedQuad> quads = new ArrayList<>();
        List<@Nullable Direction> faces = new ArrayList<>();
        faces.add(null);
        faces.addAll(Arrays.asList(GTUtil.DIRECTIONS));
        for (Direction face : faces) {
            for (BakedQuad quad : facadeModel.getQuads(facadeState, face, rand, ModelData.EMPTY, null)) {
                if (quad.direction() != Direction.NORTH) continue;

                int tint = getTint(facadeState, null, null, quad.materialInfo().tintIndex());
                quads.add(clampQuad(quad, face, clamper, tint));
            }
        }
        return List.copyOf(quads);
    }

    /**
     * @return the facade block's tint for a tint index, or -1 for none
     */
    private static int getTint(BlockState facadeState, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos,
                               int tintIndex) {
        if (tintIndex == -1) return -1;
        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(facadeState, tintIndex);
        if (source == null) return -1;
        return level != null && pos != null ? source.colorInWorld(facadeState, level, pos) :
                source.color(facadeState);
    }

    /**
     * Clamps a facade block quad onto the facade plane, re-interpolates its UVs and bakes its tint into its colors.
     */
    private static BakedQuad clampQuad(BakedQuad quad, @Nullable Direction cullFace, QuadTransform clamper,
                                       int tint) {
        MutableQuadView emitter = MeshBuilder.getInstance().getEmitter();
        QuadReInterpolator interpolator = new QuadReInterpolator();

        emitter.fromVanilla(quad, cullFace);
        interpolator.setInputQuad(emitter);
        if (quad.materialInfo().tintIndex() != -1) {
            // bakes the facade block's tint and clears the tint index, so the holder's tint does not apply
            new QuadTinter(tint).transform(emitter);
        }
        // clamp the quad's vertices into the facade plane
        clamper.transform(emitter);
        // fix the quad's UVs based on the original & clamped vertices
        interpolator.transform(emitter);

        BakedQuad clamped = emitter.toBlockBakedQuad();
        emitter.emit();
        return withMaterialOf(clamped, quad).gtceu$setFaceLayer(getFacadeLayer(quad));
    }

    /**
     * @return the clamped quad with the chunk layer and item render type of the facade block's quad
     */
    private static BakedQuad withMaterialOf(BakedQuad clamped, BakedQuad source) {
        BakedQuad.MaterialInfo material = clamped.materialInfo();
        BakedQuad.MaterialInfo sourceMaterial = source.materialInfo();
        BakedQuad.MaterialInfo merged = new BakedQuad.MaterialInfo(material.sprite(), sourceMaterial.layer(),
                sourceMaterial.itemRenderType(), material.tintIndex(), material.shade(), material.lightEmission(),
                material.ambientOcclusion());
        return new BakedQuad(clamped.position0(), clamped.position1(), clamped.position2(), clamped.position3(),
                clamped.packedUV0(), clamped.packedUV1(), clamped.packedUV2(), clamped.packedUV3(),
                clamped.direction(), merged, clamped.bakedNormals(), clamped.bakedColors());
    }

    private static FaceLayer getFacadeLayer(BakedQuad quad) {
        return quad.gtceu$getFaceLayer() == FaceLayer.EMISSIVE ? FaceLayer.COVER_EMISSIVE : FaceLayer.COVER;
    }
}
