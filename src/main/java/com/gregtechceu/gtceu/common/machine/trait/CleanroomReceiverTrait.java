package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;

import lombok.Setter;
import org.jetbrains.annotations.Nullable;

public class CleanroomReceiverTrait extends MachineTrait {

    @Setter
    protected @Nullable CleanroomProviderTrait cleanroomProvider;
    /** A part's own provider, which serves the machine beside a cleanroom around it. */
    @Setter
    protected @Nullable CleanroomProviderTrait partProvider;

    public CleanroomReceiverTrait() {
        cleanroomProvider = null;
    }

    /**
     * Whether an active cleanroom of {@code type}'s tier or higher serves this machine: a sterile cleanroom also
     * runs plain cleanroom recipes. From the GTO edition (3f0bae10); GregTech required the exact type.
     */
    public boolean hasActiveCleanroom(CleanroomType type) {
        return serves(cleanroomProvider, type) || serves(partProvider, type);
    }

    private static boolean serves(@Nullable CleanroomProviderTrait provider, CleanroomType type) {
        return provider != null && provider.isActive() && provider.provides(type);
    }

    public void removeCleanroom() {
        cleanroomProvider = null;
    }
}
