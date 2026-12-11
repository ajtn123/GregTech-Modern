package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.IMachineShutdownListener;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.testframework.annotation.TestHolder;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The GTO edition's Advanced Machine Controller restarts a multiblock after it suspends itself.
 * <p>
 * The {@code AdvancedMachineController} batch checks the cover's own logic by notifying it directly. The
 * {@code AdvancedMachineControllerPower} batch drains a real energy hatch so that RecipeLogic suspends the machine
 * after its five failed power attempts, which takes about 600 ticks.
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

    /** A stand-in for a power failure: suspends the idle machine and notifies the covers. */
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

    // A real power failure: an energy hatch that runs dry mid-recipe

    private static final BlockPos INPUT_BUS = new BlockPos(2, 1, 0);
    private static final BlockPos OUTPUT_BUS = new BlockPos(0, 1, 0);
    private static final BlockPos ENERGY_HATCH = new BlockPos(1, 3, 0);
    /** Five failed power attempts, 60 ticks apart and growing, plus some slack. */
    private static final int POWER_FAIL_TIMEOUT = 1000;

    private static GTRecipeType RECIPE_TYPE;

    @BeforeBatch(batch = "AdvancedMachineControllerPower")
    public static void prepare(ServerLevel level) {
        RECIPE_TYPE = TestUtils.createRecipeType("advanced_machine_controller_power_test",
                GTRecipeTypes.LARGE_CHEMICAL_RECIPES);
        RECIPE_TYPE.getAdditionHandler().beginStaging();
        RECIPE_TYPE.getAdditionHandler().addStaging(RECIPE_TYPE
                .recipeBuilder(GTCEu.id("test_advanced_machine_controller_power"))
                .inputItems(new ItemStack(Blocks.COBBLESTONE))
                .outputItems(new ItemStack(Blocks.STONE))
                .EUt(GTValues.V[GTValues.EV]).duration(400)
                .build());
        RECIPE_TYPE.getAdditionHandler().completeStaging();
    }

    private record PoweredSetup(WorkableMultiblockMachine controller, RecipeLogic logic,
                                AdvancedMachineControllerCover cover, ItemBusPartMachine outputBus,
                                AtomicBoolean powered) {}

    /**
     * Forms the 4 A EV LCR, adds the cover, keeps the energy hatch full while {@code powered} is set, and starts the
     * test recipe.
     */
    private static PoweredSetup poweredSetup(GameTestHelper helper) {
        var controller = controller(helper);
        controller.setRecipeType(RECIPE_TYPE);
        var cover = cover(helper, controller);
        var hatch = (EnergyHatchPartMachine) TestUtils.getBlockEntity(helper, ENERGY_HATCH);
        var powered = new AtomicBoolean(true);
        helper.onEachTick(() -> {
            if (powered.get()) hatch.energyContainer.setEnergyStored(hatch.energyContainer.getEnergyCapacity());
        });
        var inputBus = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, INPUT_BUS);
        inputBus.getInventory().setStackInSlot(0, new ItemStack(Blocks.COBBLESTONE));
        var outputBus = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, OUTPUT_BUS);
        return new PoweredSetup(controller, controller.getRecipeLogic(), cover, outputBus, powered);
    }

    private static void cutPower(GameTestHelper helper, PoweredSetup setup) {
        setup.powered().set(false);
        var hatch = (EnergyHatchPartMachine) TestUtils.getBlockEntity(helper, ENERGY_HATCH);
        hatch.energyContainer.setEnergyStored(0);
    }

    private static void assertWorking(GameTestHelper helper, PoweredSetup setup, String message) {
        helper.assertTrue(setup.logic().isWorking(), message + "; status " + setup.logic().getStatus());
    }

    @TestHolder
    @GameTest(template = "energy/lcr_4a_ev",
              batch = "AdvancedMachineControllerPower",
              setupTicks = 10L,
              timeoutTicks = POWER_FAIL_TIMEOUT)
    public static void restartsAfterRealPowerFailureTest(GameTestHelper helper) {
        var setup = poweredSetup(helper);
        setup.cover().setRestartDelay(1);
        helper.startSequence()
                .thenWaitUntil(() -> assertWorking(helper, setup, "The recipe did not start"))
                .thenExecute(() -> cutPower(helper, setup))
                .thenWaitUntil(() -> helper.assertTrue(setup.logic().isSuspend(),
                        "The machine did not suspend after losing power"))
                .thenExecute(() -> {
                    helper.assertTrue(setup.cover().isRestartPending(),
                            "No restart scheduled after the power failure");
                    setup.powered().set(true);
                })
                .thenExecuteFor(15, () -> helper.assertTrue(setup.logic().isSuspend(),
                        "Restarted before the delay passed"))
                .thenWaitUntil(() -> assertWorking(helper, setup, "Not restarted after the delay"))
                .thenWaitUntil(() -> helper.assertTrue(
                        TestUtils.isItemStackEqual(setup.outputBus().getInventory().getStackInSlot(0),
                                new ItemStack(Blocks.STONE)),
                        "The resumed recipe did not finish"))
                .thenSucceed();
    }

    @TestHolder
    @GameTest(template = "energy/lcr_4a_ev",
              batch = "AdvancedMachineControllerPower",
              setupTicks = 10L,
              timeoutTicks = POWER_FAIL_TIMEOUT)
    public static void preventPowerFailMeansNoRestartTest(GameTestHelper helper) {
        var setup = poweredSetup(helper);
        setup.cover().preventPowerFail(true);
        helper.startSequence()
                .thenWaitUntil(() -> assertWorking(helper, setup, "The recipe did not start"))
                .thenExecute(() -> cutPower(helper, setup))
                // Longer than the five attempts that would otherwise suspend the machine
                .thenExecuteFor(700, () -> {
                    helper.assertFalse(setup.logic().isSuspend(), "Suspended while preventing power failures");
                    helper.assertFalse(setup.cover().isRestartPending(), "Restart scheduled without a shutdown");
                })
                .thenSucceed();
    }

    @TestHolder
    @GameTest(template = "energy/lcr_4a_ev",
              batch = "AdvancedMachineControllerPower",
              setupTicks = 10L,
              timeoutTicks = 2 * POWER_FAIL_TIMEOUT)
    public static void restartLoopsWhilePowerStaysOutTest(GameTestHelper helper) {
        var setup = poweredSetup(helper);
        setup.cover().setRestartDelay(1);
        helper.startSequence()
                .thenWaitUntil(() -> assertWorking(helper, setup, "The recipe did not start"))
                .thenExecute(() -> cutPower(helper, setup))
                .thenWaitUntil(() -> helper.assertTrue(setup.logic().isSuspend(),
                        "The machine did not suspend after losing power"))
                .thenWaitUntil(() -> helper.assertFalse(setup.logic().isSuspend(), "Not restarted after the delay"))
                .thenWaitUntil(() -> helper.assertTrue(setup.logic().isSuspend(),
                        "The machine did not suspend again without power"))
                .thenExecute(() -> helper.assertTrue(setup.cover().isRestartPending(),
                        "No second restart scheduled"))
                .thenSucceed();
    }
}
