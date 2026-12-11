package com.gregtechceu.gtceu.api.machine.diagnosis;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.List;

/**
 * Run diagnostics name the reasons a machine is not running.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class MachineDiagnosisTest {

    private static boolean has(List<MachineDiagnosis.Issue> issues, String key) {
        return issues.stream().anyMatch(i -> i.text().getContents() instanceof TranslatableContents t &&
                t.getKey().equals(key));
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "MachineDiagnosis")
    public static void pausedAndUnformedTest(GameTestHelper helper) {
        var machine = TestUtils.setMachine(helper, new BlockPos(1, 1, 1), GTMachines.ELECTRIC_FURNACE[GTValues.LV]);
        helper.assertTrue(has(MachineDiagnosis.diagnose(machine), "gtceu.diagnosis.ok"), "An idle furnace has issues");
        ((IRecipeLogicMachine) machine).getRecipeLogic().setWorkingEnabled(false);
        var issues = MachineDiagnosis.diagnose(machine);
        helper.assertTrue(has(issues, "gtceu.diagnosis.paused"), "A paused furnace is not reported as paused");
        helper.assertFalse(has(issues, "gtceu.diagnosis.ok"), "A paused furnace has no problems");

        var controller = (MultiblockControllerMachine) TestUtils.setMachine(helper, new BlockPos(3, 1, 3),
                GTMultiMachines.ELECTRIC_BLAST_FURNACE.get());
        helper.assertTrue(has(MachineDiagnosis.diagnose(controller), "gtceu.diagnosis.unformed"),
                "A lone controller is not reported as unformed");
        helper.succeed();
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = "MachineDiagnosis")
    public static void formedLcrMaintenanceTest(GameTestHelper helper) {
        var controller = (MultiblockControllerMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        TestUtils.formMultiblock(helper, controller);
        var issues = MachineDiagnosis.diagnose(controller);
        helper.assertFalse(has(issues, "gtceu.diagnosis.unformed"), "A formed multiblock is reported unformed");
        helper.succeed();
    }
}
