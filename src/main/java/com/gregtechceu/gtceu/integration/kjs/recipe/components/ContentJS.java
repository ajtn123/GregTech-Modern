package com.gregtechceu.gtceu.integration.kjs.recipe.components;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.content.Content;

import net.minecraft.resources.ResourceKey;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaStorage;
import dev.latvian.mods.rhino.type.TypeInfo;

public record ContentJS<T>(RecipeComponent<T> baseComponent, RecipeCapability<?> capability)
        implements RecipeComponent<Content> {

    public static final ResourceKey<RecipeComponentType<?>> TYPE = RecipeComponentType.key(GTCEu.id("content"));
    // spotless:off
    public static final MapCodec<ContentJS<?>> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RecipeSchemaStorage.COMPONENT_CODEC.fieldOf("component").forGetter(ContentJS::baseComponent),
            RecipeCapabilityComponent.RECIPE_CAPABILITY.codec().fieldOf("capability").forGetter(ContentJS::capability)
    ).apply(instance, ContentJS::new));
    // spotless:on

    public static <T> ContentJS<T> create(RecipeComponent<T> baseComponent, RecipeCapability<?> capability) {
        return new ContentJS<>(baseComponent, capability);
    }

    @Override
    public Codec<Content> codec() {
        return Content.codec(capability);
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(Content.class);
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean matches(RecipeMatchContext cx, Content value, ReplacementMatchInfo match) {
        return baseComponent.matches(cx, (T) value.content(), match);
    }

    @Override
    public Content replace(RecipeScriptContext cx, Content original, ReplacementMatchInfo match, Object with) {
        if (!matches(cx, original, match)) {
            return original;
        }
        return new Content(
                baseComponent.replace(cx,
                        baseComponent.wrap(cx, original.content()), match, with),
                original.chance(), original.maxChance());
    }

    @Override
    public String toString() {
        return baseComponent.toString() + "_content";
    }

    @Override
    public ResourceKey<RecipeComponentType<?>> type() {
        return TYPE;
    }
}
