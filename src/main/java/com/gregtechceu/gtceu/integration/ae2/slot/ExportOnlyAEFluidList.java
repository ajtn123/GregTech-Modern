package com.gregtechceu.gtceu.integration.ae2.slot;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ExportOnlyAEFluidList extends NotifiableFluidTank implements IConfigurableSlotList {

    @Getter
    @SaveField
    protected ExportOnlyAEFluidSlot[] inventory;

    public ExportOnlyAEFluidList(MetaMachine machine, int slots) {
        this(machine, slots, ExportOnlyAEFluidSlot::new);
    }

    public ExportOnlyAEFluidList(MetaMachine machine, int slots, Supplier<ExportOnlyAEFluidSlot> slotFactory) {
        super(slots, 0, IO.IN);
        this.inventory = new ExportOnlyAEFluidSlot[slots];
        for (int i = 0; i < slots; i++) {
            this.inventory[i] = slotFactory.get();
            this.inventory[i].setOnContentsChanged(this::onContentsChanged);
            this.storages[i] = new FluidStorageDelegate(inventory[i]);
        }
    }

    @Override
    public boolean supportsFill(int tank) {
        return false;
    }

    @Override
    public FluidStack drainInternal(int maxDrain, boolean simulate) {
        for (var tank : inventory) {
            FluidStack stack = tank.getFluid();
            if (!stack.isEmpty()) {
                var taken = drainInternal(stack.copyWithAmount(maxDrain), simulate);
                if (!taken.isEmpty()) return taken;
            }
        }
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drainInternal(FluidStack requested, boolean simulate) {
        int remaining = requested.getAmount();
        for (var tank : inventory) {
            if (remaining == 0) break;
            if (FluidStack.isSameFluidSameComponents(tank.getFluid(), requested)) {
                remaining -= tank.drain(remaining, simulate).getAmount();
            }
        }
        return requested.copyWithAmount(requested.getAmount() - remaining);
    }

    @Override
    public IConfigurableSlot getConfigurableSlot(int index) {
        return inventory[index];
    }

    @Override
    public int getConfigurableSlots() {
        return inventory.length;
    }

    public boolean isAutoPull() {
        return false;
    }

    public boolean isStocking() {
        return false;
    }

    public boolean ownsSlot(ExportOnlyAEFluidSlot testSlot) {
        for (var tank : inventory) {
            if (tank == testSlot) {
                return true;
            }
        }
        return false;
    }

    private static class FluidStorageDelegate extends CustomFluidTank {

        private final ExportOnlyAEFluidSlot fluid;

        public FluidStorageDelegate(ExportOnlyAEFluidSlot fluid) {
            super(0);
            this.fluid = fluid;
        }

        @Override
        @NotNull
        public FluidStack getFluid() {
            return this.fluid.getFluid();
        }

        @Override
        public FluidResource getResource(int index) {
            return fluid.getResource(0);
        }

        @Override
        public long getAmountAsLong(int index) {
            return fluid.getAmountAsLong(0);
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext tx) {
            return 0;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext tx) {
            return fluid.extract(0, resource, amount, tx);
        }

        @Override
        public FluidStack drain(int amount, boolean simulate) {
            return fluid.drain(amount, simulate);
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean simulate) {
            return FluidStack.isSameFluidSameComponents(resource, getFluid()) ?
                    fluid.drain(resource.getAmount(), simulate) : FluidStack.EMPTY;
        }

        @Override
        public boolean supportsFill(int tank) {
            return false;
        }
    }
}
