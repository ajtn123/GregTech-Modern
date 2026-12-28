package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;

import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/** Generated stills have one fluid outlet and the same solid recovery rate as the parent tower. */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class DistilleryRecipeTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5")
    public static void chanceSurvivesFractionation(GameTestHelper helper) {
        check(helper, "steam_cracked_ethane", "ethylene", 4);
        check(helper, "lightly_steam_cracked_naphtha", "ethylene", 9);
        check(helper, "severely_steam_cracked_naphtha", "ethylene", 3);
        check(helper, "steam_cracked_ethylene", "methane", 1);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, String fraction, String product, int denominator) {
        var tower = recipe(helper, "distillation_tower/distill_" + fraction);
        var still = recipe(helper, "distillery/distill_" + fraction + "_to_" + product);
        var original = tower.getOutputContents(ItemRecipeCapability.CAP).getFirst();
        var generated = still.getOutputContents(ItemRecipeCapability.CAP).getFirst();
        helper.assertTrue(original.chance() * denominator == original.maxChance(), "Tower yield " + fraction);
        helper.assertTrue(generated.chance() == original.chance() && generated.maxChance() == original.maxChance(),
                "Distillery changed the carbon yield for " + fraction);
    }

    private static GTRecipe recipe(GameTestHelper helper, String path) {
        var key = ResourceKey.create(Registries.RECIPE, GTCEu.id(path));
        var entry = helper.getLevel().recipeAccess().recipeMap().byKey(key);
        helper.assertTrue(entry != null && entry.value() instanceof GTRecipe, "Missing " + path);
        return (GTRecipe) entry.value();
    }
}
