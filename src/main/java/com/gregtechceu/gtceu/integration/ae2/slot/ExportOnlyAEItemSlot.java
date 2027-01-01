package com.gregtechceu.gtceu.integration.ae2.slot;

import com.gregtechceu.gtceu.api.transfer.item.ItemInventory;
import com.gregtechceu.gtceu.integration.ae2.utils.AEUtil;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import appeng.api.stacks.GenericStack;
import org.jetbrains.annotations.Nullable;

public class ExportOnlyAEItemSlot extends ExportOnlyAESlot implements ItemInventory {

    public ExportOnlyAEItemSlot() {
        super();
    }

    public ExportOnlyAEItemSlot(@Nullable GenericStack config, @Nullable GenericStack stock) {
        super(config, stock);
    }

    @Override
    public void addStack(GenericStack stack) {
        if (this.stock == null) {
            this.stock = stack;
        } else {
            this.stock = GenericStack.sum(this.stock, stack);
        }
        onContentsChanged();
    }

    @Override
    public void setStock(@Nullable GenericStack stack) {
        if (this.stock == null && stack == null) {
            return;
        } else if (stack == null) {
            this.stock = null;
        } else {
            if (stack.equals(stock)) return;
            this.stock = stack;
        }
        onContentsChanged();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot == 0 && stock != null ? AEUtil.toItemStack(stock) : ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(getStackInSlot(0));
    }

    @Override
    public long getAmountAsLong(int index) {
        return stock == null ? 0 : stock.amount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return Integer.MAX_VALUE;
    }

    @Override
    public void set(int index, ItemResource resource, int amount) {
        // Only ME configuration and network synchronisation can replace the stock.
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return false;
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext tx) {
        return 0;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext tx) {
        return index == 0 && resource.matches(getStackInSlot(0)) ? extractStored(amount, tx) : 0;
    }

    public void onContentsChanged() {
        if (onContentsChanged != null) {
            onContentsChanged.run();
        }
    }

    @Override
    public ExportOnlyAEItemSlot copy() {
        return new ExportOnlyAEItemSlot(
                this.config == null ? null : copy(this.config),
                this.stock == null ? null : copy(this.stock));
    }
}
