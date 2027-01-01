package com.gregtechceu.gtceu.api.transfer.resource;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** A single, replaceable container for recipes and inventory interactions that may change the item type. */
public record FluidContainer(ItemStacksResourceHandler slot, ResourceHandler<FluidResource> handler) {

    public static @Nullable FluidContainer open(ItemStack input) {
        if (input.isEmpty()) return null;
        var slot = new ItemStacksResourceHandler(1);
        slot.set(0, ItemResource.of(input), 1);
        var handler = ItemAccess.forHandlerIndexStrict(slot, 0).getCapability(Capabilities.Fluid.ITEM);
        return handler == null ? null : new FluidContainer(slot, handler);
    }

    public static Optional<FluidStack> contained(ItemStack input) {
        var fluid = FluidUtil.getFirstStackContained(input);
        return fluid.isEmpty() ? Optional.empty() : Optional.of(fluid);
    }

    public ItemStack result() {
        return ItemUtil.getStack(slot, 0);
    }
}
