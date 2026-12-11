package com.gregtechceu.gtceu.api.capability;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.common.machine.trait.EnchantmentSlotTrait;

import org.jetbrains.annotations.Nullable;

public interface IMiner extends IRecipeLogicMachine {

    boolean drainInput(boolean simulate);

    /** The miner's enchanted book slot, if it has one. */
    default @Nullable EnchantmentSlotTrait getEnchantmentSlot() {
        return null;
    }

    static int getWorkingArea(int maximumRadius) {
        return maximumRadius * 2 + 1;
    }
}
