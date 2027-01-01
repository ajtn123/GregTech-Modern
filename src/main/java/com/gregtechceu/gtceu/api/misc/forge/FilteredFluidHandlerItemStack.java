package com.gregtechceu.gtceu.api.misc.forge;

import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.function.Predicate;

public class FilteredFluidHandlerItemStack extends ItemAccessFluidHandler {

    private final Predicate<FluidStack> filter;
    private final boolean partial;

    public FilteredFluidHandlerItemStack(ItemAccess access, int capacity, Predicate<FluidStack> filter) {
        this(access, capacity, filter, true);
    }

    protected FilteredFluidHandlerItemStack(ItemAccess access, int capacity, Predicate<FluidStack> filter,
                                             boolean partial) {
        super(access, GTDataComponents.FLUID_CONTENT.get(), capacity);
        this.filter = filter;
        this.partial = partial;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return super.isValid(index, resource) && (resource.isEmpty() || filter.test(resource.toStack(capacity)));
    }

    @Override
    protected ItemResource update(ItemResource item, int index, FluidResource fluid, int amount) {
        if (amount == 0) return item.without(component);
        if (!partial && amount != capacity) return ItemResource.EMPTY;
        return super.update(item, index, fluid, amount);
    }
}
