package com.gregtechceu.gtceu.common.machine.multiblock.part;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.testframework.annotation.TestHolder;

/**
 * The GTO edition's Machine Control Hatch pauses and resumes its multiblock from a redstone signal at its front.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ControlPartMachineTest {

    private static final BlockPos CONTROLLER = new BlockPos(1, 2, 0);
    // The second input bus of the Large Chemical Reactor structure
    private static final BlockPos HATCH = new BlockPos(2, 2, 0);
    private static final BlockPos FRONT = HATCH.relative(Direction.NORTH);

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "ControlHatch")
    public static void controlHatchFollowsRedstoneTest(GameTestHelper helper) {
        helper.setBlock(HATCH, GTMachines.CONTROL_HATCH.getBlock());
        var hatch = (ControlPartMachine) TestUtils.getBlockEntity(helper, HATCH);
        hatch.setFrontFacing(Direction.NORTH);
        var controller = (WorkableMultiblockMachine) TestUtils.getBlockEntity(helper, CONTROLLER);
        TestUtils.formMultiblock(helper, controller);
        helper.assertTrue(controller.getParts().contains(hatch), "The control hatch is not part of the multiblock");

        hatch.setRedstoneMode(true);
        helper.assertTrue(controller.isWorkingEnabled(), "Paused without a redstone signal");

        helper.setBlock(FRONT, Blocks.REDSTONE_BLOCK);
        helper.assertFalse(controller.isWorkingEnabled(), "Still running with a redstone signal");

        hatch.setInverted(true);
        helper.assertTrue(controller.isWorkingEnabled(), "Inverted, but paused with a redstone signal");

        helper.setBlock(FRONT, Blocks.AIR);
        helper.assertFalse(controller.isWorkingEnabled(), "Inverted, but running without a redstone signal");

        hatch.setRedstoneMode(false);
        helper.assertTrue(controller.isWorkingEnabled(), "Still paused after leaving redstone mode");
        helper.succeed();
    }
}
