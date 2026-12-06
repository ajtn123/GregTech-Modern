package com.gregtechceu.gtceu.api.transfer.resource;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * Exposes an {@link IItemHandler} as a {@link ResourceHandler} of items.
 */
@SuppressWarnings("removal")
public class ItemHandlerResourceHandler implements ResourceHandler<ItemResource> {

    private final IItemHandler handler;
    private final Int2ObjectMap<SlotJournal> journals = new Int2ObjectOpenHashMap<>();

    public ItemHandlerResourceHandler(IItemHandler handler) {
        this.handler = handler;
    }

    public static @Nullable ResourceHandler<ItemResource> of(@Nullable IItemHandler handler) {
        return handler == null ? null : new ItemHandlerResourceHandler(handler);
    }

    public IItemHandler getHandler() {
        return handler;
    }

    @Override
    public int size() {
        return handler.getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(handler.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return handler.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return handler.getSlotLimit(index);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return !resource.isEmpty() && handler.isItemValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0) return 0;
        ItemStack remainder = handler.insertItem(index, resource.toStack(amount), true);
        int inserted = amount - remainder.getCount();
        if (inserted <= 0) return 0;
        apply(index, transaction, () -> handler.insertItem(index, resource.toStack(inserted), false));
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || !resource.matches(handler.getStackInSlot(index))) return 0;
        ItemStack simulated = handler.extractItem(index, amount, true);
        if (simulated.isEmpty() || !resource.matches(simulated)) return 0;
        int extracted = simulated.getCount();
        apply(index, transaction, () -> handler.extractItem(index, extracted, false));
        return extracted;
    }

    private void apply(int index, TransactionContext transaction, Runnable change) {
        if (handler instanceof IItemHandlerModifiable modifiable) {
            journals.computeIfAbsent(index, i -> new SlotJournal(modifiable, i)).updateSnapshots(transaction);
            change.run();
        } else {
            new RootCommitJournal(change).updateSnapshots(transaction);
        }
    }

    private static class SlotJournal extends SnapshotJournal<ItemStack> {

        private final IItemHandlerModifiable handler;
        private final int slot;

        SlotJournal(IItemHandlerModifiable handler, int slot) {
            this.handler = handler;
            this.slot = slot;
        }

        @Override
        protected ItemStack createSnapshot() {
            return handler.getStackInSlot(slot).copy();
        }

        @Override
        protected void revertToSnapshot(ItemStack snapshot) {
            handler.setStackInSlot(slot, snapshot);
        }
    }
}
