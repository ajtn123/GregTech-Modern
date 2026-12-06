package com.gregtechceu.gtceu.api.transfer.resource;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.function.Function;

/**
 * Exposes a legacy {@link IFluidHandlerItem}, which changes its own item stack, as the fluid
 * {@link ResourceHandler} of an {@link ItemAccess}. Each change runs the legacy handler on a copy of one item and
 * exchanges that item through the access, so the transaction can roll it back.
 * <p>
 * As with {@link FluidHandlerResourceHandler}, index 0 stands for the whole handler.
 */
@SuppressWarnings("removal")
public class FluidItemResourceHandler implements ResourceHandler<FluidResource> {

    private final ItemAccess access;
    private final Function<ItemStack, ? extends IFluidHandlerItem> factory;

    public FluidItemResourceHandler(ItemAccess access, Function<ItemStack, ? extends IFluidHandlerItem> factory) {
        this.access = access;
        this.factory = factory;
    }

    /**
     * @param factory creates the legacy handler of an item stack, which it may change
     */
    public static FluidItemResourceHandler of(ItemAccess access,
                                              Function<ItemStack, ? extends IFluidHandlerItem> factory) {
        return new FluidItemResourceHandler(access, factory);
    }

    private IFluidHandlerItem view() {
        return factory.apply(access.getResource().toStack(1));
    }

    @Override
    public int size() {
        return access.getResource().isEmpty() ? 0 : view().getTanks();
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(view().getFluidInTank(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return view().getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return view().getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return !resource.isEmpty() && view().isFluidValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return index == 0 ? insert(resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return index == 0 ? extract(resource, amount, transaction) : 0;
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || access.getAmount() < 1) return 0;
        IFluidHandlerItem handler = view();
        int filled = handler.fill(resource.toStack(amount), IFluidHandler.FluidAction.EXECUTE);
        if (filled <= 0) return 0;
        return replaceItem(handler.getContainer(), transaction) ? filled : 0;
    }

    @Override
    public int extract(FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || access.getAmount() < 1) return 0;
        IFluidHandlerItem handler = view();
        FluidStack drained = handler.drain(resource.toStack(amount), IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty() || !resource.matches(drained)) return 0;
        return replaceItem(handler.getContainer(), transaction) ? drained.getAmount() : 0;
    }

    private boolean replaceItem(ItemStack container, TransactionContext transaction) {
        if (container.isEmpty()) {
            return access.extract(access.getResource(), 1, transaction) == 1;
        }
        return access.exchange(ItemResource.of(container), 1, transaction) == 1;
    }
}
