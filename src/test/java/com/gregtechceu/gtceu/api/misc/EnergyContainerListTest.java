package com.gregtechceu.gtceu.api.misc;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.List;

/**
 * Energy hatches near the limit of a long add up to the limit instead of turning negative, and amperages above
 * 32 bits are compacted like small ones.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class EnergyContainerListTest {

    private record Hatch(long voltage, long amperage) implements IEnergyContainer {

        @Override
        public long acceptEnergyFromNetwork(Direction side, long voltage, long amperage) {
            return 0;
        }

        @Override
        public boolean inputsEnergy(Direction side) {
            return true;
        }

        @Override
        public long changeEnergy(long differenceAmount) {
            return 0;
        }

        @Override
        public long getEnergyStored() {
            return Long.MAX_VALUE - 1;
        }

        @Override
        public long getEnergyCapacity() {
            return Long.MAX_VALUE;
        }

        @Override
        public long getInputAmperage() {
            return amperage;
        }

        @Override
        public long getInputVoltage() {
            return voltage;
        }
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "EnergyContainerList")
    public static void totalsStopAtTheLimitTest(GameTestHelper helper) {
        // each hatch alone exceeds a long, and so do two of them together
        var hatch = new Hatch(Long.MAX_VALUE, 3);
        var list = new EnergyContainerList(List.of(hatch, hatch));
        helper.assertValueEqual(list.getInputVoltage(), Long.MAX_VALUE, "Input voltage");
        helper.assertValueEqual(list.getInputAmperage(), 1L, "Input amperage");
        helper.assertValueEqual(list.getEnergyStored(), Long.MAX_VALUE, "Stored energy");
        helper.assertValueEqual(list.getEnergyCapacity(), Long.MAX_VALUE, "Capacity");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "EnergyContainerList")
    public static void largeAmperagesTest(GameTestHelper helper) {
        amperage(helper, 3, 1);
        amperage(helper, 8, 2);
        amperage(helper, 16, 1);
        // 4^17 and 2 * 4^17, which do not fit in 32 bits, and a large prime
        amperage(helper, 1L << 34, 1);
        amperage(helper, 1L << 35, 2);
        amperage(helper, (1L << 61) - 1, 1);
        helper.succeed();
    }

    private static void amperage(GameTestHelper helper, long hatches, long expected) {
        var stack = EnergyContainerList.calculateVoltageAmperage(1L << 62, hatches);
        helper.assertValueEqual(stack.amperage(), expected, "Amperage for " + hatches + " A of hatches");
        helper.assertValueEqual(stack.voltage(), (1L << 62) / expected, "Voltage for " + hatches + " A of hatches");
    }
}
