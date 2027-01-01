package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.transfer.item.ItemInventory;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

@Accessors(chain = true)
@NullMarked
public class ItemHandlerProxyTrait extends MachineTrait implements ItemInventory, ICapabilityTrait {

    @Getter
    public final IO capabilityIO;
    @Setter
    @Getter
    @Nullable
    public ItemInventory proxy;

    public ItemHandlerProxyTrait(IO capabilityIO) {
        super();
        this.capabilityIO = capabilityIO;
    }

    //////////////////////////////////////
    // ******* Capability ********//
    //////////////////////////////////////

    @Override
    public int size() {
        return proxy == null ? 0 : proxy.size();
    }

    @Override
    public ItemResource getResource(int slot) {
        return proxy == null ? ItemResource.EMPTY : proxy.getResource(slot);
    }

    @Override
    public long getAmountAsLong(int slot) {
        return proxy == null ? 0 : proxy.getAmountAsLong(slot);
    }

    @Override
    public long getCapacityAsLong(int slot, ItemResource resource) {
        return proxy == null ? 0 : proxy.getCapacityAsLong(slot, resource);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return proxy != null && proxy.isValid(slot, resource);
    }

    @Override
    public void set(int slot, ItemResource resource, int amount) {
        if (proxy != null) proxy.set(slot, resource, amount);
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount, TransactionContext tx) {
        return proxy != null && canCapInput() ? proxy.insert(slot, resource, amount, tx) : 0;
    }

    @Override
    public int extract(int slot, ItemResource resource, int amount, TransactionContext tx) {
        return proxy != null && canCapOutput() ? proxy.extract(slot, resource, amount, tx) : 0;
    }

    public boolean isEmpty() {
        return proxy == null || ResourceHandlerUtil.isEmpty(proxy);
    }

    public void exportToNearby(Direction... facings) {
        if (isEmpty()) return;
        var level = getMachine().getLevel();
        var pos = getMachine().getBlockPos();
        for (Direction facing : facings) {
            var filter = getMachine().getItemCapFilter(facing, IO.OUT);
            GTTransferUtils.getAdjacentItemHandler(level, pos, facing)
                    .ifPresent(adj -> GTTransferUtils.transferItemsFiltered(this, adj, filter));
        }
    }
}
