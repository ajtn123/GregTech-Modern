// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.gametest.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class TestRecipeRegistrationTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "TestRecipeRegistration")
    public static void testRecipesReady(GameTestHelper helper) {
        for (var entry : TestRecipeType.values()) {
            var type = entry.get();
            helper.assertTrue(BuiltInRegistries.RECIPE_SERIALIZER.getValue(type.id) == type.getSerializer(),
                    "Missing test serializer for " + type.id);
            helper.assertTrue(GTRegistries.RECIPE_CATEGORIES.getValue(type.id) == type.getCategory() &&
                    type.getCategory().getRecipeType() == type, "Wrong test category for " + type.id);
        }
        var type = TestRecipeType.RANGED_FLUID_INGREDIENT_CENTRIFUGE_TESTS.get();
        var centrifuge = GTRecipeTypes.CENTRIFUGE_RECIPES;
        helper.assertValueEqual(type.getMaxInputs(FluidRecipeCapability.CAP),
                centrifuge.getMaxInputs(FluidRecipeCapability.CAP), "Fluid input limit");
        helper.assertValueEqual(type.getMaxOutputs(FluidRecipeCapability.CAP),
                centrifuge.getMaxOutputs(FluidRecipeCapability.CAP), "Fluid output limit");
        helper.succeed();
    }
}
