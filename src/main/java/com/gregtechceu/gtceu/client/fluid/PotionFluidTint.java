package com.gregtechceu.gtceu.client.fluid;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.material.FluidState;

import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Tints the potion fluid with the color of the potion it holds.
 */
public enum PotionFluidTint implements FluidTintSource {

    INSTANCE;

    /**
     * @return the potion fluid's model; common code creates it here, as it may not convert this tint to a client type
     */
    public static FluidModel.Unbaked model() {
        Material texture = new Material(GTCEu.id("block/fluids/fluid.potion"));
        return new FluidModel.Unbaked(texture, texture, null, INSTANCE);
    }

    @Override
    public int color(FluidState state) {
        return PotionContents.EMPTY.getColor() | 0xFF000000;
    }

    @Override
    public int colorAsStack(FluidStack stack) {
        return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor() | 0xFF000000;
    }
}
