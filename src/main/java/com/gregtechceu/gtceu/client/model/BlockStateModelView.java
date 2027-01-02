package com.gregtechceu.gtceu.client.model;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A {@link GTBakedModel} view of any block state model. The level and position for its parts come from
 * {@link GTModelProperties#LEVEL} and {@link GTModelProperties#POS} in the model data, when present.
 */
public record BlockStateModelView(BlockStateModel model, BlockState fallbackState) implements GTBakedModel {

    /** Standalone, baked variants have no block owner. Use NeoForge's context-free default for those models. */
    public BlockStateModelView(BlockStateModel model) {
        this(model, Blocks.AIR.defaultBlockState());
    }

    public static GTBakedModel of(BlockStateModel model) {
        return model instanceof GTBlockStateModel gtModel ? gtModel.getModel() : new BlockStateModelView(model);
    }

    public static GTBakedModel of(BlockStateModel model, BlockState fallbackState) {
        return model instanceof GTBlockStateModel gtModel ? gtModel.getModel() : new BlockStateModelView(model, fallbackState);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData modelData, @Nullable ChunkSectionLayer layer) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        BlockAndTintGetter level = modelData.get(GTModelProperties.LEVEL);
        BlockPos pos = modelData.get(GTModelProperties.POS);
        if (level != null && pos != null && state != null) {
            model.collectParts(level, pos, state, rand, parts);
        } else {
            model.collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO,
                    state != null ? state : fallbackState, rand, parts);
        }

        List<BakedQuad> quads = new ArrayList<>();
        for (BlockStateModelPart part : parts) {
            quads.addAll(GTBakedModel.filterLayer(part.getQuads(side), layer));
        }
        return quads;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return modelData.derive()
                .with(GTModelProperties.LEVEL, level)
                .with(GTModelProperties.POS, pos)
                .build();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return model.particleMaterial(BlockAndTintGetter.EMPTY, BlockPos.ZERO, fallbackState).sprite();
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData modelData) {
        BlockAndTintGetter level = modelData.get(GTModelProperties.LEVEL);
        BlockPos pos = modelData.get(GTModelProperties.POS);
        if (level != null && pos != null) {
            return model.particleMaterial(level, pos, level.getBlockState(pos)).sprite();
        }
        return getParticleIcon();
    }
}
