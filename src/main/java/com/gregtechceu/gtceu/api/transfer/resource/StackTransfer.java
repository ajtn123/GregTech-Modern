package com.gregtechceu.gtceu.api.transfer.resource;

import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.transfer.fluid.FluidInventory;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.List;

/**
 * Stack-oriented operations at game logic boundaries. A simulation performs the same operation but leaves
 * the transaction uncommitted. Code that already owns a transaction calls the handler directly.
 */
public final class StackTransfer {

    private StackTransfer() {}

    public static ItemStack extractItem(ResourceHandler<ItemResource> handler, int slot, int amount, boolean simulate) {
        if (amount <= 0) return ItemStack.EMPTY;
        ItemResource resource = handler.getResource(slot);
        if (resource.isEmpty()) return ItemStack.EMPTY;
        try (var tx = Transaction.openRoot()) {
            int taken = handler.extract(slot, resource, amount, tx);
            if (!simulate) tx.commit();
            return resource.toStack(taken);
        }
    }

    public static int fill(ResourceHandler<FluidResource> handler, FluidStack stack, boolean simulate) {
        if (stack.isEmpty()) return 0;
        try (var tx = Transaction.openRoot()) {
            int inserted = handler.insert(FluidResource.of(stack), stack.getAmount(), tx);
            if (!simulate) tx.commit();
            return inserted;
        }
    }

    public static FluidStack drain(ResourceHandler<FluidResource> handler, FluidStack stack, boolean simulate) {
        if (stack.isEmpty()) return FluidStack.EMPTY;
        try (var tx = Transaction.openRoot()) {
            var resource = FluidResource.of(stack);
            int taken = handler.extract(resource, stack.getAmount(), tx);
            if (!simulate) tx.commit();
            return resource.toStack(taken);
        }
    }

    public static FluidStack drain(ResourceHandler<FluidResource> handler, int amount, boolean simulate) {
        if (amount <= 0) return FluidStack.EMPTY;
        try (var tx = Transaction.openRoot()) {
            var taken = ResourceHandlerUtil.extractFirst(handler, fluid -> true, amount, tx);
            if (taken == null) return FluidStack.EMPTY;
            if (!simulate) tx.commit();
            return taken.resource().toStack(taken.amount());
        }
    }

    /** Internal drains include stocking hatches whose source is the live ME network. */
    public static FluidStack drainInputs(List<? extends FluidInventory> inputs, FluidStack stack, boolean simulate) {
        int remaining = stack.getAmount();
        for (var port : inputs) {
            if (remaining <= 0) break;
            var request = stack.copyWithAmount(remaining);
            var drained = port instanceof NotifiableFluidTank tank ? tank.drainInternal(request, simulate) :
                    port.drain(request, simulate);
            remaining -= drained.getAmount();
        }
        return stack.copyWithAmount(stack.getAmount() - remaining);
    }
}
