package com.gregtechceu.gtceu.common.cover.data;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;

import org.jspecify.annotations.NullMarked;

import javax.annotation.ParametersAreNonnullByDefault;

@NullMarked
@ParametersAreNonnullByDefault
public enum FilterMode {

    FILTER_INSERT("filter_insert"),
    FILTER_EXTRACT("filter_extract"),
    FILTER_BOTH("filter_both");

    public static final FilterMode[] VALUES = values();

    public final String localeName;

    FilterMode(String localeName) {
        this.localeName = localeName;
    }

    public static String getTitle() {
        return "cover.filter.mode.title";
    }

    public String getTooltip() {
        return "cover.filter.mode." + this.localeName;
    }

    /**
     * The mode a new filter cover starts in: extraction on output buses and hatches, whose auto-output it then
     * filters, and insertion elsewhere. From the GTO edition (da69c5d3); GregTech started every filter on insertion,
     * which with flow disabled stopped an output bus outright.
     */
    public static FilterMode defaultFor(ICoverable coverHolder) {
        var machine = MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getBlockPos());
        return machine instanceof TieredIOPartMachine part && part.getIo() == IO.OUT ? FILTER_EXTRACT : FILTER_INSERT;
    }

    public boolean filters(IO io) {
        return (this == FILTER_INSERT && io.support(IO.IN)) || (this == FILTER_EXTRACT && io.support(IO.OUT)) ||
                (this == FILTER_BOTH);
    }
}
