package com.gregtechceu.gtceu.data.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * Generated cooking recipes keep their own kind, time and ID.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class CookingRecipeTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CookingRecipe")
    public static void fasterFurnacesTakeHalfTheTimeTest(GameTestHelper helper) {
        check(helper, "smelting/smelt_raw_tin_ore_to_ingot", SmeltingRecipe.class, 200);
        check(helper, "blasting/smelt_raw_tin_ore_to_ingot", BlastingRecipe.class, 100);
        check(helper, "smelting/dough_to_bread", SmeltingRecipe.class, 200);
        check(helper, "smoking/dough_to_bread", SmokingRecipe.class, 100);
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CookingRecipe")
    public static void demagnetizingKeepsItsIdTest(GameTestHelper helper) {
        check(helper, "smelting/demagnetize_magnetic_iron_ingot", SmeltingRecipe.class, 200);
        check(helper, "smelting/demagnetize_magnetic_iron_rod", SmeltingRecipe.class, 200);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, String id, Class<? extends AbstractCookingRecipe> kind, int time) {
        var recipe = helper.getLevel().getServer().getRecipeManager()
                .byKey(ResourceKey.create(Registries.RECIPE, GTCEu.id(id)));
        helper.assertTrue(recipe.isPresent(), "There is no recipe " + id);
        helper.assertTrue(kind.isInstance(recipe.get().value()), id + " is not a " + kind.getSimpleName());
        helper.assertValueEqual(((AbstractCookingRecipe) recipe.get().value()).cookingTime(), time,
                "Cooking time of " + id);
    }
}
