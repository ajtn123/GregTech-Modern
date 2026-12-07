package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.testframework.annotation.TestHolder;

/**
 * The GTO edition's overclock count limit on electric multiblocks.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class OverclockCountLimitTest {

    private static int overclockedDuration(WorkableElectricMultiblockMachine machine, GTRecipe recipe) {
        return OverclockingLogic.NON_PERFECT_OVERCLOCK
                .getModifier(machine, recipe, GTValues.V[GTValues.HV], false)
                .apply(recipe).duration;
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "OverclockCountLimit")
    public static void overclockCountLimitCapsOverclocksTest(GameTestHelper helper) {
        var machine = (WorkableElectricMultiblockMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        GTRecipe recipe = GTRecipeTypes.LARGE_CHEMICAL_RECIPES.recipeBuilder(GTCEu.id("overclock_count_limit_test"))
                .inputItems(new ItemStack(Items.STICK))
                .outputItems(new ItemStack(Blocks.STONE))
                .EUt(GTValues.VA[GTValues.LV]).duration(20)
                .build();

        TestUtils.assertEqual(helper, machine.getOverclockCountLimit(), IOverclockMachine.MAX_OVERCLOCK_COUNT,
                "Default limit");
        TestUtils.assertEqual(helper, overclockedDuration(machine, recipe), 5, "LV to HV overclocks twice");

        machine.setOverclockCountLimit(1);
        TestUtils.assertEqual(helper, overclockedDuration(machine, recipe), 10, "Limited to one overclock");

        machine.setOverclockCountLimit(0);
        TestUtils.assertEqual(helper, overclockedDuration(machine, recipe), 20, "0 disables overclocking");

        machine.setOverclockCountLimit(99);
        TestUtils.assertEqual(helper, machine.getOverclockCountLimit(), IOverclockMachine.MAX_OVERCLOCK_COUNT,
                "The limit is clamped");
        helper.succeed();
    }
}
