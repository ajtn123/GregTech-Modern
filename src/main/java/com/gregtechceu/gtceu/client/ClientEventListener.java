package com.gregtechceu.gtceu.client;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cosmetics.CapeRegistry;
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
import com.gregtechceu.gtceu.common.item.behavior.InfiniteSprayCanBehaviour;
import com.gregtechceu.gtceu.common.module.MovementSpeedItemModule;
import com.gregtechceu.gtceu.common.module.SpeedItemModule;
import com.gregtechceu.gtceu.common.network.packets.CPacketSprayCanCycle;
import com.gregtechceu.gtceu.integration.map.ClientCacheManager;
import com.gregtechceu.gtceu.integration.map.WaypointManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.PlayerHeartTypeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = GTCEu.MOD_ID, value = Dist.CLIENT)
public class ClientEventListener {

    @SubscribeEvent
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        PatternPreviewRenderer.INSTANCE.submit(event.getPoseStack(), event.getSubmitNodeCollector(),
                event.getLevelRenderState().cameraRenderState.pos);
    }

    @SubscribeEvent
    public static void onAfterOpaqueFeatures(RenderLevelStageEvent.AfterOpaqueFeatures event) {
        // after block entities but before translucent blocks, so the highlights show through transparent blocks
        AABBHighlightRenderer.INSTANCE.tick(event.getPoseStack(),
                Minecraft.getInstance().renderBuffers().bufferSource(),
                event.getLevelRenderState().cameraRenderState.pos);
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        FacadeCoverRenderer.clearItemModelCache();
    }

    @SubscribeEvent
    public static void onPlayerRender(RenderPlayerEvent.Pre<?> event) {
        // 26.1 renders from a per-frame state, so the GT cape replaces the skin's cape there
        AvatarRenderState state = event.getRenderState();
        ClientLevel level = Minecraft.getInstance().level;
        Entity entity = level == null ? null : level.getEntity(state.id);
        if (entity == null) return;
        Identifier cape = CapeRegistry.getPlayerCapeTexture(entity.getUUID());
        if (cape == null) return;
        PlayerSkin skin = state.skin;
        state.skin = new PlayerSkin(skin.body(), new ClientAsset.ResourceTexture(cape, cape), skin.elytra(),
                skin.model(), skin.secure());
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

    /** GTO: sneak and scroll with an infinite spray can to cycle its colour. */
    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.screen != null || !player.isShiftKeyDown() || event.getScrollDeltaY() == 0) return;
        var hand = InteractionHand.MAIN_HAND;
        var stack = player.getMainHandItem();
        if (!InfiniteSprayCanBehaviour.isInfiniteSprayCan(stack)) {
            hand = InteractionHand.OFF_HAND;
            stack = player.getOffhandItem();
            if (!InfiniteSprayCanBehaviour.isInfiniteSprayCan(stack)) return;
        }
        // Scrolling up selects the next colour
        int direction = event.getScrollDeltaY() > 0 ? 1 : -1;
        InfiniteSprayCanBehaviour.cycle(stack, direction);
        ClientPacketDistributor.sendToServer(new CPacketSprayCanCycle(hand, direction));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClientTickEvent(ClientTickEvent.Post event) {
        TooltipHelper.onClientTick();
        PatternPreviewRenderer.INSTANCE.clientTick();
        GTValues.CLIENT_TIME++;
    }

    @SubscribeEvent
    public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        WaypointManager.onDisconnect();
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
