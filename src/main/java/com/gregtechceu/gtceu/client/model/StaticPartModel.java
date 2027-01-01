package com.gregtechceu.gtceu.client.model;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A {@link GTBakedModel} with the fixed quads of a baked model part.
 */
public record StaticPartModel(BlockStateModelPart part) implements GTBakedModel {

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData modelData, @Nullable ChunkSectionLayer layer) {
        return GTBakedModel.filterLayer(part.getQuads(side), layer);
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return part.particleMaterial().sprite();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return part.ambientOcclusion() != TriState.FALSE;
    }
}
