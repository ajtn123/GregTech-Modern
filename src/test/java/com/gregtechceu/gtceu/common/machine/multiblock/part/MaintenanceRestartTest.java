package com.gregtechceu.gtceu.common.machine.multiblock.part;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.testframework.annotation.TestHolder;

import java.util.ArrayList;

/**
 * A multiblock whose maintenance hatch has been repaired starts its recipe again within one idle poll. GTO needed
 * a fix for this (#33); GregTech Modern 8 already does it, and this test keeps it that way.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class MaintenanceRestartTest {

    private static GTRecipeType TYPE;

    @BeforeBatch(batch = "MaintenanceRestart")
    public static void prepare(ServerLevel level) {
        TYPE = TestUtils.createRecipeType("maintenance_restart_test", GTRecipeTypes.LARGE_CHEMICAL_RECIPES);
        TYPE.getAdditionHandler().beginStaging();
        TYPE.getAdditionHandler().addStaging(TYPE.recipeBuilder(GTCEu.id("restart_cobblestone"))
                .inputItems(new ItemStack(Blocks.COBBLESTONE))
                .outputItems(new ItemStack(Blocks.STONE))
                .EUt(GTValues.VA[GTValues.LV]).duration(20).build());
        TYPE.getAdditionHandler().completeStaging();
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "MaintenanceRestart", timeoutTicks = 40)
    public static void restartsAfterRepairTest(GameTestHelper helper) {
        var controller = (WorkableMultiblockMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        // the template has an auto-maintenance hatch, which never breaks: put a normal one in its place
        var found = new ArrayList<MaintenanceHatchPartMachine>();
        helper.forEveryBlockInStructure(pos -> {
            if (MetaMachine.getMachine(helper.getLevel(), helper.absolutePos(pos)) instanceof MaintenanceHatchPartMachine m)
                found.add(m);
        });
        helper.assertValueEqual(found.size(), 1, "Maintenance hatches in the template");
        var auto = found.getFirst();
        var facing = auto.getFrontFacing();
        var hatchPos = auto.getBlockPos().immutable();
        helper.getLevel().setBlockAndUpdate(hatchPos, GTMachines.MAINTENANCE_HATCH.getBlock().defaultBlockState());
        var swapped = (MaintenanceHatchPartMachine) MetaMachine.getMachine(helper.getLevel(), hatchPos);
        swapped.setFrontFacing(facing);
        controller.invalidateStructure();
        TestUtils.formMultiblock(helper, controller);
        var hatch = controller.getParts().stream().filter(MaintenanceHatchPartMachine.class::isInstance)
                .map(MaintenanceHatchPartMachine.class::cast).findFirst().orElse(null);
        helper.assertTrue(hatch != null && !hatch.isFullAuto(),
                "The multiblock did not form with a normal maintenance hatch: " + hatch + " at " + hatch.getBlockPos() + " placed " +
                        swapped + " at " + swapped.getBlockPos() + " now " +
                        MetaMachine.getMachine(helper.getLevel(), swapped.getBlockPos()));
        controller.setRecipeType(TYPE);
        hatch.setMaintenanceProblems((byte) 0);
        var input = ((ItemBusPartMachine) TestUtils.getBlockEntity(helper, new BlockPos(2, 1, 0))).getInventory();
        input.setStackInSlot(0, new ItemStack(Blocks.COBBLESTONE, 4));
        var logic = controller.getRecipeLogic();

        helper.runAfterDelay(10, () -> {
            helper.assertValueEqual(input.getStackInSlot(0).getCount(), 4, "Cobblestone left while broken");
            hatch.fixAllMaintenanceProblems();
            // idle machines retry every 5 ticks
            helper.runAfterDelay(6, () -> {
                helper.assertTrue(input.getStackInSlot(0).getCount() < 4,
                        "The repaired machine did not start within one poll: " + TestUtils.getFailures(logic));
                helper.succeed();
            });
        });
    }
}
