package com.gregtechceu.gtceu.common.pipelike.cable;

import com.gregtechceu.gtceu.api.capability.CachedCapability;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.pipenet.IRoutePath;
import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

public class EnergyRoutePath implements IRoutePath<IEnergyContainer> {

    private final CableBlockEntity targetPipe;
    @Getter
    private final BlockPos targetPipePos;
    @Getter
    private final Direction targetFacing;
    @Getter
    private final int distance;
    @Getter
    private final CableBlockEntity[] path;
    @Getter
    private final long maxLoss;

    public EnergyRoutePath(BlockPos targetPipePos, Direction targetFacing, CableBlockEntity[] path, int distance,
                           long maxLoss) {
        this.targetPipe = path[path.length - 1];
        this.targetPipePos = targetPipePos;
        this.targetFacing = targetFacing;
        this.path = path;
        this.distance = distance;
        this.maxLoss = maxLoss;
    }

    // routes live until their net changes, so they keep their target's handler between transfers
    private @Nullable CachedCapability<?, IEnergyContainer> handlerCache;

    @Nullable
    public IEnergyContainer getHandler(Level world) {
        if (handlerCache == null) {
            handlerCache = CachedCapability.adjacent(GTCapability.CAPABILITY_ENERGY_CONTAINER, world,
                    targetPipePos, targetFacing, () -> !targetPipe.isRemoved());
        }
        return handlerCache.get();
    }
}
