package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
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

/**
 * The GTO edition's per-hatch recipe handling switch and the Recipe Handler Control cover.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class RecipeHandlerControlCoverTest {

    private static final BlockPos CONTROLLER = new BlockPos(1, 2, 0);
    private static final BlockPos INPUT_BUS = new BlockPos(2, 1, 0);
    private static final BlockPos OUTPUT_BUS = new BlockPos(0, 1, 0);

    private static GTRecipeType RECIPE_TYPE;

    @BeforeBatch(batch = "RecipeHandling")
    public static void prepare(ServerLevel level) {
        RECIPE_TYPE = TestUtils.createRecipeType("recipe_handling_test", GTRecipeTypes.LARGE_CHEMICAL_RECIPES);
        RECIPE_TYPE.getAdditionHandler().beginStaging();
        RECIPE_TYPE.getAdditionHandler().addStaging(RECIPE_TYPE
                .recipeBuilder(GTCEu.id("test_recipe_handling"))
                .inputItems(new ItemStack(Blocks.COBBLESTONE))
                .outputItems(new ItemStack(Blocks.STONE))
                .EUt(GTValues.VA[GTValues.HV]).duration(1)
                .build());
        RECIPE_TYPE.getAdditionHandler().completeStaging();
    }

    private static WorkableMultiblockMachine controller(GameTestHelper helper) {
        var controller = (WorkableMultiblockMachine) TestUtils.getBlockEntity(helper, CONTROLLER);
        TestUtils.formMultiblock(helper, controller);
        controller.setRecipeType(RECIPE_TYPE);
        return controller;
    }

    private static boolean findsRecipe(WorkableMultiblockMachine controller) {
        RecipeLogic logic = controller.getRecipeLogic();
        logic.resetRecipeLogic();
        logic.findAndHandleRecipe();
        return logic.getLastRecipe() != null;
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "RecipeHandling")
    public static void disabledInputBusIsIgnoredTest(GameTestHelper helper) {
        var controller = controller(helper);
        var bus = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, INPUT_BUS);
        bus.getInventory().insertItem(0, new ItemStack(Blocks.COBBLESTONE, 16), false);

        bus.setRecipeHandlingActive(false);
        helper.assertFalse(bus.isRecipeHandlingActive(), "The bus did not switch off");
        helper.assertFalse(findsRecipe(controller), "Found a recipe in a disabled bus");
        TestUtils.assertEqual(helper, bus.getInventory().getStackInSlot(0).getCount(), 16,
                "A disabled bus lost items");

        bus.setRecipeHandlingActive(true);
        helper.assertTrue(findsRecipe(controller), "No recipe after enabling the bus again");
        helper.succeed();
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "RecipeHandling")
    public static void disabledOutputBusTakesNothingTest(GameTestHelper helper) {
        var controller = controller(helper);
        var input = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, INPUT_BUS);
        var output = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, OUTPUT_BUS);
        input.getInventory().insertItem(0, new ItemStack(Blocks.COBBLESTONE, 16), false);

        output.setRecipeHandlingActive(false);
        helper.assertFalse(findsRecipe(controller), "Ran a recipe without anywhere to put its output");
        output.setRecipeHandlingActive(true);
        helper.assertTrue(findsRecipe(controller), "No recipe after enabling the output bus again");
        helper.succeed();
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "RecipeHandling")
    public static void coverFollowsRedstoneTest(GameTestHelper helper) {
        controller(helper);
        var bus = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, INPUT_BUS);
        var cover = (RecipeHandlerControlCover) TestUtils.placeCover(helper, bus,
                GTItems.COVER_RECIPE_HANDLER_CONTROL.asStack(), Direction.NORTH);

        cover.setTargetActive(false);
        helper.assertFalse(bus.isRecipeHandlingActive(), "The cover switch did not reach the bus");
        cover.setTargetActive(true);

        // Needs a signal of 1 to allow; there is none, so redstone cuts recipe handling
        cover.setMinRedstoneStrength(1);
        helper.assertFalse(bus.isRecipeHandlingActive(), "No signal, but recipe handling still on");
        helper.setBlock(INPUT_BUS.relative(Direction.NORTH), Blocks.REDSTONE_BLOCK);
        helper.assertTrue(bus.isRecipeHandlingActive(), "The signal did not restore recipe handling");

        cover.setInverted(true);
        helper.assertFalse(bus.isRecipeHandlingActive(), "Inverted, but the signal allowed recipe handling");
        cover.setMinRedstoneStrength(0);
        helper.assertTrue(bus.isRecipeHandlingActive(), "Ignoring redstone did not restore recipe handling");
        helper.succeed();
    }
}
