package com.gregtechceu.gtceu.api.transfer.item;

import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import brachy.modularui.utils.handlers.SlotStorage;

/**
 * A writable item inventory owned by a GT machine. Use the native resource handler for automation.
 * Recipes and menu sync also need direct indexed access to the stacks.
 */
public interface ItemInventory extends SlotStorage<ItemResource> {

    default int getSlots() {
        return size();
    }

    default ItemStack getStackInSlot(int slot) {
        return ItemUtil.getStack(this, slot);
    }

    default void setStackInSlot(int slot, ItemStack stack) {
        set(slot, ItemResource.of(stack), stack.getCount());
    }

    default int getSlotLimit(int slot) {
        return getCapacityAsInt(slot, ItemResource.EMPTY);
    }

    default boolean isItemValid(int slot, ItemStack stack) {
        return isValid(slot, ItemResource.of(stack));
    }

    default ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return ItemUtil.insertItemReturnRemaining(this, slot, stack, simulate, null);
    }

    default ItemStack extractItem(int slot, int amount, boolean simulate) {
        return StackTransfer.extractItem(this, slot, amount, simulate);
    }
}
