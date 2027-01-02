package com.gregtechceu.gtceu.api.capability.compat;

import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.GTMath;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import com.google.common.math.LongMath;
import org.jetbrains.annotations.Nullable;

public class FeCompat {

    /**
     * Conversion ratio used by energy converters
     */
    public static int ratio(boolean feToEu) {
        return feToEu ? ConfigHolder.INSTANCE.compat.energy.feToEuRatio :
                ConfigHolder.INSTANCE.compat.energy.euToFeRatio;
    }

    /**
     * Converts eu to fe, using specified ratio
     *
     * @return fe
     */
    public static int toFe(long eu, int ratio) {
        return GTMath.saturatedCast(toFeLong(eu, ratio));
    }

    /**
     * Converts eu to fe, using specified ratio, and returns as a long.
     * Can be used for overflow protection.
     *
     * @return fe
     */
    public static long toFeLong(long eu, int ratio) {
        return LongMath.saturatedMultiply(eu, ratio);
    }

    /**
     * Converts eu to fe, using a specified ratio, and with a specified upper bound.
     * This can be useful for dealing with int-overflows when converting from a long to an int.
     *
     * @return fe
     */
    public static int toFeBounded(long eu, int ratio, int max) {
        return (int) Math.min(max, toFeLong(eu, ratio));
    }

    /**
     * Converts fe to eu, using specified ratio
     *
     * @return eu
     */
    public static long toEu(long fe, int ratio) {
        return fe / ratio;
    }

    /**
     * Insert at most the given EU into an FE handler. Pass a transaction to include the charge in a larger
     * operation, or null to commit it immediately. Returns the number of whole EU accepted.
     */
    public static long insertEu(EnergyHandler storage, long amountEU, @Nullable TransactionContext parent) {
        return transferEu(storage::insert, amountEU, parent);
    }

    /** Withdraw whole EU at the same rate as insertion into the wrapped FE storage. */
    public static long extractEu(EnergyHandler storage, long amountEU, @Nullable TransactionContext parent) {
        return transferEu(storage::extract, amountEU, parent);
    }

    @FunctionalInterface
    private interface Transfer {

        int move(int amount, TransactionContext transaction);
    }

    private static long transferEu(Transfer transfer, long amountEU, @Nullable TransactionContext parent) {
        if (amountEU <= 0) return 0;
        int ratio = ratio(false);
        int request = (int) Math.min(amountEU, Integer.MAX_VALUE / ratio) * ratio;
        int whole;
        try (var tx = Transaction.open(parent)) {
            int moved = transfer.move(request, tx);
            whole = moved - moved % ratio;
            if (whole == 0) return 0;
            if (moved == whole) {
                tx.commit();
                return whole / ratio;
            }
        }
        // The first attempt moved a fractional EU and was rolled back. Some handlers only accept exact
        // amounts, so verify the rounded retry before it can change the caller's transaction.
        try (var tx = Transaction.open(parent)) {
            if (transfer.move(whole, tx) != whole) return 0;
            tx.commit();
            return whole / ratio;
        }
    }
}
