package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/**
 * The part positions a formed multiblock shows: casings that accept parts, and the parts placed.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class PartPositionsTest {

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = "PartPositions")
    public static void formedLcrPartPositionsTest(GameTestHelper helper) {
        var controller = (MultiblockControllerMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        TestUtils.formMultiblock(helper, controller);
        var result = PartPositions.find(controller, controller.getBlockPos());
        helper.assertTrue(result != null, "A formed multiblock has no part positions");

        var parts = new LongOpenHashSet();
        controller.getParts().forEach(p -> parts.add(p.getBlockPos().asLong()));
        helper.assertValueEqual(new LongOpenHashSet(result.filled()), parts, "Placed parts");
        helper.assertTrue(result.open().length > 0, "No casing accepts a part");
        helper.assertFalse(result.isTruncated(), "A small structure was truncated");

        long self = controller.getBlockPos().asLong();
        for (long pos : result.open()) {
            helper.assertTrue(pos != self, "The controller is shown as a part position");
            helper.assertFalse(parts.contains(pos), "A placed part is shown as open");
            var machine = MetaMachine.getMachine(helper.getLevel(), BlockPos.of(pos));
            helper.assertFalse(machine instanceof MultiblockPartMachine, "An open position holds a part");
            helper.assertFalse(helper.getLevel().getBlockState(BlockPos.of(pos)).isAir(), "An open position is air");
        }
        helper.succeed();
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = "PartPositions")
    public static void unformedHasNoPartPositionsTest(GameTestHelper helper) {
        var controller = (MultiblockControllerMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        TestUtils.formMultiblock(helper, controller);
        controller.invalidateStructure(MultiblockControllerMachine.DEFAULT_STRUCTURE);
        helper.assertTrue(PartPositions.find(controller, controller.getBlockPos()) == null,
                "An unformed multiblock has part positions");
        helper.succeed();
    }
}
