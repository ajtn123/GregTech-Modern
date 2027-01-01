package com.gregtechceu.gtceu.api.misc.forge;

import com.gregtechceu.gtceu.api.capability.IThermalFluidHandlerItemStack;
import com.gregtechceu.gtceu.api.item.component.ThermalFluidStats;

import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import lombok.Getter;

public class ThermalFluidHandlerItemStack extends FilteredFluidHandlerItemStack implements IThermalFluidHandlerItemStack {

    @Getter
    private final int maxFluidTemperature;
    @Getter
    private final boolean gasProof;
    @Getter
    private final boolean acidProof;
    @Getter
    private final boolean cryoProof;
    @Getter
    private final boolean plasmaProof;

    /**
     * @param access    The item access used to exchange the container when its fluid component changes.
     * @param capacity  The maximum capacity of this fluid tank.
     */
    public ThermalFluidHandlerItemStack(ItemAccess access, int capacity, int maxFluidTemperature,
                                        boolean gasProof, boolean acidProof, boolean cryoProof, boolean plasmaProof) {
        super(access, capacity, fluid -> true);
        this.maxFluidTemperature = maxFluidTemperature;
        this.gasProof = gasProof;
        this.acidProof = acidProof;
        this.cryoProof = cryoProof;
        this.plasmaProof = plasmaProof;
    }

    public ThermalFluidHandlerItemStack(ItemAccess access, ThermalFluidStats stats) {
        super(access, stats.capacity, fluid -> true, stats.allowPartialFill);
        this.maxFluidTemperature = stats.maxFluidTemperature;
        this.gasProof = stats.gasProof;
        this.acidProof = stats.acidProof;
        this.cryoProof = stats.cryoProof;
        this.plasmaProof = stats.plasmaProof;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return super.isValid(index, resource) && (resource.isEmpty() || canFillFluidType(resource.toStack(1)));
    }
}
