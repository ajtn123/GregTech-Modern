package com.gregtechceu.gtceu.client;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cosmetics.CapeRegistry;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.client.renderer.AABBHighlightRenderer;
import com.gregtechceu.gtceu.client.renderer.BlockHighlightRenderer;
import com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer;
import com.gregtechceu.gtceu.client.renderer.cover.FacadeCoverRenderer;
import com.gregtechceu.gtceu.client.util.TooltipHelper;
import com.gregtechceu.gtceu.common.commands.GTClientCommands;
import com.gregtechceu.gtceu.common.data.GTAttributeModifierIds;
import com.gregtechceu.gtceu.common.data.GTMobEffects;
import com.gregtechceu.gtceu.common.module.MovementSpeedItemModule;
import com.gregtechceu.gtceu.common.module.SpeedItemModule;
import com.gregtechceu.gtceu.core.mixins.client.AbstractClientPlayerAccessor;
import com.gregtechceu.gtceu.core.mixins.client.PlayerSkinAccessor;
import com.gregtechceu.gtceu.integration.map.ClientCacheManager;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.PlayerHeartTypeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = GTCEu.MOD_ID, value = Dist.CLIENT)
@OnlyIn(Dist.CLIENT)
public class ClientEventListener {

    @SubscribeEvent
    public static void onRenderLevelStageEvent(RenderLevelStageEvent event) {
        Camera camera = event.getCamera();
        PoseStack poseStack = event.getPoseStack();
        float partialTick = event.getPartialTick().getGameTimeDeltaTicks();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        // render the preview in every stage; it filters itself
        PatternPreviewRenderer.INSTANCE.draw(poseStack, bufferSource, camera, event.getStage(), partialTick,
                event.getModelViewMatrix());

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            // render the highlight after block entities but before translucent blocks so it can be seen through
            // transparent blocks.
            AABBHighlightRenderer.INSTANCE.tick(poseStack, bufferSource, camera);
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        FacadeCoverRenderer.clearItemModelCache();
    }

    private static final Map<UUID, Identifier> DEFAULT_CAPES = new Object2ObjectOpenHashMap<>();

    @SubscribeEvent
    public static void onPlayerRender(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        AbstractClientPlayerAccessor clientPlayer = (AbstractClientPlayerAccessor) player;
        if (clientPlayer.gtceu$getPlayerInfo() != null) {
            PlayerSkin playerSkin = clientPlayer.gtceu$getPlayerInfo().getSkin();

            UUID uuid = player.getUUID();
            Identifier defaultPlayerCape;
            if (!DEFAULT_CAPES.containsKey(uuid)) {
                defaultPlayerCape = playerSkin.capeTexture();
                DEFAULT_CAPES.put(uuid, defaultPlayerCape);
            } else {
                defaultPlayerCape = DEFAULT_CAPES.get(uuid);
            }
            Identifier cape = CapeRegistry.getPlayerCapeTexture(uuid);
            ((PlayerSkinAccessor) (Object) playerSkin).gtceu$setCapeTexture(cape == null ? defaultPlayerCape : cape);
        }
    }

    @SubscribeEvent
    public static void updateFOV(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();

        AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        float walkingSpeed = player.getAbilities().getWalkingSpeed();
        if (speedAttribute == null || walkingSpeed <= 0) return;

        double cameraSpeed = getFovMovementSpeed(speedAttribute);
        if (cameraSpeed == speedAttribute.getValue()) return;

        // Replace movement speed but retain sprinting, potions, flight and other FOV changes.
        float originalFactor = ((float) speedAttribute.getValue() / walkingSpeed + 1) / 2;
        float correctedFactor = ((float) cameraSpeed / walkingSpeed + 1) / 2;
        if (!Float.isFinite(originalFactor) || originalFactor <= 0) return;
        double correction = event.getFovModifier() * (correctedFactor / originalFactor - 1) *
                Minecraft.getInstance().options.fovEffectScale().get();
        event.setNewFovModifier(event.getNewFovModifier() + (float) correction);
    }

    private static double getFovMovementSpeed(AttributeInstance attribute) {
        var modifiers = attribute.getModifiers().stream().filter(modifier -> {
            if (modifier.id().equals(GTAttributeModifierIds.BLOCK_SPEED_BOOST)) return false;
            var module = GTRegistries.ITEM_MODULES.getValue(modifier.id());
            return !(module instanceof SpeedItemModule || module instanceof MovementSpeedItemModule);
        }).toList();
        double base = attribute.getBaseValue();
        for (AttributeModifier mod : modifiers) {
            if (mod.operation() == AttributeModifier.Operation.ADD_VALUE) base += mod.amount();
        }

        double applied = base;
        for (AttributeModifier mod : modifiers) {
            if (mod.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE) applied += base * mod.amount();
        }

        for (AttributeModifier mod : modifiers) {
            if (mod.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) applied *= 1 + mod.amount();
        }

        return attribute.getAttribute().value().sanitizeValue(applied);
    }

    @SubscribeEvent
    public static void onBlockHighlightEvent(ExtractBlockOutlineRenderStateEvent event) {
        var camera = event.getCamera();
        var target = event.getHitResult();
        event.addCustomRenderer((renderState, buffer, poseStack, translucentPass, levelRenderState) -> {
            if (translucentPass) return false;
            BlockHighlightRenderer.renderBlockHighlight(poseStack, camera, target, buffer,
                    Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
            return false;
        });
    }

    @SubscribeEvent
    public static void onRenderPlayerHearts(PlayerHeartTypeEvent event) {
        if (event.getEntity().hasEffect(GTMobEffects.WEAK_POISON)) {
            event.setType(Gui.HeartType.POISIONED);
        }
    }

    @SubscribeEvent
    public static void onClientTickEvent(ClientTickEvent.Post event) {
        TooltipHelper.onClientTick();
        EnvironmentalHazardClientHandler.INSTANCE.onClientTick();
        PatternPreviewRenderer.INSTANCE.clientTick();
        GTValues.CLIENT_TIME++;
    }

    @SubscribeEvent
    public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientCacheManager.allowReinit();
    }

    @SubscribeEvent
    public static void registerClientCommand(RegisterClientCommandsEvent event) {
        GTClientCommands.register(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        ClientCacheManager.clearCaches();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void recipesSynced(RecipesReceivedEvent event) {
        RecipeMap recipes = event.getRecipeMap();
        for (var category : GTRegistries.RECIPE_CATEGORIES) {
            GTRecipeType type = category.getRecipeType();
            for (GTRecipe recipe : type.getRecipesInCategory(category)) {
                RecipeHolder<?> holder = recipes.byKey(ResourceKey.create(Registries.RECIPE, recipe.id));
                if (holder != null) recipe.setId(holder.id().identifier());
            }
        }
    }
}
