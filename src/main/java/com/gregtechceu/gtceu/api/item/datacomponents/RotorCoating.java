package com.gregtechceu.gtceu.api.item.datacomponents;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.With;

/**
 * The coating of a coated turbine rotor: its material, and how much of the coating's own durability is used up.
 * From the GTO edition (bf08e3877).
 */
public record RotorCoating(Material material, @With int damage, int maxDamage) {

    // spotless:off
    public static final Codec<RotorCoating> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GTRegistries.MATERIALS.byNameCodec().fieldOf("material").forGetter(RotorCoating::material),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("damage").forGetter(RotorCoating::damage),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_damage").forGetter(RotorCoating::maxDamage)
    ).apply(instance, RotorCoating::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, RotorCoating> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(GTRegistries.Keys.MATERIAL), RotorCoating::material,
            ByteBufCodecs.VAR_INT, RotorCoating::damage,
            ByteBufCodecs.VAR_INT, RotorCoating::maxDamage,
            RotorCoating::new);
    // spotless:on

    public boolean isWornOut() {
        return damage >= maxDamage;
    }
}
