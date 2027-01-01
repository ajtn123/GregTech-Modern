package com.gregtechceu.gtceu.api.transfer.item;

import com.gregtechceu.gtceu.api.transfer.resource.FilteredHandler;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

/** Apply the same cover rule to normal transfers, robotic arm bundles and virtual pipe networks. */
public final class ItemHandlerDelegate extends FilteredHandler<ItemResource> implements IVirtualItemHandler {

    private final BiPredicate<ItemResource, Integer> accepts;

    public ItemHandlerDelegate(ResourceHandler<ItemResource> storage, BiPredicate<ItemResource, Integer> input,
                               BiPredicate<ItemResource, Integer> output) {
        super(storage, input, output);
        this.accepts = input;
    }

    @Override
    public int insertBundle(ItemResource item, int amount, TransactionContext tx) {
        return accepts.test(item, amount) ? GTTransferUtils.insertBundle(getDelegate(), item, amount, tx) : 0;
    }

    @Override
    public void stockInventoryItems(ResourceHandler<ItemResource> source, ITransferAmountLimiter limiter,
                                    ToIntFunction<ItemStack> keep) {
        GTTransferUtils.stockInventoryItems(source, getDelegate(), limiter,
                stack -> accepts.test(ItemResource.of(stack), stack.getCount()) ? keep.applyAsInt(stack) : 0);
    }
}
