package com.gregtechceu.gtceu.api.item.spoilage;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.events.RegisterSpoilablesEvent;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.core.config.GTEarlyConfig;
import com.gregtechceu.gtceu.core.mixins.GTMixinPlugin;
import com.gregtechceu.gtceu.integration.kjs.GTCEuStartupEvents;
import com.gregtechceu.gtceu.integration.kjs.events.RegisterSpoilablesEventJS;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.StacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import brachy.modularui.utils.handlers.SlotStorage;
import org.jetbrains.annotations.Nullable;

public class SpoilUtils {

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean spoilageEnabled() {
        return GTMixinPlugin.isOptionEnabled(GTEarlyConfig.SPOILAGE);
    }

    public static void initSpoilage() {
        if (!SpoilUtils.spoilageEnabled()) return;

        SpoilageEventListeners.init();

        RegisterSpoilablesEvent event = new RegisterSpoilablesEvent(SpoilableBehavior::builder);
        ModLoader.postEvent(event);
        if (GTCEu.Mods.isKubeJSLoaded()) {
            KJSCallWrapper.fireKJSEvent(event);
        }
    }

    public static void mergeSpoilables(ItemStack stack, ItemStack other) {
        if (stack.isEmpty() || other.isEmpty() || !ItemStack.isSameItem(stack, other)) return;

        var cap1 = GTCapabilityHelper.getSpoilable(stack);
        var cap2 = GTCapabilityHelper.getSpoilable(other);
        if (cap1 != null && cap2 != null) {
            cap1.prepareForComparisonWith(cap2);
        }
    }

    /**
     * Checks if two items and their components are the same, ignoring spoilage data
     *
     * @return If the item stacks and their non-spoilage data are the same, and checks that the spoilage items are
     *         compatible.
     */
    public static boolean isSameItemSameComponentsIgnoringSpoilable(ItemStack a, ItemStack b) {
        if (!ItemStack.isSameItem(a, b)) return false; // both have same item
        if (a.isEmpty() != b.isEmpty()) return false; // only one is empty, the other isn't

        var aCap = a.getCapability(GTCapability.CAPABILITY_SPOILABLE_ITEM);
        var bCap = b.getCapability(GTCapability.CAPABILITY_SPOILABLE_ITEM);

        if (aCap == null || bCap == null) {
            // at least one doesn't have the capability, fall back to vanilla
            return ItemStack.isSameItemSameComponents(a, b);
        }

        ItemStack aCopy = a.copy();
        aCopy.remove(GTDataComponents.SPOILABLE_CREATION_TIME);
        aCopy.remove(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME);

        ItemStack bCopy = b.copy();
        bCopy.remove(GTDataComponents.SPOILABLE_CREATION_TIME);
        bCopy.remove(GTDataComponents.FROZEN_SPOILABLE_REMAINING_TIME);

        return ItemStack.isSameItemSameComponents(aCopy, bCopy);
    }

    /**
     * Initializes this ItemStack's spoilage timer if it wasn't initialized before.
     * Should be called when it finishes crafting, for example.
     */
    public static void update(ItemStack stack, SpoilContext spoilContext) {
        ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
        if (spoilable != null) spoilable.updateFreshness(spoilContext, true);
    }

    /** Returns whether the block has any writable inventory that needs future ticks. */
    public static boolean updateBlock(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof Container container) {
            updateContainer(container, level, pos, null);
            return true;
        }

        boolean found = false;
        for (Direction side : GTUtil.DIRECTIONS) found |= updateBlock(level, pos, side);
        return updateBlock(level, pos, null) || found;
    }

    public static boolean updateBlock(Level level, BlockPos pos, @Nullable Direction side) {
        var handler = GTCapabilityHelper.getItemHandler(level, pos, side);
        return handler != null && updateHandler(handler, level, pos, null);
    }

    public static void updateBlockItemHandler(ResourceHandler<ItemResource> handler, @Nullable Level level,
                                               @Nullable BlockPos pos) {
        updateHandler(handler, level, pos, null);
    }

    public static void updateEntity(Entity entity) {
        if (entity instanceof ItemEntity itemEntity) {
            update(itemEntity.getItem(),
                    new SpoilContext(entity.level(), entity.blockPosition(), entity, itemEntity::setItem));
        } else if (entity instanceof Player player) {
            updateContainer(player.getInventory(), entity.level(), entity.blockPosition(), entity);
        } else if (entity instanceof Container container) {
            updateContainer(container, entity.level(), entity.blockPosition(), entity);
        } else {
            var handler = GTCapabilityHelper.getItemHandler(entity);
            if (handler != null) updateHandler(handler, entity.level(), entity.blockPosition(), entity);
        }
    }

    private static void updateContainer(Container container, Level level, BlockPos pos, @Nullable Entity entity) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            var stack = container.getItem(slot);
            if (stack.isEmpty()) continue;
            int index = slot;
            update(stack, new SpoilContext(level, pos, entity, replacement -> container.setItem(index, replacement)));
        }
    }

    private static boolean updateHandler(ResourceHandler<ItemResource> handler, @Nullable Level level,
                                         @Nullable BlockPos pos, @Nullable Entity entity) {
        // An automation view may be read-only or represent a remote network. Never extract items to age them.
        if (!(handler instanceof SlotStorage<?>) && !(handler instanceof StacksResourceHandler<?, ?>)) return false;
        var writer = SlotStorage.modifier(handler);
        for (int slot = 0; slot < handler.size(); slot++) {
            var original = handler.getResource(slot);
            if (original.isEmpty()) continue;
            int count = handler.getAmountAsInt(slot);
            var stack = original.toStack(count);
            ISpoilableItem spoilable = GTCapabilityHelper.getSpoilable(stack);
            if (spoilable == null) continue;

            // The handler only returned a copy. Persist both the initial timestamp and the final spoilage result.
            ItemStack[] result = { stack };
            spoilable.updateFreshness(new SpoilContext(level, pos, entity, replacement -> result[0] = replacement), true);
            if (!original.matches(result[0]) || count != result[0].getCount()) {
                writer.set(slot, ItemResource.of(result[0]), result[0].getCount());
            }
        }
        return true;
    }

    public static void spawnEntity(SpoilContext spoilContext, EntityType<? extends Mob> type, int count) {
        if (!(spoilContext.level() instanceof ServerLevel level)) return;

        BlockPos pos = spoilContext.pos();
        if (pos == null) return;

        if (level.getBlockState(pos).isSuffocating(level, pos)) {
            for (Direction side : GTUtil.DIRECTIONS) {
                BlockPos relative = pos.relative(side);
                if (!level.getBlockState(relative).isSuffocating(level, relative)) {
                    pos = relative;
                    break;
                }
            }
        }
        for (int i = 0; i < count; i++) {
            type.spawn(level, pos, EntitySpawnReason.CONVERSION);
        }
    }

    private static class KJSCallWrapper {

        public static void fireKJSEvent(RegisterSpoilablesEvent event) {
            GTCEuStartupEvents.REGISTER_SPOILABLES.post(new RegisterSpoilablesEventJS(event));
        }
    }
}
