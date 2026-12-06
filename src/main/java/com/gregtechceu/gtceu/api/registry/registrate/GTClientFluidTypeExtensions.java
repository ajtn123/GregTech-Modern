package com.gregtechceu.gtceu.api.registry.registrate;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/**
 * GT fluids' client extensions: the screen overlay when inside a GT fluid. Their textures and tint are in their fluid
 * models since 26.1.
 */
public class GTClientFluidTypeExtensions implements IClientFluidTypeExtensions {

    public static final Identifier FLUID_SCREEN_OVERLAY = GTCEu.id("textures/misc/fluid_screen_overlay.png");
    public static final GTClientFluidTypeExtensions INSTANCE = new GTClientFluidTypeExtensions();

    private GTClientFluidTypeExtensions() {}

    @Override
    public Identifier getRenderOverlayTexture(Minecraft mc) {
        return FLUID_SCREEN_OVERLAY;
    }
}
