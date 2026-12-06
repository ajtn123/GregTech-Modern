package com.gregtechceu.gtceu.api.transfer.resource;

import com.gregtechceu.gtceu.api.transfer.fluid.IFluidHandlerModifiable;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Nullable;

/**
 * Exposes an {@link IFluidHandler} as a {@link ResourceHandler} of fluids.
 * <p>
 * A legacy fluid handler fills and drains the handler as a whole, not a given tank. So index 0 stands for the whole
 * handler and the other indices accept and give nothing; the index-free {@link #insert(FluidResource, int,
 * TransactionContext)} and {@link #extract(FluidResource, int, TransactionContext)} use the whole handler too.
 */
@SuppressWarnings("removal")
public class FluidHandlerResourceHandler implements ResourceHandler<FluidResource> {

    private final IFluidHandler handler;
    private final @Nullable TankJournal journal;

    public FluidHandlerResourceHandler(IFluidHandler handler) {
        this.handler = handler;
        this.journal = handler instanceof IFluidHandlerModifiable modifiable ? new TankJournal(modifiable) : null;
    }

    public static @Nullable ResourceHandler<FluidResource> of(@Nullable IFluidHandler handler) {
        return handler == null ? null : new FluidHandlerResourceHandler(handler);
    }

    public IFluidHandler getHandler() {
        return handler;
    }

    @Override
    public int size() {
        return handler.getTanks();
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(handler.getFluidInTank(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return handler.getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return handler.getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return !resource.isEmpty() && handler.isFluidValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return index == 0 ? insert(resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return index == 0 ? extract(resource, amount, transaction) : 0;
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0) return 0;
        int filled = handler.fill(resource.toStack(amount), IFluidHandler.FluidAction.SIMULATE);
        if (filled <= 0) return 0;
        apply(transaction, () -> handler.fill(resource.toStack(filled), IFluidHandler.FluidAction.EXECUTE));
        return filled;
    }

    @Override
    public int extract(FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0) return 0;
        FluidStack drained = handler.drain(resource.toStack(amount), IFluidHandler.FluidAction.SIMULATE);
        if (drained.isEmpty() || !resource.matches(drained)) return 0;
        int extracted = drained.getAmount();
        apply(transaction, () -> handler.drain(resource.toStack(extracted), IFluidHandler.FluidAction.EXECUTE));
        return extracted;
    }

    private void apply(TransactionContext transaction, Runnable change) {
        if (journal != null) {
            journal.updateSnapshots(transaction);
            change.run();
        } else {
            new RootCommitJournal(change).updateSnapshots(transaction);
        }
    }

    private static class TankJournal extends SnapshotJournal<FluidStack[]> {

        private final IFluidHandlerModifiable handler;

        TankJournal(IFluidHandlerModifiable handler) {
            this.handler = handler;
        }

        @Override
        protected FluidStack[] createSnapshot() {
            FluidStack[] tanks = new FluidStack[handler.getTanks()];
            for (int i = 0; i < tanks.length; i++) {
                tanks[i] = handler.getFluidInTank(i).copy();
            }
            return tanks;
        }

        @Override
        protected void revertToSnapshot(FluidStack[] snapshot) {
            for (int i = 0; i < snapshot.length; i++) {
                handler.setFluidInTank(i, snapshot[i]);
            }
        }
    }
}
