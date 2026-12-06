package com.gregtechceu.gtceu.client.color;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

/**
 * Tints one tint index of an item with the {@link GTItemTint} registered for the item.
 */
public record GTItemTintSource(int index) implements ItemTintSource {

    public static final Identifier ID = GTCEu.id("item_tint");
    public static final MapCodec<GTItemTintSource> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("index").forGetter(GTItemTintSource::index))
            .apply(instance, GTItemTintSource::new));

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        GTItemTint tint = GTItemTints.get(stack.getItem());
        return tint == null ? -1 : GTItemTints.opaqueIfRGB(tint.getColor(stack, index));
    }

    @Override
    public MapCodec<GTItemTintSource> type() {
        return MAP_CODEC;
    }
}
