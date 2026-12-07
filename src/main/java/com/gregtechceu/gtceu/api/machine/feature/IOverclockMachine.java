package com.gregtechceu.gtceu.api.machine.feature;

import com.gregtechceu.gtceu.api.GTValues;

public interface IOverclockMachine extends IMachineFeature {

    int getOverclockTier();

    void setOverclockTier(int tier);

    int getMaxOverclockTier();

    int getMinOverclockTier();

    default long getOverclockVoltage() {
        return GTValues.V[getOverclockTier()];
    }

    /** GTO: the highest overclock count limit, which leaves overclocking uncapped in practice. */
    int MAX_OVERCLOCK_COUNT = 30;

    /**
     * GTO: how many times recipes on this machine may overclock; 0 disables overclocking.
     */
    default int getOverclockCountLimit() {
        return MAX_OVERCLOCK_COUNT;
    }

    default void setOverclockCountLimit(int count) {}
}
