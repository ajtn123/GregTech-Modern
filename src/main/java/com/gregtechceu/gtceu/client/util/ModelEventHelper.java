package com.gregtechceu.gtceu.client.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.model.machine.MachineModel;
import com.gregtechceu.gtceu.client.renderer.cover.ICoverableRenderer;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.resources.VanillaClientListeners;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

@UtilityClass
@EventBusSubscriber(modid = GTCEu.MOD_ID, value = Dist.CLIENT)
public class ModelEventHelper {

    @ApiStatus.Internal
    public record EventListenerHolder<T>(T listener, boolean removeOnReload) {}

    @ApiStatus.Internal
    public static final List<EventListenerHolder<?>> EVENT_LISTENERS = new ArrayList<>();

    public static void registerAtlasStitchedEventListener(boolean removeOnReload,
                                                          AssetEventListener.AtlasStitched listener) {
        EVENT_LISTENERS.add(new EventListenerHolder<>(listener, removeOnReload));
    }

    public static void registerAtlasStitchedEventListener(boolean removeOnReload, final Identifier atlasLocation,
                                                          final AssetEventListener.AtlasStitched listener) {
        registerAtlasStitchedEventListener(removeOnReload, event -> {
            if (event.getAtlas().location().equals(atlasLocation)) {
                listener.accept(event);
            }
        });
    }

    public static void registerBlockAtlasListener(Consumer<TextureAtlas> listener) {
        // Covers are registered before the registries used by Sheets are ready.
        registerAtlasStitchedEventListener(false, event -> {
            var atlas = event.getAtlas();
            if (atlas.location().equals(Sheets.BLOCKS_MAPPER.sheet())) {
                listener.accept(atlas);
            }
        });
    }

    public static void registerBakeEventListener(boolean removeOnReload,
                                                 AssetEventListener.BakedModelReplacement listener) {
        EVENT_LISTENERS.add(new EventListenerHolder<>(listener, removeOnReload));
    }

    public static void registerAddModelsEventListener(boolean removeOnReload,
                                                      AssetEventListener.RegisterStandalone listener) {
        EVENT_LISTENERS.add(new EventListenerHolder<>(listener, removeOnReload));
    }

    private static final AtomicInteger reloadCounter = new AtomicInteger(0);

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void registerReloadListener(AddClientReloadListenersEvent event) {
        // clears GT's model caches before models reload
        Identifier id = GTCEu.id("model_caches");
        event.addListener(id, (ResourceManagerReloadListener) resourceManager -> {
            if (reloadCounter.addAndGet(1) > 1) {
                EVENT_LISTENERS.removeIf(EventListenerHolder::removeOnReload);
            }

            TextureMetadataHelper.invalidateCaches();
        });
        event.addDependency(id, VanillaClientListeners.FIRST);
    }

    @SuppressWarnings("unchecked")
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAtlasStitched(TextureAtlasStitchedEvent event) {
        for (var listener : EVENT_LISTENERS) {
            if (!(listener.listener instanceof AssetEventListener<?> assetEventListener)) continue;

            Class<?> eventClass = assetEventListener.eventClass();
            if (eventClass != null && eventClass.isInstance(event)) {
                ((AssetEventListener<TextureAtlasStitchedEvent>) listener.listener).accept(event);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        if (EVENT_LISTENERS.stream().noneMatch(entry -> entry.listener instanceof AssetEventListener.BakedModelReplacement)) {
            return;
        }
        ModelBakery.BakingResult bakingResult = event.getBakingResult();
        for (var entry : bakingResult.blockStateModels().entrySet()) {
            BlockStateModel model = entry.getValue();

            // process all model replacers
            for (var listener : EVENT_LISTENERS) {
                if (!(listener.listener instanceof AssetEventListener.BakedModelReplacement modelReplacement)) continue;
                model = modelReplacement.modifyBlockStateModel(entry.getKey(), model, bakingResult);
            }
            entry.setValue(model);
        }
    }

    @SuppressWarnings("unchecked")
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRegisterStandalone(ModelEvent.RegisterStandalone event) {
        for (var listener : EVENT_LISTENERS) {
            if (!(listener.listener instanceof AssetEventListener<?> assetEventListener)) continue;

            Class<?> eventClass = assetEventListener.eventClass();
            if (eventClass != null && eventClass.isInstance(event)) {
                ((AssetEventListener<ModelEvent.RegisterStandalone>) listener.listener).accept(event);
            }
        }
    }

    // INTERNAL ASSET RELOAD LISTENER REGISTRATION

    @ApiStatus.Internal
    public static void initInternalAssetReloadListeners() {
        registerBlockAtlasListener(atlas -> {
            MachineModel.initSprites(atlas);
            ICoverableRenderer.initSprites(atlas);
        });
    }
}
