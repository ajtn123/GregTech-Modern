package com.gregtechceu.gtceu.client.bloom;

import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * How a group of GT effects (particles, bloom effects) is drawn. Effects that share a render setup are drawn into the
 * same buffer of its {@link RenderType}, which carries the shader, blending and depth state.
 */
@FunctionalInterface
public interface IRenderSetup {

    RenderType renderType();
}
