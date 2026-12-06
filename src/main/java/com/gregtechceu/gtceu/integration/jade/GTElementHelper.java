package com.gregtechceu.gtceu.integration.jade;

import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

/**
 * Jade elements for GT's providers. The elements are typed as the {@link LayoutElement} that Jade's tooltips take: a
 * provider is also loaded on a dedicated server, which cannot verify a conversion of an element to that client type.
 */
public class GTElementHelper {

    public static final int SMALL_FLUID_SIZE = 10;

    public static LayoutElement smallFluid(JadeFluidObject fluid) {
        return JadeUI.fluid(fluid).size(SMALL_FLUID_SIZE, SMALL_FLUID_SIZE).offset(0, -1);
    }

    public static LayoutElement smallItem(ItemStack stack) {
        return JadeUI.smallItem(stack);
    }

    /**
     * A single-colored progress bar with text on it.
     *
     * @param progress the filled fraction, 0 to 1
     * @param color    the bar's ARGB color
     * @param box      the box around the bar, for example {@link BoxStyle#nestedBox()}
     */
    public static LayoutElement progress(float progress, Component text, int color, BoxStyle box) {
        return JadeUI.progress(new ProgressView(ProgressView.Part.of(progress, color), text, JadeUI.progressStyle(),
                box));
    }
}
