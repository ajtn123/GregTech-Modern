// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.machine.trait.notifiable;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ManaRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Bounded 64-bit mana storage for a recipe input or output. External sidedness belongs to the machine. */
public final class NotifiableManaContainer extends NotifiableRecipeHandlerTrait<Long> {

    private final IO handlerIO;
    private final long capacity;

    @SaveField
    @SyncToClient
    private long stored;

    public NotifiableManaContainer(IO handlerIO, long capacity) {
        if (handlerIO != IO.IN && handlerIO != IO.OUT) {
            throw new IllegalArgumentException("Mana recipe storage must have one recipe direction");
        }
        if (capacity < 0) throw new IllegalArgumentException("Negative mana capacity");
        this.handlerIO = handlerIO;
        this.capacity = capacity;
    }

    public long getCapacity() {
        return capacity;
    }

    public long getStored() {
        return Math.clamp(stored, 0L, capacity);
    }

    /** Returns the nonnegative amount actually accepted, or acceptable in simulation. */
    public long insert(long amount, boolean simulate) {
        long current = getStored();
        long accepted = Math.min(Math.max(amount, 0), capacity - current);
        if (!simulate && accepted > 0) store(current + accepted);
        return accepted;
    }

    /** Returns the nonnegative amount actually extracted, or extractable in simulation. */
    public long extract(long amount, boolean simulate) {
        long current = getStored();
        long extracted = Math.min(Math.max(amount, 0), current);
        if (!simulate && extracted > 0) store(current - extracted);
        return extracted;
    }

    private void store(long amount) {
        stored = amount;
        syncDataHolder.markClientSyncFieldDirty("stored");
        notifyListeners();
    }

    @Override
    public List<Long> handleRecipeInner(IO io, @Nullable GTRecipe recipe, List<Long> left, boolean simulate) {
        if (io != handlerIO || !isRecipeHandlingActive() || left.stream().anyMatch(amount -> amount < 0)) return left;
        long current = getStored();
        long available = io == IO.IN ? current : capacity - current;
        long remaining = available;
        List<Long> leftovers = new ArrayList<>();
        for (long amount : left) {
            // Consume the shared budget even during simulation, without summing potentially overflowing requests.
            long moved = Math.min(remaining, amount);
            remaining -= moved;
            if (amount > moved) leftovers.add(amount - moved);
        }
        long moved = available - remaining;
        if (!simulate && moved > 0) store(io == IO.IN ? current - moved : current + moved);
        return leftovers;
    }

    @Override
    public IO getHandlerIO() {
        return handlerIO;
    }

    @Override
    public List<Object> getContents() {
        return List.of(getStored());
    }

    @Override
    public double getTotalContentAmount() {
        return getStored();
    }

    @Override
    public RecipeCapability<Long> getCapability() {
        return ManaRecipeCapability.CAP;
    }
}
