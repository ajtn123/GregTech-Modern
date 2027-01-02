package com.gregtechceu.gtceu.api.capability.compat;

import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import com.google.common.math.LongMath;

import java.util.List;

/** The FE traits exposed on one side of a machine. They share the caller's transaction. */
public class EnergyStorageList implements EnergyHandler {

    private final List<EnergyHandler> storages;

    public EnergyStorageList(List<? extends EnergyHandler> storages) {
        this.storages = List.copyOf(storages);
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        int inserted = 0;
        for (var storage : storages) {
            if (inserted == amount) break;
            inserted += storage.insert(amount - inserted, transaction);
        }
        return inserted;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        int extracted = 0;
        for (var storage : storages) {
            if (extracted == amount) break;
            extracted += storage.extract(amount - extracted, transaction);
        }
        return extracted;
    }

    @Override
    public long getAmountAsLong() {
        long stored = 0;
        for (var storage : storages) {
            stored = LongMath.saturatedAdd(stored, storage.getAmountAsLong());
        }
        return stored;
    }

    @Override
    public long getCapacityAsLong() {
        long capacity = 0;
        for (var storage : storages) {
            capacity = LongMath.saturatedAdd(capacity, storage.getCapacityAsLong());
        }
        return capacity;
    }
}
