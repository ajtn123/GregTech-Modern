package com.gregtechceu.gtceu.api.transfer.resource;

import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Snapshot machine-owned state at each transaction depth and notify the machine once on the outer commit. */
public final class TransferJournal<S> extends SnapshotJournal<S> {

    private final Supplier<S> snapshot;
    private final Consumer<S> restore;
    private final Runnable changed;

    public TransferJournal(Supplier<S> snapshot, Consumer<S> restore, Runnable changed) {
        this.snapshot = snapshot;
        this.restore = restore;
        this.changed = changed;
    }

    @Override
    protected S createSnapshot() {
        return snapshot.get();
    }

    @Override
    protected void revertToSnapshot(S previous) {
        restore.accept(previous);
    }

    @Override
    protected void onRootCommit(S previous) {
        changed.run();
    }
}
