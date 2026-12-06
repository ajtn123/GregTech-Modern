package com.gregtechceu.gtceu.client.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.item.LampBlockItem;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

/**
 * Whether a lamp item's {@link LampBlockItem.LampData} has a flag set. A lamp item looks like its block placed
 * unpowered: lit when inverted, with bloom when also set to bloom.
 */
public record LampItemProperty(Flag flag) implements ConditionalItemModelProperty {

    public static final Identifier ID = GTCEu.id("lamp");
    public static final MapCodec<LampItemProperty> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Flag.CODEC.fieldOf("flag").forGetter(LampItemProperty::flag))
            .apply(instance, LampItemProperty::new));

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed,
                       ItemDisplayContext displayContext) {
        LampBlockItem.LampData data = stack.getOrDefault(GTDataComponents.LAMP_DATA, LampBlockItem.LampData.EMPTY);
        return switch (flag) {
            case INVERTED -> data.inverted();
            case BLOOM -> data.bloom();
        };
    }

    @Override
    public MapCodec<LampItemProperty> type() {
        return MAP_CODEC;
    }

    public enum Flag implements StringRepresentable {

        INVERTED("inverted"),
        BLOOM("bloom");

        public static final Codec<Flag> CODEC = StringRepresentable.fromEnum(Flag::values);

        private final String name;

        Flag(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
