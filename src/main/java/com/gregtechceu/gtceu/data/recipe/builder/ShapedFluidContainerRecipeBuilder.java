package com.gregtechceu.gtceu.data.recipe.builder;

import com.gregtechceu.gtceu.api.recipe.ShapedFluidContainerRecipe;

import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class ShapedFluidContainerRecipeBuilder extends ShapedRecipeBuilder {

    public ShapedFluidContainerRecipeBuilder(@Nullable Identifier id) {
        super(id);
    }

    public void save(RecipeOutput consumer) {
        var recipeId = id == null ? defaultId() : id;
        ShapedRecipe recipe = new ShapedFluidContainerRecipe(
                new Recipe.CommonInfo(false),
                new CraftingRecipe.CraftingBookInfo(RecipeBuilder.determineCraftingBookCategory(this.category),
                        Objects.requireNonNullElse(this.group, "")),
                ShapedRecipePattern.of(key, rows),
                ItemStackTemplate.fromNonEmptyStack(this.output));
        consumer.accept(ResourceKey.create(Registries.RECIPE, recipeId.withPrefix("shaped/")), recipe, null);
    }
}
