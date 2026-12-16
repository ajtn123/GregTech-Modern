package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.api.addon.AddonFinder;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.lookup.MapIngredientPool;
import com.gregtechceu.gtceu.api.recipe.lookup.RecipeManagerHandler;
import com.gregtechceu.gtceu.common.data.GTRecipes;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.conditions.ICondition;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = RecipeManager.class, priority = 1500)
public abstract class RecipeManagerLateMixin {

    @Shadow
    private RecipeMap recipes;

    /**
     * Regenerates GT's child recipes, such as the distillery recipes made from distillation tower ones, and fills the
     * GT recipe types' lookups.
     * <p>
     * Both read tag contents. In 26.1 a reload binds the tags it loads only after the recipe manager has applied its
     * recipes, and tags first created by a reload stay unbound until then, so this runs when the server finalizes the
     * recipes, after it has bound the tags, on the first load and on every reload.
     */
    @Inject(method = "finalizeRecipeLoading", at = @At(value = "HEAD"))
    private void gtceu$cloneVanillaRecipes(FeatureFlagSet enabledFlags, CallbackInfo ci) {
        // use a linked hash map to keep the recipes' order
        Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> recipesByName = new LinkedHashMap<>();
        for (RecipeHolder<?> holder : this.recipes.values()) {
            recipesByName.put(holder.id(), holder);
        }
        // regenerate child recipes
        this.recipes.values().forEach(holder -> {
            if (holder.value() instanceof GTRecipe gtRecipe) {
                new GTRecipeBuilder(gtRecipe, gtRecipe.recipeType)
                        .id(holder.id().identifier().withPath(path -> path.substring(path.indexOf('/') + 1)))
                        .onSave(gtRecipe.recipeType.getRecipeBuilder().onSave)
                        .save(new RecipeOutput() {

                            @SuppressWarnings("removal")
                            @Override
                            public Advancement.@NotNull Builder advancement() {
                                return Advancement.Builder.recipeAdvancement()
                                        .parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
                            }

                            @Override
                            public void includeRootAdvancement() {}

                            @Override
                            public void accept(@NotNull ResourceKey<Recipe<?>> id, @NotNull Recipe<?> recipe,
                                               @Nullable AdvancementHolder advancement,
                                               ICondition @NotNull... conditions) {
                                recipesByName.put(id, new RecipeHolder<>(id, recipe));
                            }
                        });
            }
        });
        // Addons may expand item and fluid tags, which are only bound here on a live reload.
        var active = List.copyOf(recipesByName.values());
        AddonFinder.getAddonList().forEach(addon -> addon.addDerivedRecipes(active, holder -> {
            if (!GTRecipes.RECIPE_FILTERS.contains(holder.id().identifier()))
                recipesByName.putIfAbsent(holder.id(), holder);
        }));
        this.recipes = RecipeMap.create(recipesByName.values());

        for (RecipeType<?> recipeType : BuiltInRegistries.RECIPE_TYPE) {
            if (!(recipeType instanceof GTRecipeType gtRecipeType)) {
                continue;
            }
            gtRecipeType.beginStagingRecipes();
            gtRecipeType.getProxyRecipes().forEach((type, list) -> {
                Collection<RecipeHolder<?>> proxied = byType(type);
                if (proxied.isEmpty()) {
                    return;
                }
                RecipeManagerHandler.addProxyRecipesToLookup(proxied, gtRecipeType, type, list);
            });
            Collection<RecipeHolder<?>> recipesByID = byType(gtRecipeType);
            RecipeManagerHandler.addRecipesToLookup(recipesByID, gtRecipeType);
            gtRecipeType.getAdditionHandler().completeStaging();
        }
        MapIngredientPool.clear();
    }

    @Unique
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private Collection<RecipeHolder<?>> byType(RecipeType<?> type) {
        return (Collection<RecipeHolder<?>>) (Collection) this.recipes.byType((RecipeType) type);
    }
}
