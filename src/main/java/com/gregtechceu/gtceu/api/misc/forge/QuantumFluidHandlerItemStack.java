package com.gregtechceu.gtceu.api.misc.forge;

import com.gregtechceu.gtceu.api.item.datacomponents.LargeFluidContent;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.utils.GTMath;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** The item component stores a long count even though one individual transfer has an int limit. */
public final class QuantumFluidHandlerItemStack implements ResourceHandler<FluidResource> {

    private final ItemAccess access;
    private final Item item;
    private final long capacity;

    public QuantumFluidHandlerItemStack(ItemAccess access, long capacity) {
        this.access = access;
        this.item = access.getResource().getItem();
        this.capacity = capacity;
    }

    private LargeFluidContent contents() {
        var container = access.getResource();
        return container.is(item) ? container.getOrDefault(GTDataComponents.LARGE_FLUID_CONTENT, LargeFluidContent.EMPTY) :
                LargeFluidContent.EMPTY;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(contents().stored());
    }

    @Override
    public long getAmountAsLong(int index) {
        return contents().amount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return capacity;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return access.getResource().is(item);
    }

    private boolean replace(FluidResource fluid, long amount, TransactionContext tx) {
        var result = amount == 0 ? access.getResource().without(GTDataComponents.LARGE_FLUID_CONTENT) :
                access.getResource().with(GTDataComponents.LARGE_FLUID_CONTENT,
                        new LargeFluidContent(fluid.toStack(GTMath.saturatedCast(amount)), amount));
        return access.exchange(result, 1, tx) == 1;
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext tx) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (access.getAmount() != 1 || !isValid(index, resource)) return 0;
        var stored = contents();
        if (stored.amount() > 0 && !resource.matches(stored.stored())) return 0;
        int inserted = (int) Math.min(amount, Math.max(0L, capacity - stored.amount()));
        return inserted > 0 && replace(resource, stored.amount() + inserted, tx) ? inserted : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext tx) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        var stored = contents();
        if (access.getAmount() != 1 || !resource.matches(stored.stored())) return 0;
        int taken = (int) Math.min(amount, stored.amount());
        return taken > 0 && replace(resource, stored.amount() - taken, tx) ? taken : 0;
    }
}
