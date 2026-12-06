package com.gregtechceu.gtceu.client.color;

import net.minecraft.world.item.ItemStack;

/**
 * An item's tint, by the tint index of its model's quads, as an ARGB color or {@code -1} for none.
 * <p>
 * Register one with {@link GTItemTints}; client item definitions apply it through {@link GTItemTintSource}.
 */
@FunctionalInterface
public interface GTItemTint {

    int getColor(ItemStack stack, int tintIndex);
}
