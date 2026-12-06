package com.gregtechceu.gtceu.integration.jade;

import net.minecraft.network.chat.Component;

import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

public class GTElementHelper {

    public static final int SMALL_FLUID_SIZE = 10;

    public static Element smallFluid(JadeFluidObject fluid) {
        return JadeUI.fluid(fluid).size(SMALL_FLUID_SIZE, SMALL_FLUID_SIZE).offset(0, -1);
    }

    /**
     * A single-colored progress bar with text on it.
     *
     * @param progress the filled fraction, 0 to 1
     * @param color    the bar's ARGB color
     * @param box      the box around the bar, for example {@link BoxStyle#nestedBox()}
     */
    public static Element progress(float progress, Component text, int color, BoxStyle box) {
        return JadeUI.progress(new ProgressView(ProgressView.Part.of(progress, color), text, JadeUI.progressStyle(),
                box));
    }
}
