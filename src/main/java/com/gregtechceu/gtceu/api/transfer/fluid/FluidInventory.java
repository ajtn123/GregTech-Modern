package com.gregtechceu.gtceu.api.transfer.fluid;

import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;

import brachy.modularui.utils.handlers.SlotStorage;

/** A machine-owned fluid storage with writable slots for recipe logic and menu sync. */
public interface FluidInventory extends SlotStorage<FluidResource> {

    default int getTanks() {
        return size();
    }

    default FluidStack getFluidInTank(int tank) {
        return FluidUtil.getStack(this, tank);
    }

    default int getTankCapacity(int tank) {
        return getCapacityAsInt(tank, FluidResource.EMPTY);
    }

    default void setFluidInTank(int tank, FluidStack stack) {
        set(tank, FluidResource.of(stack), stack.getAmount());
    }

    default boolean isFluidValid(int tank, FluidStack stack) {
        return isValid(tank, FluidResource.of(stack));
    }

    default boolean supportsFill(int tank) {
        return true;
    }

    default boolean supportsDrain(int tank) {
        return true;
    }

    default int fill(FluidStack stack, boolean simulate) {
        return StackTransfer.fill(this, stack, simulate);
    }

    default FluidStack drain(FluidStack stack, boolean simulate) {
        return StackTransfer.drain(this, stack, simulate);
    }

    default FluidStack drain(int amount, boolean simulate) {
        return StackTransfer.drain(this, amount, simulate);
    }
}
