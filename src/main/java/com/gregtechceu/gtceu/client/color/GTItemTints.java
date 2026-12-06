package com.gregtechceu.gtceu.client.color;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The tints of GT items. 26.1 items are tinted by the {@code tints} of their client item definitions; GT's client
 * items give every tinted item {@link #TINT_LAYERS} {@link GTItemTintSource}s, which look the tint up here.
 */
public final class GTItemTints {

    /** How many tint indices an item's tint covers. */
    public static final int TINT_LAYERS = 4;

    private static final Map<Item, GTItemTint> TINTS = new IdentityHashMap<>();

    private GTItemTints() {}

    /**
     * 26.1 tints are ARGB. GT tints may give plain RGB colors, which would be transparent, so those are made opaque.
     */
    public static int opaqueIfRGB(int color) {
        return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
    }

    public static synchronized void register(GTItemTint tint, ItemLike... items) {
        for (ItemLike item : items) {
            TINTS.put(item.asItem(), tint);
        }
    }

    public static synchronized @Nullable GTItemTint get(Item item) {
        return TINTS.get(item);
    }

    public static boolean isTinted(Item item) {
        return get(item) != null;
    }

    /**
     * The {@code tints} of a tinted item's client item model.
     */
    public static JsonArray tintsJson() {
        JsonArray tints = new JsonArray();
        for (int i = 0; i < TINT_LAYERS; i++) {
            JsonObject tint = new JsonObject();
            tint.addProperty("type", GTItemTintSource.ID.toString());
            tint.addProperty("index", i);
            tints.add(tint);
        }
        return tints;
    }

    /**
     * Adds the item's tints to a {@code minecraft:model} client item model, if the item is tinted.
     */
    public static JsonObject withTints(Item item, JsonObject itemModel) {
        if (isTinted(item) && "minecraft:model".equals(itemModel.get("type").getAsString())) {
            itemModel.add("tints", tintsJson());
        }
        return itemModel;
    }

    /**
     * Tints the item on the client, in place of Registrate's removed item color. Use with
     * {@code ItemBuilder#transform}.
     */
    public static <T extends Item, P> NonNullUnaryOperator<ItemBuilder<T, P>> itemTint(NonNullSupplier<Supplier<GTItemTint>> tint) {
        return builder -> builder.onRegister(item -> {
            if (GTCEu.isClientSide()) {
                register(tint.get().get(), item);
            }
        });
    }
}
