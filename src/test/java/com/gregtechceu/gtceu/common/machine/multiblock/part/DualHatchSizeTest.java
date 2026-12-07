package com.gregtechceu.gtceu.common.machine.multiblock.part;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.storage.BufferMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The GTO edition's dual hatch and buffer sizes: dual hatches from LV with tier squared slots and tier tanks of
 * 4 B doubled per tier, and buffer tanks that grow like a fluid hatch's.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class DualHatchSizeTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "DualHatchSize")
    public static void lowTierDualHatchSizeTest(GameTestHelper helper) {
        BlockPos lvPos = new BlockPos(1, 1, 1);
        BlockPos evPos = new BlockPos(3, 1, 1);
        helper.setBlock(lvPos, GTMachines.DUAL_IMPORT_HATCH[GTValues.LV].getBlock());
        helper.setBlock(evPos, GTMachines.DUAL_EXPORT_HATCH[GTValues.EV].getBlock());
        var lv = (DualHatchPartMachine) TestUtils.getBlockEntity(helper, lvPos);
        var ev = (DualHatchPartMachine) TestUtils.getBlockEntity(helper, evPos);

        helper.assertValueEqual(lv.getInventory().storage.getSlots(), 1, "LV dual hatch slots");
        helper.assertValueEqual(lv.tank.getTanks(), 1, "LV dual hatch tanks");
        helper.assertValueEqual(lv.tank.getTankCapacity(0), 8_000, "LV dual hatch tank capacity");
        helper.assertValueEqual(ev.getInventory().storage.getSlots(), 16, "EV dual hatch slots");
        helper.assertValueEqual(ev.tank.getTanks(), 4, "EV dual hatch tanks");
        helper.assertValueEqual(ev.tank.getTankCapacity(0), 64_000, "EV dual hatch tank capacity");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "DualHatchSize")
    public static void highTierBufferSizeTest(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, GTMachines.BUFFER[GTValues.IV].getBlock());
        var buffer = (BufferMachine) TestUtils.getBlockEntity(helper, pos);

        helper.assertValueEqual(buffer.getInventory().storage.getSlots(), 49, "IV buffer slots");
        helper.assertValueEqual(buffer.getTank().getTanks(), 7, "IV buffer tanks");
        helper.assertValueEqual(buffer.getTank().getTankCapacity(0), 512_000, "IV buffer tank capacity");
        helper.succeed();
    }
}
