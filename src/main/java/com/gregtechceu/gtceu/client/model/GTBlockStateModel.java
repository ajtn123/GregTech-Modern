package com.gregtechceu.gtceu.client.model;

import com.gregtechceu.gtceu.client.model.ctm.CTMBlockStateModel;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Adapts a {@link GTBakedModel} to a 26.1 block state model. The model is asked for its quads each time a section is
 * meshed, with the model data of its block entity.
 */
public class GTBlockStateModel implements DynamicBlockStateModel {

    private final GTBakedModel model;
    private final @Nullable BlockState defaultState;
    private int defaultFlags = -1;

    /**
     * @param defaultState the state to render without a level, or null to render the model without one
     */
    public GTBlockStateModel(GTBakedModel model, @Nullable BlockState defaultState) {
        this.model = model;
        this.defaultState = defaultState;
    }

    /**
     * @return the GT model behind a block state model, looking through GT's wrappers, or null if there is none
     */
    public static @Nullable GTBakedModel unwrap(BlockStateModel model) {
        while (true) {
            if (model instanceof GTBlockStateModel gtModel) {
                return gtModel.getModel();
            } else if (model instanceof CTMBlockStateModel ctmModel) {
                model = ctmModel.getParent();
            } else {
                return null;
            }
        }
    }

    public GTBakedModel getModel() {
        return model;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
                             List<BlockStateModelPart> parts) {
        ModelData modelData = model.getModelData(level, pos, state, level.getModelData(pos));
        long seed = random.nextLong();
        parts.add(QuadListPart.collect(model, side -> {
            random.setSeed(seed);
            return model.getQuads(state, side, random, modelData, null);
        }, new Material.Baked(model.getParticleIcon(modelData), false)));
    }

    /**
     * Without a level the model renders its block's default state (the default implementation asks for air).
     */
    @SuppressWarnings("deprecation")
    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        parts.add(defaultPart(random));
    }

    /**
     * @return the part of the model without world context, as rendered for items and moving blocks
     */
    public BlockStateModelPart defaultPart(RandomSource random) {
        long seed = random.nextLong();
        return QuadListPart.collect(model, side -> {
            random.setSeed(seed);
            return model.getQuads(defaultState, side, random, ModelData.EMPTY, null);
        }, particleMaterial());
    }

    @Override
    public Material.Baked particleMaterial() {
        return new Material.Baked(model.getParticleIcon(), false);
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        ModelData modelData = model.getModelData(level, pos, state, level.getModelData(pos));
        return new Material.Baked(model.getParticleIcon(modelData), false);
    }

    @Override
    public int materialFlags() {
        if (defaultFlags == -1) {
            defaultFlags = defaultPart(RandomSource.create(42L)).materialFlags();
        }
        return defaultFlags;
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return materialFlags();
    }
}
