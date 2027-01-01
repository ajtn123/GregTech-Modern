package com.gregtechceu.gtceu.api.transfer.item;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/// Implemented by item handlers that can accept a stack of items as a single indivisible unit.
public interface IBundleInsertable extends ResourceHandler<ItemResource> {

    /** Insert a bundle without spreading it across independent inventories. */
    int insertBundle(ItemResource resource, int amount, TransactionContext tx);
}
