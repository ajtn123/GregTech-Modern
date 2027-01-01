package com.gregtechceu.gtceu.api.transfer.resource;

import com.gregtechceu.gtceu.api.capability.recipe.IO;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/** One access policy for indexed and bulk transfers. DelegatingResourceHandler forwards bulk calls directly. */
public class FilteredHandler<T extends Resource> extends DelegatingResourceHandler<T> {

    private final BiPredicate<T, Integer> input;
    private final BiPredicate<T, Integer> output;

    public FilteredHandler(ResourceHandler<T> storage, BiPredicate<T, Integer> input, BiPredicate<T, Integer> output) {
        super(storage);
        this.input = input;
        this.output = output;
    }

    public static ResourceHandler<ItemResource> items(List<? extends ResourceHandler<ItemResource>> inventories, IO io,
                                                      Predicate<ItemStack> input, Predicate<ItemStack> output) {
        return new FilteredHandler<>(new CombinedResourceHandler<>(inventories),
                (item, amount) -> io.support(IO.IN) && input.test(item.toStack(amount)),
                (item, amount) -> io.support(IO.OUT) && output.test(item.toStack(amount)));
    }

    public static ResourceHandler<FluidResource> fluids(List<? extends ResourceHandler<FluidResource>> tanks, IO io,
                                                        Predicate<FluidStack> input, Predicate<FluidStack> output) {
        return new FilteredHandler<>(new CombinedResourceHandler<>(tanks),
                (fluid, amount) -> io.support(IO.IN) && input.test(fluid.toStack(amount)),
                (fluid, amount) -> io.support(IO.OUT) && output.test(fluid.toStack(amount)));
    }

    @Override
    public boolean isValid(int index, T resource) {
        return resource.isEmpty() || (input.test(resource, 1) || output.test(resource, 1)) && super.isValid(index, resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext tx) {
        return input.test(resource, amount) ? super.insert(index, resource, amount, tx) : 0;
    }

    @Override
    public int insert(T resource, int amount, TransactionContext tx) {
        return input.test(resource, amount) ? super.insert(resource, amount, tx) : 0;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext tx) {
        return output.test(resource, amount) ? super.extract(index, resource, amount, tx) : 0;
    }

    @Override
    public int extract(T resource, int amount, TransactionContext tx) {
        return output.test(resource, amount) ? super.extract(resource, amount, tx) : 0;
    }
}
