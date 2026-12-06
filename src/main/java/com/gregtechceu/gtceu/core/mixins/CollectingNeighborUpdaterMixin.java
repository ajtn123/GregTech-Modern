package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.utils.NeighborUpdateSource;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Records the source of the updates vanilla sends to all neighbors of a block.
 */
@Mixin(targets = "net.minecraft.world.level.redstone.CollectingNeighborUpdater$MultiNeighborUpdate")
public abstract class CollectingNeighborUpdaterMixin {

    @Shadow
    @Final
    private BlockPos sourcePos;

    @WrapOperation(method = "runNext",
                   at = @At(value = "INVOKE",
                            target = "Lnet/minecraft/world/level/redstone/NeighborUpdater;executeUpdate(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;Z)V"))
    private void gtceu$recordSource(Level level, BlockState state, BlockPos pos, Block block,
                                    Orientation orientation, boolean movedByPiston, Operation<Void> original) {
        NeighborUpdateSource.run(sourcePos,
                () -> original.call(level, state, pos, block, orientation, movedByPiston));
    }
}
