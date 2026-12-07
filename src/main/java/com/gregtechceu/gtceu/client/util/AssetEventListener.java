package com.gregtechceu.gtceu.client.util;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;

import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface AssetEventListener<T extends Event> {

    void accept(T event);

    default @Nullable Class<T> eventClass() {
        return null;
    }

    @FunctionalInterface
    interface AtlasStitched extends AssetEventListener<TextureAtlasStitchedEvent> {

        @Override
        @Nullable
        default Class<TextureAtlasStitchedEvent> eventClass() {
            return TextureAtlasStitchedEvent.class;
        }
    }

    /**
     * Replaces the baked model of a block state after models are baked.
     */
    @FunctionalInterface
    interface BakedModelReplacement {

        BlockStateModel modifyBlockStateModel(BlockState state, BlockStateModel model,
                                              ModelBakery.BakingResult bakingResult);
    }

    @FunctionalInterface
    interface RegisterStandalone extends AssetEventListener<ModelEvent.RegisterStandalone> {

        @Override
        @Nullable
        default Class<ModelEvent.RegisterStandalone> eventClass() {
            return ModelEvent.RegisterStandalone.class;
        }
    }
}
