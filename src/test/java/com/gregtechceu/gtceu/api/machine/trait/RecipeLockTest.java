package com.gregtechceu.gtceu.api.machine.trait;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * GTO's recipe lock: a locked machine runs only the recipe it holds.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class RecipeLockTest {

    private static GTRecipeType TYPE;

    @BeforeBatch(batch = "RecipeLock")
    public static void prepare(ServerLevel level) {
        TYPE = TestUtils.createRecipeType("recipe_lock_test", GTRecipeTypes.LARGE_CHEMICAL_RECIPES);
        TYPE.getAdditionHandler().beginStaging();
        TYPE.getAdditionHandler().addStaging(TYPE.recipeBuilder(GTCEu.id("lock_cobblestone"))
                .inputItems(new ItemStack(Blocks.COBBLESTONE))
                .outputItems(new ItemStack(Blocks.STONE))
                .EUt(GTValues.VA[GTValues.HV]).duration(1).build());
        TYPE.getAdditionHandler().addStaging(TYPE.recipeBuilder(GTCEu.id("lock_dirt"))
                .inputItems(new ItemStack(Blocks.DIRT))
                .outputItems(new ItemStack(Blocks.GRAVEL))
                .EUt(GTValues.VA[GTValues.HV]).duration(1).build());
        TYPE.getAdditionHandler().completeStaging();
    }

    private static Identifier id(String name) {
        return GTCEu.id(TYPE.id.getPath() + "/" + name);
    }

    @TestHolder
    @GameTest(template = "lcr_input_separation", batch = "RecipeLock")
    public static void lockHoldsOneRecipeTest(GameTestHelper helper) {
        var controller = (WorkableMultiblockMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        TestUtils.formMultiblock(helper, controller);
        controller.setRecipeType(TYPE);
        var input = ((ItemBusPartMachine) TestUtils.getBlockEntity(helper, new BlockPos(2, 1, 0))).getInventory();
        RecipeLogic logic = controller.getRecipeLogic();
        helper.assertTrue(logic.supportsRecipeLock(), "The large chemical reactor has no recipe lock");

        // Locked with nothing running: it holds the first recipe it finds
        logic.setRecipeLocked(true);
        helper.assertTrue(logic.getLockedRecipe() == null, "A recipe was held before any ran");
        input.setStackInSlot(0, new ItemStack(Blocks.COBBLESTONE, 2));
        logic.findAndHandleRecipe();
        helper.assertTrue(logic.isActive(), "The locked machine found no recipe");
        helper.assertTrue(logic.getLockedRecipe() != null && logic.getLockedRecipe().id.equals(id("lock_cobblestone")),
                "The lock does not hold the cobblestone recipe");

        // With only dirt, the locked machine stops instead of switching recipes
        input.setStackInSlot(0, new ItemStack(Blocks.DIRT, 4));
        logic.markLastRecipeDirty();
        logic.serverTick();
        logic.findAndHandleRecipe();
        helper.assertFalse(logic.isActive(), "The locked machine switched to the dirt recipe");
        helper.assertValueEqual(input.getStackInSlot(0).getCount(), 4, "Dirt used while locked");

        // Unlocked, it runs the dirt recipe; locked while that runs, it holds the dirt recipe
        logic.setRecipeLocked(false);
        helper.assertTrue(logic.getLockedRecipe() == null, "Unlocking kept the recipe");
        logic.findAndHandleRecipe();
        helper.assertTrue(logic.isActive(), "The unlocked machine did not run the dirt recipe");
        logic.setRecipeLocked(true);
        helper.assertTrue(logic.getLockedRecipe() != null && logic.getLockedRecipe().id.equals(id("lock_dirt")),
                "Locking while running did not hold the running recipe");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "RecipeLock")
    public static void noLockWithoutRecipesTest(GameTestHelper helper) {
        MetaMachine machine = TestUtils.setMachine(helper, new BlockPos(2, 1, 2),
                GTMultiMachines.ACTIVE_TRANSFORMER.get());
        var logic = ((IRecipeLogicMachine) machine).getRecipeLogic();
        helper.assertFalse(logic.supportsRecipeLock(), "The active transformer offers a recipe lock");
        logic.setRecipeLocked(true);
        helper.assertFalse(logic.isRecipeLocked(), "The active transformer was locked");
        helper.succeed();
    }
}
