package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.common.data.GTRecipes;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.HashSet;
import java.util.Set;

@Mixin(value = RecipeManager.class, priority = 500)
public abstract class RecipeManagerEarlyMixin {

    /**
     * Removes GT's removed recipes. 26.1 parses recipes before {@code apply}, so they are filtered out of the parsed
     * map rather than out of the JSON.
     */
    @ModifyVariable(method = "apply(Lnet/minecraft/world/item/crafting/RecipeMap;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
                    at = @At("HEAD"),
                    argsOnly = true)
    private RecipeMap gtceu$removeRecipes(RecipeMap recipes) {
        Set<Identifier> removed = new HashSet<>();
        GTRecipes.recipeRemoval(removed::add);
        if (removed.isEmpty()) return recipes;
        return RecipeMap.create(recipes.values().stream()
                .filter(holder -> !removed.contains(holder.id().identifier()))
                .toList());
    }
}
