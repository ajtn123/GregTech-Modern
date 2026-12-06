package com.gregtechceu.gtceu.integration.kjs.recipe.components;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.util.ID;
import dev.latvian.mods.rhino.type.TypeInfo;

public class ResourceLocationComponent implements RecipeComponent<Identifier> {

    // spotless:off
    public static final ResourceKey<RecipeComponentType<?>> TYPE = RecipeComponentType.key(GTCEu.id("tag"));
    public static final ResourceLocationComponent RESOURCE_LOCATION = new ResourceLocationComponent();
    // spotless:on

    @Override
    public Codec<Identifier> codec() {
        return Identifier.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(Identifier.class).or(TypeInfo.STRING);
    }

    @Override
    public Identifier wrap(RecipeScriptContext cx, Object from) {
        return ID.kjs(from);
    }

    @Override
    public String toString() {
        return "resource_location";
    }

    @Override
    public ResourceKey<RecipeComponentType<?>> type() {
        return TYPE;
    }
}
