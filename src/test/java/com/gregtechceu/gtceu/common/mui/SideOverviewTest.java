package com.gregtechceu.gtceu.common.mui;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The side overview steps a side's item and fluid output through none, output and auto-output.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class SideOverviewTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "SideOverview")
    public static void sideOutputCyclesTest(GameTestHelper helper) {
        var machine = TestUtils.setMachine(helper, new BlockPos(2, 1, 2), GTMachines.CHEMICAL_REACTOR[GTValues.LV]);
        var trait = machine.getTrait(AutoOutputTrait.class);
        helper.assertTrue(trait != null && trait.supportsAutoOutputItems() && trait.supportsAutoOutputFluids(),
                "The chemical reactor does not output items and fluids");
        var back = SideOverview.absolute(machine, RelativeDirection.BACK);
        var top = SideOverview.absolute(machine, RelativeDirection.UP);
        helper.assertValueEqual(back, machine.getFrontFacing().getOpposite(), "Back side");

        // A side that is not the output side becomes it, then auto-outputs, then stops being it
        SideOverview.cycleItems(trait, back);
        helper.assertValueEqual(SideOverview.itemMode(trait, back), SideOverview.Mode.OUTPUT, "Item mode");
        SideOverview.cycleItems(trait, back);
        helper.assertValueEqual(SideOverview.itemMode(trait, back), SideOverview.Mode.AUTO, "Item mode");
        SideOverview.cycleItems(trait, back);
        helper.assertValueEqual(SideOverview.itemMode(trait, back), SideOverview.Mode.NONE, "Item mode");
        helper.assertTrue(trait.getItemOutputDirection() == null, "The item output side was not cleared");

        // Fluids are separate from items
        SideOverview.cycleItems(trait, back);
        SideOverview.cycleFluids(trait, top);
        helper.assertValueEqual(SideOverview.fluidMode(trait, top), SideOverview.Mode.OUTPUT, "Fluid mode");
        helper.assertValueEqual(SideOverview.itemMode(trait, back), SideOverview.Mode.OUTPUT, "Item mode");
        // Choosing another side moves the output there
        SideOverview.cycleFluids(trait, back);
        helper.assertValueEqual(SideOverview.fluidMode(trait, back), SideOverview.Mode.OUTPUT, "Fluid mode");
        helper.assertValueEqual(SideOverview.fluidMode(trait, top), SideOverview.Mode.NONE, "Old fluid side");

        // The front cannot be an output side
        var front = machine.getFrontFacing();
        SideOverview.cycleItems(trait, front);
        helper.assertValueEqual(SideOverview.itemMode(trait, front), SideOverview.Mode.NONE, "Front item mode");
        helper.assertValueEqual(trait.getItemOutputDirection(), back, "The front took the item output");
        helper.succeed();
    }
}
