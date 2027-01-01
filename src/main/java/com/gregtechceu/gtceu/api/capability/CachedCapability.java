package com.gregtechceu.gtceu.api.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * A capability of one side of a block. Used for the neighbours that machines and pipes access on most ticks.
 * <p>
 * Uses a {@link BlockCapabilityCache} on a server level and a plain lookup elsewhere. A cache is only as fresh as the
 * block's invalidation: blocks that change what they expose must call {@link Level#invalidateCapabilities(BlockPos)}.
 *
 * @param <C> the capability's type
 */
public final class CachedCapability<C> {

    private final Level level;
    private final BlockCapability<C, @Nullable Direction> capability;
    private final BlockPos pos;
    private final @Nullable Direction side;
    private final @Nullable BlockCapabilityCache<C, @Nullable Direction> cache;

    private CachedCapability(Level level, BlockCapability<C, @Nullable Direction> capability, BlockPos pos,
                             @Nullable Direction side, BooleanSupplier isValid) {
        this.level = level;
        this.capability = capability;
        this.pos = pos.immutable();
        this.side = side;
        this.cache = level instanceof ServerLevel serverLevel ?
                BlockCapabilityCache.create(capability, serverLevel, this.pos, side, isValid, () -> {}) : null;
    }

    /**
     * @param isValid whether the owner still uses the cache; once false, the level stops notifying it
     */
    public static <C> CachedCapability<C> of(BlockCapability<C, @Nullable Direction> capability, Level level,
                                                BlockPos pos, @Nullable Direction side, BooleanSupplier isValid) {
        return new CachedCapability<>(level, capability, pos, side, isValid);
    }

    /** The item handler of the block beside {@code pos}, on the side facing it. */
    public static CachedCapability<ResourceHandler<ItemResource>> adjacentItems(
            Level level, BlockPos pos, Direction facing, BooleanSupplier isValid) {
        return adjacent(Capabilities.Item.BLOCK, level, pos, facing, isValid);
    }

    public static CachedCapability<ResourceHandler<FluidResource>> adjacentFluids(
            Level level, BlockPos pos, Direction facing, BooleanSupplier isValid) {
        return adjacent(Capabilities.Fluid.BLOCK, level, pos, facing, isValid);
    }

    public static <C> CachedCapability<C> adjacent(BlockCapability<C, @Nullable Direction> capability,
                                                      Level level, BlockPos pos, Direction facing,
                                                      BooleanSupplier isValid) {
        return of(capability, level, pos.relative(facing), facing.getOpposite(), isValid);
    }

    public @Nullable C get() {
        return cache != null ? cache.getCapability() : level.getCapability(capability, pos, side);
    }

    public boolean isPresent() {
        return get() != null;
    }

    /** Whether this cache looks up the given level, position and side. */
    public boolean matches(Level level, BlockPos pos, @Nullable Direction side) {
        return this.level == level && this.pos.equals(pos) && this.side == side;
    }
}
