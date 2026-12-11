package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.datacomponents.LargeItemContent;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import org.jetbrains.annotations.Nullable;

/**
 * A super or quantum chest item. A filled one takes in matching items, and drains matching items out of container
 * items such as backpacks. From the GTO edition (6534928d9).
 */
public class QuantumChestMachineItem extends SuperStorageMachineItem {

    private final long capacity;

    public QuantumChestMachineItem(MetaMachineBlock block, Properties properties, long capacity) {
        super(block, properties);
        this.capacity = capacity;
    }

    @Override
    protected @Nullable ItemStack deposit(ItemStack stack, ItemStack source, Player player) {
        if (stack == source) return null;
        var content = stack.get(GTDataComponents.LARGE_ITEM_CONTENT);
        if (content == null || content.stored().isEmpty() || content.amount() <= 0) return null;
        if (source.isEmpty()) return source;

        var container = GTCapabilityHelper.getItemHandlerItem(source);
        if (container == null) {
            int fits = fits(stack, source);
            store(stack, fits);
            source.shrink(fits);
            return source;
        }
        // Only a single container, so a stack of containers cannot duplicate its contents
        if (source.getCount() != 1) return source;
        for (int slot = 0; slot < container.getSlots(); slot++) {
            var preview = container.extractItem(slot, Integer.MAX_VALUE, true);
            if (preview.isEmpty()) continue;
            int fits = fits(stack, preview);
            if (fits == 0) continue;
            var extracted = container.extractItem(slot, fits, false);
            int stored = fits(stack, extracted);
            store(stack, stored);
            extracted.shrink(stored);
            if (!extracted.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player,
                        ItemHandlerHelper.insertItemStacked(container, extracted, false));
            }
        }
        return source;
    }

    /** How many of {@code items} match the stored item and fit. */
    private int fits(ItemStack stack, ItemStack items) {
        var content = stack.getOrDefault(GTDataComponents.LARGE_ITEM_CONTENT, LargeItemContent.EMPTY);
        if (!ItemStack.isSameItemSameComponents(items, content.stored())) return 0;
        return (int) Math.min(items.getCount(), Math.max(0, capacity - content.amount()));
    }

    private static void store(ItemStack stack, int count) {
        if (count <= 0) return;
        var content = stack.getOrDefault(GTDataComponents.LARGE_ITEM_CONTENT, LargeItemContent.EMPTY);
        stack.set(GTDataComponents.LARGE_ITEM_CONTENT, content.withAmount(content.amount() + count));
    }
}
