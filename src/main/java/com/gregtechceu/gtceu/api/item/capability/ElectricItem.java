package com.gregtechceu.gtceu.api.item.capability;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.api.item.datacomponents.SimpleEnergyContent;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

import lombok.AllArgsConstructor;

import java.util.function.Supplier;

@AllArgsConstructor
public class ElectricItem implements IElectricItem {

    protected final Supplier<DataComponentType<SimpleEnergyContent>> componentType;
    protected ItemStack container;

    protected final long maxCharge;
    protected final int tier;

    protected final boolean chargeable;
    protected final boolean canProvideEnergyExternally;
    /** GTO: how many amps of its own voltage the item takes or gives per tick */
    protected final long transferAmps;

    public ElectricItem(ItemStack container, long maxCharge, int tier, boolean chargeable,
                        boolean canProvideEnergyExternally) {
        this(container, maxCharge, tier, chargeable, canProvideEnergyExternally, 1);
    }

    public ElectricItem(ItemStack container, long maxCharge, int tier, boolean chargeable,
                        boolean canProvideEnergyExternally, long transferAmps) {
        componentType = GTDataComponents.ENERGY_CONTENT;
        this.container = container;
        if (container.has(componentType)) {
            this.maxCharge = getMaxCharge();
        } else {
            this.maxCharge = maxCharge;
            // do this here to force the max charge to be set on the stats
            setMaxChargeOverride(maxCharge);
        }
        this.tier = tier;
        this.chargeable = chargeable;
        this.canProvideEnergyExternally = canProvideEnergyExternally;
        this.transferAmps = transferAmps;
    }

    public void setCharge(long change) {
        container.update(componentType, new SimpleEnergyContent(maxCharge, 0),
                content -> content.withCharge(change));
    }

    public void setMaxChargeOverride(long maxCharge) {
        container.update(componentType, new SimpleEnergyContent(maxCharge, 0),
                content -> content.withMaxCharge(maxCharge));
    }

    @Override
    public long getTransferLimit() {
        return GTValues.V[getTier()] * transferAmps;
    }

    @Override
    public long getMaxCharge() {
        if (!container.has(componentType)) {
            return maxCharge;
        }
        return container.get(componentType).maxCharge();
    }

    public long getCharge() {
        if (!container.has(componentType)) {
            return 0;
        }
        var content = container.get(componentType);
        // An infinitely charged item is always full, as in GTM 1.7
        return content.infinite() ? getMaxCharge() : content.charge();
    }

    /** Whether the item never runs out; it then reports full charge and discharging leaves it unchanged. */
    public boolean isInfinite() {
        return container.has(componentType) && container.get(componentType).infinite();
    }

    public void setInfiniteCharge(boolean infiniteCharge) {
        container.update(componentType, new SimpleEnergyContent(maxCharge, 0),
                content -> content.withInfinite(infiniteCharge));
    }

    @Override
    public boolean canProvideChargeExternally() {
        return this.canProvideEnergyExternally;
    }

    @Override
    public boolean chargeable() {
        return chargeable;
    }

    @Override
    public boolean isDischargeMode() {
        if (!container.has(componentType)) {
            return false;
        }
        return container.get(componentType).dischargeMode();
    }

    @Override
    public void setDischargeMode(boolean dischargeMode) {
        container.update(componentType, new SimpleEnergyContent(maxCharge, 0),
                content -> content.withDischargeMode(dischargeMode));
    }

    @Override
    public long charge(long amount, int chargerTier, boolean ignoreTransferLimit, boolean simulate) {
        if (container.getCount() != 1) {
            return 0L;
        }
        if ((chargeable || amount == Long.MAX_VALUE) && (chargerTier >= tier) && amount > 0L) {
            long canReceive = getMaxCharge() - getCharge();
            if (!ignoreTransferLimit) {
                amount = Math.min(amount, getTransferLimit());
            }
            long charged = Math.min(amount, canReceive);
            if (!simulate) {
                setCharge(getCharge() + charged);
            }
            return charged;
        }
        return 0;
    }

    @Override
    public long discharge(long amount, int chargerTier, boolean ignoreTransferLimit, boolean externally,
                          boolean simulate) {
        if (container.getCount() != 1) {
            return 0L;
        }
        if ((canProvideEnergyExternally || !externally || amount == Long.MAX_VALUE) && (chargerTier >= tier) &&
                amount > 0L) {
            if (!ignoreTransferLimit) {
                amount = Math.min(amount, getTransferLimit());
            }
            long charge = getCharge();
            long discharged = Math.min(amount, charge);
            if (!simulate && !isInfinite()) {
                setCharge(charge - discharged);
            }
            return discharged;
        }
        return 0;
    }

    @Override
    public int getTier() {
        return tier;
    }
}
