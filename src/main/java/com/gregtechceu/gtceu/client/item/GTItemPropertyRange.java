package com.gregtechceu.gtceu.client.item;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

/**
 * A numeric item model property that reads the {@link GTItemProperties} property of its name for the item, or 0 if
 * the item has none.
 */
public record GTItemPropertyRange(Identifier name) implements RangeSelectItemModelProperty {

    public static final Identifier ID = GTCEu.id("item_property");
    public static final MapCodec<GTItemPropertyRange> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Identifier.CODEC.fieldOf("name").forGetter(GTItemPropertyRange::name))
            .apply(instance, GTItemPropertyRange::new));

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        var property = GTItemProperties.get(stack.getItem(), name);
        return property == null ? 0 : property.apply(stack);
    }

    @Override
    public MapCodec<GTItemPropertyRange> type() {
        return MAP_CODEC;
    }
}
