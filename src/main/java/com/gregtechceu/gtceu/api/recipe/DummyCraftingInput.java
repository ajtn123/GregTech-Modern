package com.gregtechceu.gtceu.api.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import org.jetbrains.annotations.NotNull;

public class DummyCraftingInput extends CraftingInput {

    private final ResourceHandler<ItemResource> itemTransfer;

    public DummyCraftingInput(ResourceHandler<ItemResource> itemHandler) {
        super(0, 0, createInventory(itemHandler));
        this.itemTransfer = itemHandler;
    }

    @Override
    public int size() {
        return this.itemTransfer.size();
    }

    @Override
    public boolean isEmpty() {
        for (int slot = 0; slot < this.size(); slot++) {
            if (!this.getItem(slot).isEmpty())
                return false;
        }

        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return slot >= this.size() || slot < 0 ? ItemStack.EMPTY : ItemUtil.getStack(this.itemTransfer, slot);
    }

    private static NonNullList<ItemStack> createInventory(ResourceHandler<ItemResource> itemHandler) {
        NonNullList<ItemStack> inv = NonNullList.withSize(itemHandler.size(), ItemStack.EMPTY);

        for (int slot = 0; slot < itemHandler.size(); slot++) {
            ItemStack stack = ItemUtil.getStack(itemHandler, slot);

            if (stack.isEmpty())
                continue;

            ItemStack stackCopy = stack.copy();
            inv.set(slot, stackCopy);
        }

        return inv;
    }
}
