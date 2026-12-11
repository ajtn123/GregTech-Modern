package com.gregtechceu.gtceu.api.misc;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.Arrays;

import static com.gregtechceu.gtceu.api.GTValues.*;

/**
 * GTO's dual chamber pressurization modes: how several energy hatches raise a multiblock's recipe tier.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class DualChamberTest {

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
            return 0;
        }

        @Override
        public long getEnergyCapacity() {
            return voltage * 64;
        }

        @Override
        public long getInputAmperage() {
            return amperage;
        }

        @Override
        public long getInputVoltage() {
            return voltage;
        }

        @Override
        public long getInputPerSec() {
            return 0;
        }

        @Override
        public long getOutputPerSec() {
            return 0;
        }

        @Override
        public boolean supportsBigIntEnergyValues() {
            return false;
        }
    }

    private static EnergyContainerList hatches(int... tiers) {
        return new EnergyContainerList(Arrays.stream(tiers).mapToObj(t -> new Hatch(V[t], 2)).toList());
    }

    private static void check(GameTestHelper helper, EnergyContainerList list, int mode, int tier, String what) {
        helper.assertValueEqual(WorkableElectricMultiblockMachine.boostedVoltage(list, mode), V[tier],
                "Mode " + mode + ", " + what);
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "DualChamber")
    public static void modesTest(GameTestHelper helper) {
        var single = hatches(HV);
        var pair = hatches(HV, HV);
        var mixed = hatches(HV, HV, MV);
        var lowPair = hatches(HV, MV);
        for (int mode = 1; mode <= 3; mode++) check(helper, single, mode, HV, "one HV hatch");
        for (int mode = 1; mode <= 3; mode++) check(helper, pair, mode, EV, "two HV hatches");
        // GregTech's rule: two at the highest voltage boost, whatever else is there
        check(helper, mixed, 1, EV, "two HV and one MV");
        check(helper, lowPair, 1, HV, "one HV and one MV");
        // normal: every hatch must match
        check(helper, mixed, 2, HV, "two HV and one MV");
        check(helper, lowPair, 2, HV, "one HV and one MV");
        // expert: the lowest hatch sets the tier
        check(helper, mixed, 3, HV, "two HV and one MV");
        check(helper, lowPair, 3, HV, "one HV and one MV");
        check(helper, hatches(MV, MV, MV), 3, HV, "three MV");
        helper.succeed();
    }
}
