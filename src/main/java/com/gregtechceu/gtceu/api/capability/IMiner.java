package com.gregtechceu.gtceu.api.capability;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.common.machine.trait.EnchantmentSlotTrait;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

import org.jetbrains.annotations.Nullable;

public interface IMiner extends IRecipeLogicMachine {

    boolean drainInput(boolean simulate);

    /** Maximum blocks on one layer per operation. Energy and pipe movement are handled once per tick. */
    default int batchSize() {
        return 1;
    }

    /** Used both while scanning and immediately before processing a queued position. */
    default boolean isMiningTarget(BlockState state) {
        return state.is(Tags.Blocks.ORES);
    }

    /** Handle a selected non-ore target without generating ore loot. False keeps it queued for retry. */
    default boolean mineSpecialTarget(ServerLevel level, BlockPos pos, BlockState state) {
        return false;
    }

    /** The miner's enchanted book slot, if it has one. */
    default @Nullable EnchantmentSlotTrait getEnchantmentSlot() {
        return null;
    }

    static int getWorkingArea(int maximumRadius) {
        return maximumRadius * 2 + 1;
    }
}
