package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.cover.IMachineShutdownListener;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;

/**
 * The GTO edition's Advanced Machine Controller restarts a multiblock after it suspends itself.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class AdvancedMachineControllerCoverTest {

    private static final BlockPos CONTROLLER = new BlockPos(1, 2, 0);

    private static WorkableMultiblockMachine controller(GameTestHelper helper) {
        var controller = (WorkableMultiblockMachine) TestUtils.getBlockEntity(helper, CONTROLLER);
        TestUtils.formMultiblock(helper, controller);
        return controller;
    }

    private static AdvancedMachineControllerCover cover(GameTestHelper helper, WorkableMultiblockMachine controller) {
        return (AdvancedMachineControllerCover) TestUtils.placeCover(helper, controller,
                GTItems.COVER_ADVANCED_MACHINE_CONTROLLER.asStack(), Direction.UP);
    }

    /** Suspends the machine the way a power failure does. */
    private static void shutDown(WorkableMultiblockMachine controller) {
        controller.setWorkingEnabled(false);
        IMachineShutdownListener.notify(controller);
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "AdvancedMachineController")
    public static void restartsAfterDelayTest(GameTestHelper helper) {
        var controller = controller(helper);
        var cover = cover(helper, controller);
        cover.setRestartDelay(1);
        shutDown(controller);
        helper.assertTrue(cover.isRestartPending(), "No restart scheduled after the shutdown");

        helper.runAfterDelay(10, () -> helper.assertFalse(controller.isWorkingEnabled(),
                "Restarted before the delay passed"));
        helper.runAfterDelay(25, () -> {
            helper.assertTrue(controller.isWorkingEnabled(), "Not restarted after the delay");
            helper.assertFalse(cover.isRestartPending(), "Restart still pending");
            helper.succeed();
        });
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "AdvancedMachineController")
    public static void noRestartWhenDisabledTest(GameTestHelper helper) {
        var controller = controller(helper);
        var cover = cover(helper, controller);
        cover.setAutoRestart(false);
        shutDown(controller);
        helper.assertFalse(cover.isRestartPending(), "Restart scheduled while auto restart is off");
        helper.runAfterDelay(5, () -> {
            helper.assertFalse(controller.isWorkingEnabled(), "Restarted while auto restart is off");
            helper.succeed();
        });
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "AdvancedMachineController")
    public static void noRestartWhileRedstoneForbidsTest(GameTestHelper helper) {
        var controller = controller(helper);
        var cover = cover(helper, controller);
        // Inverted with no signal: the redstone condition forbids running
        cover.setInverted(true);
        helper.assertFalse(controller.isWorkingEnabled(), "The redstone condition did not pause the machine");
        IMachineShutdownListener.notify(controller);
        helper.runAfterDelay(5, () -> {
            helper.assertFalse(controller.isWorkingEnabled(), "Restarted against the redstone signal");
            helper.assertFalse(cover.isRestartPending(), "Restart still pending");
            helper.succeed();
        });
    }
}
