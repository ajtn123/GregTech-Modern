package com.gregtechceu.gtceu.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;

/**
 * The position of the block that caused the neighbor update being handled. 26.1 no longer passes it to
 * {@code neighborChanged}; GT's mixins record it for the updates that know it.
 */
public final class NeighborUpdateSource {

    private static final ThreadLocal<@Nullable BlockPos> SOURCE = new ThreadLocal<>();

    private NeighborUpdateSource() {}

    /**
     * @return the position of the block that caused the current neighbor update, or null if it is unknown
     */
    public static @Nullable BlockPos get() {
        return SOURCE.get();
    }

    /**
     * Runs an update with a known source position.
     */
    public static void run(BlockPos source, Runnable update) {
        BlockPos previous = SOURCE.get();
        SOURCE.set(source);
        try {
            update.run();
        } finally {
            SOURCE.set(previous);
        }
    }

    /**
     * Sends a neighbor update to {@code pos}, telling it that the block at {@code source} changed.
     */
    public static void neighborChanged(Level level, BlockPos pos, Block block, BlockPos source) {
        run(source, () -> level.neighborChanged(pos, block, null));
    }
}
