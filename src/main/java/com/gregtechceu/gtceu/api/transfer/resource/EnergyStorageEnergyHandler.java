package com.gregtechceu.gtceu.api.transfer.resource;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Nullable;

/**
 * Exposes an {@link IEnergyStorage} as an {@link EnergyHandler}. A legacy energy storage cannot be rolled back, so
 * the energy moved in a transaction is kept pending and applied when the root transaction commits.
 */
@SuppressWarnings("removal")
public class EnergyStorageEnergyHandler implements EnergyHandler {

    private final IEnergyStorage storage;
    /** Energy inserted and extracted in the current transaction, not applied yet. */
    private int pendingInsert, pendingExtract;
    private final SnapshotJournal<int[]> journal = new SnapshotJournal<>() {

        @Override
        protected int[] createSnapshot() {
            return new int[] { pendingInsert, pendingExtract };
        }

        @Override
        protected void revertToSnapshot(int[] snapshot) {
            pendingInsert = snapshot[0];
            pendingExtract = snapshot[1];
        }

        @Override
        protected void onRootCommit(int[] originalState) {
            int insert = pendingInsert, extract = pendingExtract;
            pendingInsert = pendingExtract = 0;
            if (insert > 0) storage.receiveEnergy(insert, false);
            if (extract > 0) storage.extractEnergy(extract, false);
        }
    };

    public EnergyStorageEnergyHandler(IEnergyStorage storage) {
        this.storage = storage;
    }

    public static @Nullable EnergyHandler of(@Nullable IEnergyStorage storage) {
        return storage == null ? null : new EnergyStorageEnergyHandler(storage);
    }

    @Override
    public long getAmountAsLong() {
        return (long) storage.getEnergyStored() + pendingInsert - pendingExtract;
    }

    @Override
    public long getCapacityAsLong() {
        return storage.getMaxEnergyStored();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (amount == 0 || !storage.canReceive()) return 0;
        int accepted = storage.receiveEnergy(pendingInsert + amount, true) - pendingInsert;
        if (accepted <= 0) return 0;
        journal.updateSnapshots(transaction);
        pendingInsert += accepted;
        return accepted;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (amount == 0 || !storage.canExtract()) return 0;
        int given = storage.extractEnergy(pendingExtract + amount, true) - pendingExtract;
        if (given <= 0) return 0;
        journal.updateSnapshots(transaction);
        pendingExtract += given;
        return given;
    }
}
