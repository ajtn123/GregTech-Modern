package com.gregtechceu.gtceu.utils;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class TagUtil {

    /** A data-generation lookup supplies named tag references without resolving their members. */
    private static final class TagReferences {
        static final HolderLookup.Provider LOOKUP = new RegistrySetBuilder()
                .build(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    }

    /**
     * The holder set of a tag in a built-in registry. Minecraft 26.1 no longer creates unbound tags on demand in
     * frozen registries, so a tag that is not loaded yet (datagen, static initialisers) gets an unbound named set.
     * It serialises as the tag, but its contents can only be read once the tag is loaded; code that runs during a
     * reload should take holder sets from the reload's {@link net.minecraft.core.HolderLookup.Provider} instead.
     */
    public static <T> HolderSet<T> holderSet(Registry<T> registry, TagKey<T> tag) {
        return registry.get(tag)
                .orElseGet(() -> TagReferences.LOOKUP.lookupOrThrow(registry.key()).getOrThrow(tag));
    }

    /**
     * Minecraft 26.1 removed {@code Ingredient.of(TagKey)}.
     */
    public static Ingredient ingredient(TagKey<Item> tag) {
        return Ingredient.of(holderSet(BuiltInRegistries.ITEM, tag));
    }

    /**
     * NeoForge 26.1 removed {@code FluidIngredient.tag(TagKey)}.
     */
    public static FluidIngredient fluidIngredient(TagKey<Fluid> tag) {
        return FluidIngredient.of(holderSet(BuiltInRegistries.FLUID, tag));
    }

    public static SizedIngredient sizedIngredient(TagKey<Item> tag, int count) {
        return new SizedIngredient(ingredient(tag), count);
    }

    public static SizedFluidIngredient sizedFluidIngredient(TagKey<Fluid> tag, int amount) {
        return new SizedFluidIngredient(fluidIngredient(tag), amount);
    }

    /**
     * Creates a tag under the {@code c} or {@code minecraft} namespace
     * 
     * @param vanilla Whether to use vanilla namespace instead of common
     * @return Tag {@code #c:path} or {@code #minecraft:path}
     */
    public static <T> TagKey<T> createTag(ResourceKey<? extends Registry<T>> registryKey, String path,
                                          boolean vanilla) {
        if (vanilla) return TagKey.create(registryKey, Identifier.withDefaultNamespace(path));
        return TagKey.create(registryKey, Identifier.fromNamespaceAndPath("c", path));
    }

    /**
     * Creates a tag under the {@code gtceu} namespace
     * 
     * @return {@code #gtceu:path}
     */
    public static <T> TagKey<T> createModTag(ResourceKey<? extends Registry<T>> registryKey, String path) {
        return TagKey.create(registryKey, GTCEu.id(path));
    }

    /**
     * Creates a block tag under the {@code c} namespace
     * 
     * @return Block tag {@code #c:path}
     */
    public static TagKey<Block> createBlockTag(String path) {
        return createTag(Registries.BLOCK, path, false);
    }

    /**
     * Creates a block tag under the {@code c} or {@code minecraft} namespace
     * 
     * @param vanilla Whether to use vanilla namespace instead of common
     * @return Block tag {@code #c:path} or {@code #minecraft:path}
     */
    public static TagKey<Block> createBlockTag(String path, boolean vanilla) {
        return createTag(Registries.BLOCK, path, vanilla);
    }

    /**
     * Creates a block tag under the {@code gtceu} namespace
     *
     * @return Block tag {@code #gtceu:path}
     */
    public static TagKey<Block> createModBlockTag(String path) {
        return createModTag(Registries.BLOCK, path);
    }

    /**
     * Creates an item tag under the {@code c} namespace
     * 
     * @return Item tag {@code #c:path}
     */
    public static TagKey<Item> createItemTag(String path) {
        return createTag(Registries.ITEM, path, false);
    }

    /**
     * Creates an item tag under the {@code c} or {@code minecraft} namespace
     * 
     * @param vanilla Whether to use vanilla namespace instead of common
     * @return Item tag {@code #c:path} or {@code #minecraft:path}
     */
    public static TagKey<Item> createItemTag(String path, boolean vanilla) {
        return createTag(Registries.ITEM, path, vanilla);
    }

    /**
     * Creates an item tag under the {@code gtceu} namespace
     * 
     * @return Item tag {@code #gtceu:path}
     */
    public static TagKey<Item> createModItemTag(String path) {
        return createModTag(Registries.ITEM, path);
    }

    /**
     * Creates a fluid tag under the {@code c} namespace
     * 
     * @return Fluid tag {@code #c:path}
     */
    public static TagKey<Fluid> createFluidTag(String path) {
        return createTag(Registries.FLUID, path, false);
    }

    /**
     * Generates fluid tag under GTM namespace
     *
     * @return Fluid tag #gtceu:path
     */
    public static TagKey<Fluid> createModFluidTag(String path) {
        return createModTag(Registries.FLUID, path);
    }

    public static <T> TagKey<T> optionalTag(ResourceKey<? extends Registry<T>> registryKey, Identifier path) {
        return TagKey.create(registryKey, path);
    }
}
