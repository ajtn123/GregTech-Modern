package com.gregtechceu.gtceu.integration.map.xaeros.worldmap.gui;

import net.minecraft.resources.Identifier;

import xaero.lib.client.gui.widget.Tooltip;
import xaero.map.gui.GuiTexturedButton;

import java.util.function.Supplier;

/**
 * A textured button whose texture is not 256x256. Xaero's 26.1 button takes the texture size, so this only keeps
 * GT's constructor.
 */
public class GuiTexturedButtonWithSize extends GuiTexturedButton {

    public GuiTexturedButtonWithSize(int x, int y, int w, int h, int textureX, int textureY, int textureW, int textureH,
                                     int spriteW, int spriteH, Identifier texture, OnPress onPress,
                                     Supplier<Tooltip> tooltip) {
        super(x, y, w, h, textureX, textureY, textureW, textureH, texture, onPress, tooltip, spriteW, spriteH);
    }
}
