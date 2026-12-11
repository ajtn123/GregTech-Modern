package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

public class CleanroomProviderTrait extends MachineTrait {

    @Getter
    @Setter
    private Set<CleanroomType> providedTypes;
    @Getter
    @Setter
    private boolean isActive;

    public CleanroomProviderTrait() {
        this(Set.of(CleanroomType.CLEANROOM));
    }

    public CleanroomProviderTrait(Set<CleanroomType> providedTypes) {
        super();
        this.providedTypes = new ObjectOpenHashSet<>(providedTypes);
        this.isActive = false;
    }

    /** Whether this provides {@code type}: a type of the same or a higher tier. */
    public boolean provides(CleanroomType type) {
        for (CleanroomType provided : providedTypes) {
            if (provided.getTier() >= type.getTier()) return true;
        }
        return false;
    }
}
