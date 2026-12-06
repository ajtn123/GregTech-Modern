package com.gregtechceu.gtceu.client.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.model.machine.MachineModel;
import com.gregtechceu.gtceu.client.model.ctm.CTMBlockStateModel;
import com.gregtechceu.gtceu.client.renderer.cover.ICoverableRenderer;
import com.gregtechceu.gtceu.core.mixins.ReloadableResourceManagerAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.ApiStatus;

import java.util.*;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("deprecation")
@UtilityClass
@EventBusSubscriber(modid = GTCEu.MOD_ID, value = Dist.CLIENT)
public class ModelEventHelper {

    @ApiStatus.Internal
    public record EventListenerHolder<T>(T listener, boolean removeOnReload) {}

    @ApiStatus.Internal
    public static final List<EventListenerHolder<?>> EVENT_LISTENERS = new ArrayList<>();
    @ApiStatus.Internal
    public static final Map<Identifier, TextureAtlasSprite> CTM_SPRITE_CACHE = new ConcurrentHashMap<>();

    /** Whether each baked model has connected textures; models are shared between block states. */
    private static final Map<BlockStateModel, Boolean> WRAPPED_MODELS = new IdentityHashMap<>();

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
    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        ((ReloadableResourceManagerAccessor) Minecraft.getInstance().getResourceManager()).getListeners()
                .addFirst((ResourceManagerReloadListener) resourceManager -> {
                    if (reloadCounter.addAndGet(1) > 1) {
                        EVENT_LISTENERS.removeIf(EventListenerHolder::removeOnReload);
                    }

                    CTM_SPRITE_CACHE.clear();
                    WRAPPED_MODELS.clear();
                    TextureMetadataHelper.invalidateCaches();
                });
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
        registerAtlasStitchedEventListener(false, TextureAtlas.LOCATION_BLOCKS, event -> {
            TextureAtlas atlas = event.getAtlas();
            // Cache all textures' CTM metadata
            // TODO lazy
            for (Identifier location : atlas.getTextures().keySet()) {
                var sec = TextureMetadataHelper.getMetadataFromRelativeLocation(location);
                sec.ifPresent(section -> {
                    if (section.connectionTexture().isPresent()) {
                        TextureAtlasSprite ctmSprite = atlas.getSprite(section.connectionTexture().get());
                        CTM_SPRITE_CACHE.put(location, ctmSprite);
                    }
                });
            }

            MachineModel.initSprites(atlas);
            ICoverableRenderer.initSprites(atlas);
        });

        // wrap models whose textures connect; quads carry their sprite, so look at the baked quads
        ModelEventHelper.registerBakeEventListener(false, (state, model, bakingResult) -> {
            if (model instanceof CTMBlockStateModel) {
                return model;
            }
            return WRAPPED_MODELS.computeIfAbsent(model, ModelEventHelper::hasConnectedTextures) ?
                    new CTMBlockStateModel(model) : model;
        });
    }

    private static boolean hasConnectedTextures(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        for (BlockStateModelPart part : parts) {
            for (Direction side : Direction.values()) {
                for (BakedQuad quad : part.getQuads(side)) {
                    if (TextureMetadataHelper.getMetadata(quad.materialInfo().sprite()).isPresent()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
