package com.gregtechceu.gtceu.common.pipelike.fluidpipe;

import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.api.transfer.fluid.FluidInventory;
import com.gregtechceu.gtceu.common.blockentity.FluidPipeBlockEntity;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Iterator;

public class PipeTankList implements FluidInventory, Iterable<CustomFluidTank> {

    private final FluidPipeBlockEntity pipe;
    private final CustomFluidTank[] tanks;
    private final Direction facing;
    private final RootCommitJournal[] received;

    public PipeTankList(FluidPipeBlockEntity pipe, Direction facing, CustomFluidTank... fluidTanks) {
        this.tanks = fluidTanks;
        this.pipe = pipe;
        this.facing = facing;
        this.received = new RootCommitJournal[tanks.length];
        for (int i = 0; i < tanks.length; i++) {
            var tank = tanks[i];
            received[i] = new RootCommitJournal(() -> {
                if (tank.getFluid().isEmpty()) return;
                pipe.receivedFrom(facing);
                pipe.checkAndDestroy(tank.getFluid());
            });
        }
    }

    private int findChannel(FluidResource resource, int preferred) {
        int empty = -1;
        for (int i = 0; i < tanks.length; i++) {
            var fluid = tanks[i].getFluid();
            if (fluid.isEmpty()) {
                if (empty == -1 || i == preferred) empty = i;
            } else if (resource.matches(fluid)) {
                return i;
            }
        }
        return empty;
    }

    @Override
    public int size() {
        return tanks.length;
    }

    @Override
    public FluidResource getResource(int index) {
        return tanks[index].getResource(0);
    }

    @Override
    public long getAmountAsLong(int index) {
        return tanks[index].getAmountAsLong(0);
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return tanks[index].getCapacityAsLong(0, resource);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return tanks[index].isValid(0, resource);
    }

    @Override
    public void set(int index, FluidResource resource, int amount) {
        tanks[index].set(0, resource, amount);
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext tx) {
        int channel = findChannel(resource, -1);
        return channel < 0 ? 0 : fillChannel(channel, resource, amount, tx);
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext tx) {
        if (index != findChannel(resource, index)) return 0;
        return fillChannel(index, resource, amount, tx);
    }

    private int fillChannel(int index, FluidResource resource, int amount, TransactionContext tx) {
        if (facing != null && pipe.isBlocked(facing)) return 0;
        int filled = tanks[index].insert(0, resource, amount, tx);
        // Trial moves must not change the routing mask, leak fluid or destroy a pipe.
        if (filled > 0) received[index].updateSnapshots(tx);
        return filled;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext tx) {
        return tanks[index].extract(0, resource, amount, tx);
    }

    @Override
    @NotNull
    public Iterator<CustomFluidTank> iterator() {
        return Arrays.stream(tanks).iterator();
    }
}
