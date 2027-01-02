package com.gregtechceu.gtceu.api.capability.compat;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.utils.GTMath;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import com.google.common.math.LongMath;

public class EUToFEProvider implements IEnergyContainer {

    private final EnergyHandler energyStorage;
    /** FE already paid for by a whole EU packet but not yet delivered to the receiver. */
    private long feBuffer;

    public EUToFEProvider(EnergyHandler energyStorage) {
        this.energyStorage = energyStorage;
    }

    @Override
    public long acceptEnergyFromNetwork(Direction facing, long voltage, long amperage) {
        if (voltage <= 0 || amperage <= 0) return 0;
        int ratio = FeCompat.ratio(false);
        if (voltage > Long.MAX_VALUE / ratio) return 0; // a single packet must fit in the buffer
        long packet = FeCompat.toFeLong(voltage, ratio);
        long offered = LongMath.saturatedAdd(feBuffer, LongMath.saturatedMultiply(packet, amperage));
        int accepted;
        try (var tx = Transaction.openRoot()) {
            accepted = energyStorage.insert(GTMath.saturatedCast(offered), tx);
            if (accepted == 0) return 0;
            tx.commit();
        }

        // Spend the previous remainder first. A packet can be larger than a single int-sized FE transfer.
        if (accepted <= feBuffer) {
            feBuffer -= accepted;
            return 0;
        }
        long fresh = accepted - feBuffer;
        long partial = fresh % packet;
        feBuffer = partial == 0 ? 0 : packet - partial;
        return Math.ceilDiv(fresh, packet);
    }

    @Override
    public long changeEnergy(long delta) {
        if (delta < 0) {
            long amount = delta == Long.MIN_VALUE ? Long.MAX_VALUE : -delta;
            return -FeCompat.extractEu(energyStorage, amount, null);
        }
        return FeCompat.insertEu(energyStorage, delta, null);
    }

    @Override
    public long getEnergyCapacity() {
        return FeCompat.toEu(energyStorage.getCapacityAsLong(), FeCompat.ratio(false));
    }

    @Override
    public long getEnergyStored() {
        return FeCompat.toEu(energyStorage.getAmountAsLong(), FeCompat.ratio(false));
    }

    /** An FE handler can accept energy even when its reported capacity suggests it is full. */
    @Override
    public long getEnergyCanBeInserted() {
        return Math.max(1, getEnergyCapacity() - getEnergyStored());
    }

    @Override
    public long getInputAmperage() {
        return getInputVoltage() == 0 ? 0 : 2;
    }

    @Override
    public long getInputVoltage() {
        try (var probe = Transaction.openRoot()) {
            int maxInput = energyStorage.insert(Integer.MAX_VALUE, probe);
            if (maxInput == 0) return 0;
            return GTValues.V[GTUtil.getTierByVoltage(FeCompat.toEu(maxInput, FeCompat.ratio(false)))];
        }
    }

    @Override
    public boolean inputsEnergy(Direction facing) {
        // Keep a full receiver connected. Only an actual insertion determines how much it accepts.
        return energyStorage.getCapacityAsLong() > 0;
    }

    /**
     * Wrapped FE-consumers should not be able to output EU.
     */
    @Override
    public boolean outputsEnergy(Direction facing) {
        return false;
    }

    /**
     * Hide this BlockEntity EU-capability in TOP. Allows FE-machines to
     * "silently" accept EU without showing their charge in EU in TOP.
     * Let the machine display it in FE instead, however it chooses to.
     */
    @Override
    public boolean isOneProbeHidden() {
        return true;
    }
}
