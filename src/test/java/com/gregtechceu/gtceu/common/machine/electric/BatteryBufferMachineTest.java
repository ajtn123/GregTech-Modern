package com.gregtechceu.gtceu.common.machine.electric;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.Objects;

/**
 * Batteries that together exceed a long: the buffer shows the limit, and it is finished only once all are full.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class BatteryBufferMachineTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "BatteryBuffer")
    public static void largeBatteriesTest(GameTestHelper helper) {
        var buffer = (BatteryBufferMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.BATTERY_BUFFER_16[GTValues.UHV]);
        // all of the sixteen batteries are full, except for one that lacks 1000 EU
        for (int slot = 0; slot < 16; slot++) {
            var battery = GTItems.ULTIMATE_BATTERY.asStack();
            var electric = Objects.requireNonNull(GTCapabilityHelper.getElectricItem(battery));
            electric.charge(electric.getMaxCharge() - (slot == 0 ? 1000 : 0), electric.getTier(), true, false);
            buffer.getBatteryInventory().setStackInSlot(slot, battery);
        }

        var energy = buffer.energyContainer;
        helper.assertValueEqual(energy.getEnergyCapacity(), Long.MAX_VALUE, "Capacity");
        helper.assertValueEqual(energy.getEnergyStored(), Long.MAX_VALUE, "Stored energy");
        helper.assertValueEqual(energy.getEnergyCanBeInserted(), 1000L, "Free space");
        helper.assertFalse(buffer.getState() == BatteryBufferMachine.State.FINISHED,
                "The buffer was finished before its last battery was full");

        var last = Objects.requireNonNull(
                GTCapabilityHelper.getElectricItem(buffer.getBatteryInventory().getStackInSlot(0)));
        last.charge(1000, last.getTier(), true, false);
        energy.getEnergyStored();
        helper.assertValueEqual(energy.getEnergyCanBeInserted(), 0L, "Free space when full");
        helper.assertTrue(buffer.getState() == BatteryBufferMachine.State.FINISHED, "A full buffer was not finished");
        helper.succeed();
    }
}
