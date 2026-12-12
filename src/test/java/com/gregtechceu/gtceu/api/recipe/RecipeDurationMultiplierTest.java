package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.gametest.framework.AfterBatch;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.V;
import static com.gregtechceu.gtceu.api.GTValues.VA;

/**
 * The {@code recipeDurationMultiplier} and {@code generatorDurationMultiplier} configs scale a recipe's duration
 * when a machine starts it, before overclocking, and leave the recipe manager's copy alone.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class RecipeDurationMultiplierTest {

    @BeforeBatch(batch = "RecipeDurationMultiplier")
    public static void setMultipliers(ServerLevel level) {
        ConfigHolder.INSTANCE.machines.recipeDurationMultiplier = 2.0;
        ConfigHolder.INSTANCE.machines.generatorDurationMultiplier = 3.0;
    }

    @AfterBatch(batch = "RecipeDurationMultiplier")
    public static void restoreMultipliers(ServerLevel level) {
        ConfigHolder.INSTANCE.machines.recipeDurationMultiplier = 1.0;
        ConfigHolder.INSTANCE.machines.generatorDurationMultiplier = 1.0;
    }

    private static GTRecipe processingRecipe() {
        return GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder("duration_multiplier_test_processing")
                .inputItems(new ItemStack(Items.COBBLESTONE))
                .outputItems(new ItemStack(Items.STONE))
                .EUt(VA[LV]).duration(100)
                .build();
    }

    private static GTRecipe fuelRecipe() {
        return GTRecipeTypes.COMBUSTION_GENERATOR_FUELS.recipeBuilder("duration_multiplier_test_fuel")
                .inputFluids(new FluidStack(Fluids.LAVA, 1))
                .EUt(-V[LV]).duration(10)
                .build();
    }

    private static GTRecipe boilerRecipe() {
        return GTRecipeTypes.STEAM_BOILER_RECIPES.recipeBuilder("duration_multiplier_test_boiler")
                .inputFluids(new FluidStack(Fluids.LAVA, 100))
                .duration(900)
                .build();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "RecipeDurationMultiplier")
    public static void recipeDurationMultipliersTest(GameTestHelper helper) {
        var reactor = (IRecipeLogicMachine) TestUtils.setMachine(helper, new BlockPos(0, 1, 0),
                GTMachines.CHEMICAL_REACTOR[LV]);
        var processing = processingRecipe();
        var modified = reactor.fullModifyRecipe(processing);
        helper.assertTrue(modified != null, "The chemical reactor rejected the recipe");
        helper.assertValueEqual(modified.duration, 200, "processing recipe duration");
        helper.assertValueEqual(processing.duration, 100, "original processing recipe duration");

        // an MV reactor overclocks the doubled duration once
        var mvReactor = (IRecipeLogicMachine) TestUtils.setMachine(helper, new BlockPos(2, 1, 0),
                GTMachines.CHEMICAL_REACTOR[GTValues.MV]);
        var overclocked = mvReactor.fullModifyRecipe(processingRecipe());
        helper.assertTrue(overclocked != null, "The MV chemical reactor rejected the recipe");
        helper.assertValueEqual(overclocked.duration, 100, "overclocked processing recipe duration");

        var generator = (IRecipeLogicMachine) TestUtils.setMachine(helper, new BlockPos(0, 1, 2),
                GTMachines.COMBUSTION[LV]);
        var fuel = fuelRecipe();
        var burning = generator.fullModifyRecipe(fuel);
        helper.assertTrue(burning != null, "The combustion generator rejected the fuel");
        helper.assertValueEqual(burning.duration, 30, "generator fuel duration");
        helper.assertValueEqual(fuel.duration, 10, "original generator fuel duration");

        helper.assertValueEqual(RecipeHelper.applyDurationMultiplier(boilerRecipe()).duration, 2700,
                "boiler fuel duration");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "RecipeDurationMultiplierDefault")
    public static void recipeDurationMultiplierDefaultTest(GameTestHelper helper) {
        var processing = processingRecipe();
        helper.assertTrue(RecipeHelper.applyDurationMultiplier(processing) == processing,
                "A multiplier of 1 copied the recipe");
        var fuel = fuelRecipe();
        helper.assertTrue(RecipeHelper.applyDurationMultiplier(fuel) == fuel,
                "A multiplier of 1 copied the fuel recipe");
        helper.succeed();
    }
}
