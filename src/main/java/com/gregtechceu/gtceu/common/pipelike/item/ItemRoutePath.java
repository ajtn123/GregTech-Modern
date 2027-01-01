package com.gregtechceu.gtceu.common.pipelike.item;

import com.gregtechceu.gtceu.api.capability.CachedCapability;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ItemPipeProperties;
import com.gregtechceu.gtceu.api.pipenet.IRoutePath;
import com.gregtechceu.gtceu.common.blockentity.ItemPipeBlockEntity;
import com.gregtechceu.gtceu.utils.FacingPos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class ItemRoutePath implements IRoutePath<ResourceHandler<ItemResource>> {

    @Getter
    private final ItemPipeBlockEntity targetPipe;
    @NotNull
    @Getter
    private final Direction targetFacing;
    @Getter
    private final int distance;
    @Getter
    private final ItemPipeProperties properties;
    private final Predicate<ItemStack> filters;
    @Getter
    private final boolean restrictive;

    public ItemRoutePath(ItemPipeBlockEntity targetPipe, @NotNull Direction facing, int distance,
                         ItemPipeProperties properties, boolean restrictive,
                         List<Predicate<ItemStack>> filters) {
        this.targetPipe = targetPipe;
        this.targetFacing = facing;
        this.distance = distance;
        this.properties = properties;
        this.restrictive = restrictive;
        this.filters = stack -> {
            for (Predicate<ItemStack> filter : filters)
                if (!filter.test(stack)) return false;
            return true;
        };
    }

    @Override
    public @NotNull BlockPos getTargetPipePos() {
        return targetPipe.getBlockPos();
    }

    // routes live until their net changes, so they keep their target's handler and covers between transfers
    private @Nullable CachedCapability<ResourceHandler<ItemResource>> handlerCache;
    private @Nullable CachedCapability<ICoverable> coverableCache;

    @Override
    public @Nullable ResourceHandler<ItemResource> getHandler(Level world) {
        if (handlerCache == null) {
            handlerCache = CachedCapability.adjacentItems(world, getTargetPipePos(), targetFacing,
                    () -> !targetPipe.isRemoved());
        }
        return handlerCache.get();
    }

    /** The cover on the side of the target block that faces the pipe, if any. */
    public @Nullable CoverBehavior getTargetCover(Level world) {
        if (coverableCache == null) {
            coverableCache = CachedCapability.adjacent(GTCapability.CAPABILITY_COVERABLE, world, getTargetPipePos(),
                    targetFacing, () -> !targetPipe.isRemoved());
        }
        var coverable = coverableCache.get();
        return coverable == null ? null : coverable.getCoverAtSide(targetFacing.getOpposite());
    }

    public boolean matchesFilters(ItemStack stack) {
        return filters.test(stack);
    }

    public FacingPos toFacingPos() {
        return new FacingPos(getTargetPipePos(), targetFacing);
    }
}
