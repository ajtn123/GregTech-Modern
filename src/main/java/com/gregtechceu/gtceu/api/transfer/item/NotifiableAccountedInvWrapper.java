package com.gregtechceu.gtceu.api.transfer.item;

import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;

import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Arrays;

/** Internal inventories used by the miner, including output-only buses. */
public class NotifiableAccountedInvWrapper extends CombinedResourceHandler<ItemResource> {

    public NotifiableAccountedInvWrapper(ItemInventory... handlers) {
        super(Arrays.stream(handlers)
                .map(handler -> handler instanceof NotifiableItemStackHandler port ? port.internalInventory() : handler)
                .toList());
    }
}
