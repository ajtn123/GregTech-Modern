package com.gregtechceu.gtceu.client.item;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * GT's numeric item model properties, by property name and item. Client item definitions read them with a
 * {@code range_dispatch} over {@link GTItemPropertyRange}.
 */
public final class GTItemProperties {

    private static final Map<Identifier, Map<Item, StackProperty>> PROPERTIES = new HashMap<>();

    private GTItemProperties() {}

    public static synchronized void register(Item item, Identifier name, StackProperty property) {
        PROPERTIES.computeIfAbsent(name, k -> new IdentityHashMap<>()).put(item, property);
    }

    public static synchronized @Nullable StackProperty get(Item item, Identifier name) {
        var byItem = PROPERTIES.get(name);
        return byItem == null ? null : byItem.get(item);
    }

    @FunctionalInterface
    public interface StackProperty {

        float apply(ItemStack stack);
    }
}
