package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.transfer.fluid.FluidInventory;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

@Accessors(chain = true)
public class FluidTankProxyTrait extends MachineTrait implements FluidInventory, ICapabilityTrait {

    @Getter
    public final IO capabilityIO;
    @Setter
    @Getter
    public @Nullable FluidInventory proxy;

    public FluidTankProxyTrait(IO capabilityIO) {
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
    public FluidResource getResource(int tank) {
        return proxy == null ? FluidResource.EMPTY : proxy.getResource(tank);
    }

    @Override
    public long getAmountAsLong(int tank) {
        return proxy == null ? 0 : proxy.getAmountAsLong(tank);
    }

    @Override
    public long getCapacityAsLong(int tank, FluidResource resource) {
        return proxy == null ? 0 : proxy.getCapacityAsLong(tank, resource);
    }

    @Override
    public boolean isValid(int tank, FluidResource resource) {
        return proxy != null && proxy.isValid(tank, resource);
    }

    @Override
    public void set(int tank, FluidResource resource, int amount) {
        if (proxy != null) proxy.set(tank, resource, amount);
    }

    @Override
    public int insert(int tank, FluidResource resource, int amount, TransactionContext tx) {
        return proxy != null && canCapInput() ? proxy.insert(tank, resource, amount, tx) : 0;
    }

    @Override
    public int extract(int tank, FluidResource resource, int amount, TransactionContext tx) {
        return proxy != null && canCapOutput() ? proxy.extract(tank, resource, amount, tx) : 0;
    }

    public boolean isEmpty() {
        return proxy == null || ResourceHandlerUtil.isEmpty(proxy);
    }

    public void exportToNearby(Direction... facings) {
        if (isEmpty()) return;
        var level = getMachine().getLevel();
        var pos = getMachine().getBlockPos();
        for (Direction facing : facings) {
            var filter = getMachine().getFluidCapFilter(facing, IO.OUT);
            GTTransferUtils.getAdjacentFluidHandler(level, pos, facing)
                    .ifPresent(adj -> GTTransferUtils.transferFluidsFiltered(this, adj, filter));
        }
    }
}
