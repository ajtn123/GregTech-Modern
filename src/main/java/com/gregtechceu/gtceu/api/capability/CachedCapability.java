package com.gregtechceu.gtceu.api.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * A capability of one side of one block, looked up again only when the block invalidates its capabilities, with the
 * handler adapted once per lookup. For the neighbours that machines and pipes move contents to on most ticks.
 * <p>
 * Uses a {@link BlockCapabilityCache} on a server level and a plain lookup elsewhere. A cache is only as fresh as the
 * block's invalidation: blocks that change what they expose must call {@link Level#invalidateCapabilities(BlockPos)}.
 *
 * @param <C> the capability's type
 * @param <T> the adapted handler's type
 */
public final class CachedCapability<C, T> {

    private final Level level;
    private final BlockCapability<C, @Nullable Direction> capability;
    private final BlockPos pos;
    private final @Nullable Direction side;
    private final Function<C, T> adapter;
    private final @Nullable BlockCapabilityCache<C, @Nullable Direction> cache;
    private @Nullable C lastRaw;
    private @Nullable T last;

    private CachedCapability(Level level, BlockCapability<C, @Nullable Direction> capability, BlockPos pos,
                             @Nullable Direction side, Function<C, T> adapter, BooleanSupplier isValid) {
        this.level = level;
        this.capability = capability;
        this.pos = pos.immutable();
        this.side = side;
        this.adapter = adapter;
        this.cache = level instanceof ServerLevel serverLevel ?
                BlockCapabilityCache.create(capability, serverLevel, this.pos, side, isValid, () -> {}) : null;
    }

    /**
     * @param isValid whether the owner still uses the cache; once false, the level stops notifying it
     */
    public static <C> CachedCapability<C, C> of(BlockCapability<C, @Nullable Direction> capability, Level level,
                                                BlockPos pos, @Nullable Direction side, BooleanSupplier isValid) {
        return new CachedCapability<>(level, capability, pos, side, Function.identity(), isValid);
    }

    /** The item handler of the block beside {@code pos}, on the side facing it. */
    public static CachedCapability<ResourceHandler<ItemResource>, IItemHandler> adjacentItems(Level level,
                                                                                              BlockPos pos,
                                                                                              Direction facing,
                                                                                              BooleanSupplier isValid) {
        return new CachedCapability<>(level, Capabilities.Item.BLOCK, pos.relative(facing), facing.getOpposite(),
                GTCapabilityHelper::asItemHandler, isValid);
    }

    /** The fluid handler of the block beside {@code pos}, on the side facing it. */
    public static CachedCapability<ResourceHandler<FluidResource>, IFluidHandler> adjacentFluids(Level level,
                                                                                                 BlockPos pos,
                                                                                                 Direction facing,
                                                                                                 BooleanSupplier isValid) {
        return new CachedCapability<>(level, Capabilities.Fluid.BLOCK, pos.relative(facing), facing.getOpposite(),
                GTCapabilityHelper::asFluidHandler, isValid);
    }

    /** The capability of the block beside {@code pos}, on the side facing it. */
    public static <C> CachedCapability<C, C> adjacent(BlockCapability<C, @Nullable Direction> capability,
                                                      Level level, BlockPos pos, Direction facing,
                                                      BooleanSupplier isValid) {
        return of(capability, level, pos.relative(facing), facing.getOpposite(), isValid);
    }

    public @Nullable T get() {
        C raw = cache != null ? cache.getCapability() : level.getCapability(capability, pos, side);
        if (raw != lastRaw) {
            lastRaw = raw;
            last = raw == null ? null : adapter.apply(raw);
        }
        return last;
    }

    public boolean isPresent() {
        return get() != null;
    }

    /** Whether this cache looks up the given level, position and side. */
    public boolean matches(Level level, BlockPos pos, @Nullable Direction side) {
        return this.level == level && this.pos.equals(pos) && this.side == side;
    }
}
