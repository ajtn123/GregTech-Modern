package com.gregtechceu.gtceu.common.machine.trait.miner;

/**
 * The arithmetic of miner enchantments, from the GTO edition (49eb2549 and 896fbeef).
 * <ul>
 * <li>Fortune raises the cost by its expected yield, {@code 1 + L/2}; the drops themselves come from the loot
 * table with a Fortune pickaxe.</li>
 * <li>Efficiency speeds mining as it speeds a pickaxe: {@code (base + L² + 1) / base}.</li>
 * <li>Unbreaking cuts the cost to {@code 1/(L+1)}, the share of uses a pickaxe with it loses durability on.</li>
 * </ul>
 * When the miner cannot pay for the full boost, Fortune's cost and Efficiency's speed are scaled back together
 * until it can.
 */
public final class MinerEnchantments {

    private MinerEnchantments() {}

    /** The expected yield of Fortune {@code level}, which sets its cost. */
    public static double getFortuneMultiplier(int level) {
        return 1.0D + Math.max(0, level) / 2.0D;
    }

    /** How much faster Efficiency {@code level} mines, for a pickaxe of {@code baseToolSpeed}. */
    public static double getSpeedMultiplier(int level, double baseToolSpeed) {
        if (level <= 0) return 1.0D;
        double base = baseToolSpeed > 0 ? baseToolSpeed : 1.0D;
        return (base + (double) level * level + 1.0D) / base;
    }

    /** The share of the cost left with Unbreaking {@code level}. */
    public static double getPowerSavingMultiplier(int level) {
        return level <= 0 ? 1.0D : 1.0D / (level + 1);
    }

    /** The ticks per block at {@code speedMultiplier}, at least 1. */
    public static int getActiveSpeed(int baseSpeed, double speedMultiplier) {
        if (speedMultiplier <= 1.0D) return baseSpeed;
        return Math.max(1, (int) Math.round(baseSpeed / speedMultiplier));
    }

    /**
     * The cost to pay this tick and the boosts it buys. Unbreaking's saving always applies. When {@code available}
     * falls short of the full cost, Fortune and Efficiency are scaled to {@code 1 + (m - 1)k} for the largest
     * {@code k} in [0, 1] that fits. When even the discounted base cost does not fit, it is returned and the caller
     * stops.
     */
    public static Resolved resolveCost(long baseCost, long available, double fortuneMultiplier,
                                       double speedMultiplier, double powerSaving) {
        if (baseCost <= 0) return new Resolved(baseCost, 1.0D, 1.0D);
        double discounted = baseCost * powerSaving;
        long minCost = Math.max(1L, (long) Math.ceil(discounted));
        if (fortuneMultiplier <= 1.0D && speedMultiplier <= 1.0D) return new Resolved(minCost, 1.0D, 1.0D);
        double k;
        if (available >= discounted * fortuneMultiplier * speedMultiplier) {
            k = 1.0D;
        } else if (available <= discounted) {
            k = 0.0D;
        } else {
            // discounted * (1 + (f - 1)k) * (1 + (s - 1)k) = available
            double a = (fortuneMultiplier - 1.0D) * (speedMultiplier - 1.0D);
            double b = (fortuneMultiplier - 1.0D) + (speedMultiplier - 1.0D);
            double c = 1.0D - available / discounted;
            k = a > 1.0E-9D ? (-b + Math.sqrt(b * b - 4.0D * a * c)) / (2.0D * a) : -c / b;
            k = Math.max(0.0D, Math.min(1.0D, k));
        }
        double fortune = 1.0D + (fortuneMultiplier - 1.0D) * k;
        double speed = 1.0D + (speedMultiplier - 1.0D) * k;
        long cost = (long) Math.ceil(discounted * fortune * speed);
        if (available >= minCost) cost = Math.min(cost, available);
        return new Resolved(Math.max(cost, minCost), fortune, speed);
    }

    /**
     * @param cost              what to drain this tick
     * @param fortuneMultiplier the Fortune boost paid for
     * @param speedMultiplier   the Efficiency boost paid for
     */
    public record Resolved(long cost, double fortuneMultiplier, double speedMultiplier) {}
}
