package com.gregtechceu.gtceu.api.recipe.lookup;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.category.GTRecipeCategory;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.fluid.FluidStackMapIngredient;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.item.ItemDataComponentMapIngredient;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.item.ItemStackMapIngredient;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.MappedRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class GTRecipeLookupTest {

    private static RecipeDB DB;
    private static final Predicate<GTRecipe> ALWAYS_TRUE = gtRecipe -> true;
    private static final Predicate<GTRecipe> ALWAYS_FALSE = gtRecipe -> false;
    private static GTRecipe SMELT_STONE, SMELT_ACACIA_WOOD, SMELT_BIRCH_WOOD, SMELT_CHERRY_WOOD;
    private static GTRecipe RANGED_INPUT_ITEM, RANGED_INPUT_FLUID, RANGED_INPUT_BOTH;

    @BeforeBatch(batch = "GTRecipeLookup")
    public static void prepare(ServerLevel level) {
        ((MappedRegistry<GTRecipeCategory>) GTRegistries.RECIPE_CATEGORIES).unfreeze(false);
        ((MappedRegistry<RecipeType<?>>) BuiltInRegistries.RECIPE_TYPE).unfreeze(false);
        RecipeType<?> proxyRecipes = RecipeType.SMELTING;

        GTRecipeType recipeType = TestUtils.createRecipeType("recipe_lookup");
        RecipeAdditionHandler handler = recipeType.getAdditionHandler();
        DB = recipeType.db();

        SMELT_STONE = recipeType.recipeBuilder("smelt_stone")
                .inputItems(Items.COBBLESTONE, 1)
                .outputItems(Items.STONE, 1)
                .build();
        SMELT_ACACIA_WOOD = recipeType.recipeBuilder("smelt_acacia_wood")
                .inputItems(Items.ACACIA_WOOD, 1)
                .outputItems(Items.CHARCOAL, 1)
                .build();
        SMELT_BIRCH_WOOD = recipeType.recipeBuilder("smelt_birch_wood")
                .inputItems(Items.BIRCH_WOOD, 1)
                .outputItems(Items.CHARCOAL, 1)
                .build();
        SMELT_CHERRY_WOOD = recipeType.recipeBuilder("smelt_cherry_wood")
                .inputItems(Items.CHERRY_WOOD, 16)
                .outputItems(Items.CHARCOAL, 1)
                .build();
        RANGED_INPUT_ITEM = recipeType.recipeBuilder("ranged_input_item")
                .inputItemsRanged(Items.RED_WOOL, UniformInt.of(0, 4))
                .outputItems(Items.CHARCOAL, 1)
                .build();
        RANGED_INPUT_FLUID = recipeType.recipeBuilder("ranged_input_fluid")
                .inputFluidsRanged(GTMaterials.Helium.getFluid(1), UniformInt.of(0, 4))
                .outputItems(Items.CHARCOAL, 1)
                .build();
        RANGED_INPUT_BOTH = recipeType.recipeBuilder("ranged_input_both")
                .inputItemsRanged(Items.BLUE_WOOL, UniformInt.of(0, 4))
                .inputFluidsRanged(GTMaterials.Iron.getFluid(1), UniformInt.of(0, 4))
                .outputItems(Items.CHARCOAL, 1)
                .build();

        handler.beginStaging();
        for (GTRecipe recipe : List.of(SMELT_STONE,
                SMELT_ACACIA_WOOD,
                SMELT_BIRCH_WOOD,
                SMELT_CHERRY_WOOD,
                RANGED_INPUT_ITEM,
                RANGED_INPUT_FLUID,
                RANGED_INPUT_BOTH)) {
            handler.addStaging(recipe);
        }
        handler.completeStaging();

        GTRegistries.RECIPE_CATEGORIES.freeze();
        BuiltInRegistries.RECIPE_TYPE.freeze();
    }

    private static List<List<AbstractMapIngredient>> createIngredients(ItemStack... stacks) {
        return List.of(
                Arrays.stream(stacks)
                        .map(stack -> (AbstractMapIngredient) new ItemStackMapIngredient(stack))
                        .toList());
    }

    private static List<List<AbstractMapIngredient>> createIngredients(FluidStack... stacks) {
        return List.of(
                Arrays.stream(stacks)
                        .map(stack -> (AbstractMapIngredient) new FluidStackMapIngredient(stack))
                        .toList());
    }

    private static List<List<AbstractMapIngredient>> createIngredients(List<List<AbstractMapIngredient>>... stacks) {
        return Arrays.stream(stacks).flatMap(Collection::stream).toList();
    }

    @TestHolder()
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupItemComponents(GameTestHelper helper) {
        var index = new RecipeDB();
        var input = new ItemStack(Items.IRON_PICKAXE);
        for (int damage : List.of(1, 2)) {
            var ingredient = DataComponentIngredient.of(DataComponents.DAMAGE, damage, Items.IRON_PICKAXE);
            var key = ItemDataComponentMapIngredient.from((DataComponentIngredient) ingredient.getCustomIngredient());
            helper.assertTrue(index.add(damage == 1 ? SMELT_STONE : SMELT_BIRCH_WOOD, List.of(key)),
                    "Different component values must remain distinct");
        }
        var exact = DataComponentIngredient.of(true, input);
        var strict = ItemDataComponentMapIngredient.from((DataComponentIngredient) exact.getCustomIngredient());
        helper.assertTrue(index.add(SMELT_ACACIA_WOOD, List.of(strict)), "Expected a strict path");
        helper.assertTrue(index.find(List.of(ItemDataComponentMapIngredient.from(input)), ALWAYS_TRUE) == SMELT_ACACIA_WOOD,
                "The pristine tool must match the strict path");
        input.set(DataComponents.CUSTOM_NAME, Component.literal("Workshop"));
        helper.assertTrue(index.find(List.of(ItemDataComponentMapIngredient.from(input)), ALWAYS_TRUE) == null,
                "Extra components must prevent a strict match");
        for (int damage : List.of(1, 2, 3)) {
            input.setDamageValue(damage);
            var expected = damage == 1 ? SMELT_STONE : damage == 2 ? SMELT_BIRCH_WOOD : null;
            helper.assertTrue(index.find(List.of(ItemDataComponentMapIngredient.from(input)), ALWAYS_TRUE) == expected,
                    "Only the requested component should select the partial path");
        }
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupInputAlternatives(GameTestHelper helper) {
        // Use the fixture recipes as distinct IDs and supply the exact lookup paths here.
        var index = new RecipeDB();
        index.enableInputAlternatives();
        // Registration stores declared ingredients. Inventory searches supply stacks to test against them.
        var registeredShort = List.of(ItemStackMapIngredient.from(Ingredient.of(Items.COBBLESTONE)));
        var registeredLong = List.of(registeredShort.getFirst(), ItemStackMapIngredient.from(Ingredient.of(Items.BIRCH_WOOD)));
        var shortPath = createIngredients(new ItemStack(Items.COBBLESTONE));
        var longPath = List.of(shortPath.getFirst(), createIngredients(new ItemStack(Items.BIRCH_WOOD)).getFirst());
        for (boolean longerFirst : List.of(false, true)) {
            index.clear();
            helper.assertTrue(index.find(longPath, ALWAYS_TRUE) == null, "A reload must remove old matches");
            if (longerFirst) helper.assertTrue(index.add(SMELT_BIRCH_WOOD, registeredLong), "Expected a longer path");
            helper.assertTrue(index.add(SMELT_STONE, registeredShort), "Expected a short path");
            helper.assertTrue(index.add(SMELT_ACACIA_WOOD, registeredShort), "Expected a second short path");
            if (!longerFirst) helper.assertTrue(index.add(SMELT_BIRCH_WOOD, registeredLong), "Expected a longer path");
            helper.assertTrue(index.find(shortPath, r -> r == SMELT_ACACIA_WOOD) == SMELT_ACACIA_WOOD,
                    "A rejected first match must leave the second available");
            helper.assertTrue(index.find(shortPath, r -> r == SMELT_BIRCH_WOOD) == null,
                    "A longer path cannot run without its extra ingredient");
            var matches = new RecipeDB.RecipeIterator(index, longPath, ALWAYS_TRUE);
            helper.assertTrue(matches.next() == SMELT_STONE && matches.hasNext(), "Expected both short paths");
            matches.reset();
            var found = new ArrayList<GTRecipe>();
            matches.forEachRemaining(found::add);
            helper.assertTrue(found.equals(List.of(SMELT_STONE, SMELT_ACACIA_WOOD, SMELT_BIRCH_WOOD)),
                    "Expected both alternatives and the longer path after reset");
        }
        helper.succeed();
    }

    // Simple recipe test whose lookup should succeed
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupSimpleSuccessTest(GameTestHelper helper) {
        var ingredients = createIngredients(new ItemStack(Items.COBBLESTONE, 1));
        GTRecipe resultRecipe = DB.find(ingredients, ALWAYS_TRUE);
        helper.assertTrue(SMELT_STONE.equals(resultRecipe),
                "GT Recipe should be smelt_stone, instead was " + resultRecipe);
        helper.succeed();
    }

    // Simple recipe test whose lookup should fail because we pass an ingredient
    // that does not match any of the recipes.
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupSimpleFailureTest(GameTestHelper helper) {
        var ingredients = createIngredients(new ItemStack(Items.REDSTONE_TORCH, 1));
        GTRecipe resultRecipe = DB.find(ingredients, ALWAYS_TRUE);
        helper.assertTrue(resultRecipe == null, "GT Recipe should be empty (null), instead was " + resultRecipe);
        helper.succeed();
    }

    // Recipe test whose lookup should fail because the predicate for canHandle
    // always evaluates to false.
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupFalsePredicateFailureTest(GameTestHelper helper) {
        var ingredients = createIngredients(new ItemStack(Items.COBBLESTONE, 1));
        GTRecipe resultRecipe = DB.find(ingredients, ALWAYS_FALSE);
        helper.assertTrue(resultRecipe == null, "GT Recipe should be empty (null), instead was " + resultRecipe);
        helper.succeed();
    }

    // Recipe test whose lookup should succeed even when passed ingredients that don't have a recipe
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupMultipleIngredientsSuccessTest(GameTestHelper helper) {
        var ingredients = createIngredients(new ItemStack(Items.COBBLESTONE, 1),
                new ItemStack(Items.REDSTONE_TORCH, 1));
        GTRecipe resultRecipe = DB.find(ingredients, ALWAYS_TRUE);
        helper.assertTrue(SMELT_STONE.equals(resultRecipe),
                "GT Recipe should be smelt_stone, instead was " + resultRecipe);
        helper.succeed();
    }

    // Recipe test whose lookup should succeed because even though the amount in the recipe is not enough,
    // ingredients don't count items
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupIngredientCountSucceedTest(GameTestHelper helper) {
        // NOTE: RecipeLookup only checks item type, not item count, so this will still work
        var notEnoughIngredients = createIngredients(new ItemStack(Items.CHERRY_WOOD, 8));
        GTRecipe resultRecipe = DB.find(notEnoughIngredients, ALWAYS_TRUE);
        helper.assertTrue(SMELT_CHERRY_WOOD.equals(resultRecipe),
                "GT Recipe should be smelt_cherry_wood, instead was " + resultRecipe);

        var enoughIngredients = createIngredients(new ItemStack(Items.CHERRY_WOOD, 16));
        resultRecipe = DB.find(enoughIngredients, ALWAYS_TRUE);
        helper.assertTrue(SMELT_CHERRY_WOOD.equals(resultRecipe),
                "GT Recipe should be smelt_cherry_wood, instead was " + resultRecipe);
        helper.succeed();
    }

    // Recipe test with a recipe-based canHandle check
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupCustomCountCanHandleTest(GameTestHelper helper) {
        var ingredients = createIngredients(new ItemStack(Items.CHERRY_WOOD, 16));
        // Do a recipe check with a condition that requires at least 4 ingredients in the inputs
        // The recipe has 8, so this should succeed
        GTRecipe resultRecipe = DB.find(ingredients,
                recipe -> recipe.inputs
                        .getOrDefault(ItemRecipeCapability.CAP, List.of())
                        .stream()
                        .allMatch(content -> ((SizedIngredient) content.content()).count() > 4));
        helper.assertTrue(SMELT_CHERRY_WOOD.equals(resultRecipe),
                "GT Recipe should be smelt_cherry_wood, instead was " + resultRecipe);

        // Do a recipe check with a condition that requires at least 32 ingredients in the inputs
        // The recipe has 8, so this should fail
        resultRecipe = DB.find(ingredients, recipe -> recipe.inputs
                .getOrDefault(ItemRecipeCapability.CAP, List.of())
                .stream()
                .allMatch(content -> ((SizedIngredient) content.content()).count() > 32));
        helper.assertTrue(resultRecipe == null, "GT Recipe should be empty (null), instead was " + resultRecipe);

        helper.succeed();
    }

    // Simple recipe test with ranged item input, whose lookup should succeed
    // Repeats 100 times to make sure there's no random roll interference
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupSimpleRangedItemSuccessTest(GameTestHelper helper) {
        var ingredients = createIngredients(new ItemStack(Items.RED_WOOL, 4));
        for (int i = 0; i < 100; i++) {
            GTRecipe resultRecipe = DB.find(ingredients, ALWAYS_TRUE);
            helper.assertTrue(RANGED_INPUT_ITEM.equals(resultRecipe),
                    "GT Recipe should be ranged_input_item, instead was " + resultRecipe + ". Failed on check " + i);
        }
        helper.succeed();
    }

    // Simple recipe test with ranged fluid input, whose lookup should succeed
    // Repeats 100 times to make sure there's no random roll interference
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupSimpleRangedFluidSuccessTest(GameTestHelper helper) {
        var ingredients = createIngredients(GTMaterials.Helium.getFluid(4));
        for (int i = 0; i < 100; i++) {
            GTRecipe resultRecipe = DB.find(ingredients, ALWAYS_TRUE);
            helper.assertTrue(RANGED_INPUT_FLUID.equals(resultRecipe),
                    "GT Recipe should be ranged_input_fluid, instead was " + resultRecipe + ". Failed on check " + i);
        }
        helper.succeed();
    }

    // Simple recipe test with ranged item and fluid inputs, whose lookup should succeed
    // Repeats 100 times to make sure there's no random roll interference
    @TestHolder()
    // TODO this should use JUnit
    @EmptyTemplate
    @GameTest(template = "empty", batch = "GTRecipeLookup")
    public static void recipeLookupSimpleRangedItemFluidSuccessTest(GameTestHelper helper) {
        var ingredients = createIngredients(
                createIngredients(new ItemStack(Items.BLUE_WOOL, 4)),
                createIngredients(GTMaterials.Iron.getFluid(4)));
        for (int i = 0; i < 100; i++) {
            GTRecipe resultRecipe = DB.find(ingredients, ALWAYS_TRUE);
            helper.assertTrue(RANGED_INPUT_BOTH.equals(resultRecipe),
                    "GT Recipe should be raged_input_both, instead was " + resultRecipe + ". Failed on check " + i);
        }
        helper.succeed();
    }
}
