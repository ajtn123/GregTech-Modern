package com.gregtechceu.gtceu.client.model;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * GT's own baked model contract. It keeps the shape of the pre-26.1 {@code BakedModel} (quads per side, model data,
 * particle sprite) so GT's machine, pipe and CTM models compose as before. {@link GTBlockStateModel} adapts it to a
 * 26.1 block state model.
 * <p>
 * Each quad carries its chunk layer, so the {@code layer} argument only filters: {@code null} asks for all quads.
 */
public interface GTBakedModel {

    List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                             ModelData modelData, @Nullable ChunkSectionLayer layer);

    /**
     * Collects the data the model needs from the world; called on the meshing thread with a snapshot of the level.
     */
    default ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return modelData;
    }

    TextureAtlasSprite getParticleIcon();

    default TextureAtlasSprite getParticleIcon(ModelData modelData) {
        return getParticleIcon();
    }

    default boolean useAmbientOcclusion() {
        return true;
    }

    /**
     * @return a model with the quads of a baked part, such as a model loaded from JSON
     */
    static GTBakedModel of(BlockStateModelPart part) {
        return new StaticPartModel(part);
    }

    /**
     * @return the quads of {@code quads} in {@code layer}, or all of them if {@code layer} is null
     */
    static List<BakedQuad> filterLayer(List<BakedQuad> quads, @Nullable ChunkSectionLayer layer) {
        if (layer == null) return quads;
        return quads.stream().filter(quad -> quad.materialInfo().layer() == layer).toList();
    }
}
