package com.gregtechceu.gtceu.integration.kjs.recipe.components;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.resources.ResourceKey;

import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.rhino.type.TypeInfo;

public class RecipeCapabilityComponent implements RecipeComponent<RecipeCapability<?>> {

    // spotless:off
    public static final ResourceKey<RecipeComponentType<?>> TYPE = RecipeComponentType.key(GTCEu.id("recipe_capability"));
    public static final RecipeCapabilityComponent RECIPE_CAPABILITY = new RecipeCapabilityComponent();
    // spotless:on

    @Override
    public Codec<RecipeCapability<?>> codec() {
        return GTRegistries.RECIPE_CAPABILITIES.byNameCodec();
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(RecipeCapability.class);
    }

    @Override
    public String toString() {
        return "recipe_capability";
    }

    @Override
    public ResourceKey<RecipeComponentType<?>> type() {
        return TYPE;
    }
}
