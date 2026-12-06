package com.gregtechceu.gtceu.common.mui.widgets;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.util.Mth;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.drawable.render.MuiPipelines;
import brachy.modularui.screen.viewport.GuiContext;
import brachy.modularui.theme.WidgetTheme;
import brachy.modularui.value.sync.DoubleSyncValue;
import lombok.Setter;
import lombok.experimental.Accessors;

@Accessors(chain = true)
public class SteamDialWidget implements IDrawable {

    private final DoubleSyncValue progress;
    @Setter
    private float minAngle;
    @Setter
    private float maxAngle;
    @Setter
    private int color;
    private float lastAngle = Float.NaN;
    @Setter
    private UITexture texture;

    public SteamDialWidget(DoubleSyncValue progress) {
        this.progress = progress;
    }

    @Override
    public void draw(GuiContext context, int x, int y, int width, int height, WidgetTheme widgetTheme) {
        GuiGraphicsExtractor graphics = context.getGraphics();

        float halfH = height / 2.0f;

        final float progressPercent = Mth.clamp(progress.getFloatValue(), 0.0f, 1.0f);
        final float angle = Mth.lerp(progressPercent, this.minAngle, this.maxAngle);

        if (Float.isNaN(lastAngle)) {
            lastAngle = angle;
        } else {
            lastAngle = (lastAngle + angle) / 2.0f;
        }
        final float lastAngleF = lastAngle;

        final float sinAngle = Mth.sin(-lastAngleF);
        final float cosAngle = Mth.cos(-lastAngleF);

        // the needle: its tip, two side corners and its tail, as a strip
        float[] xs = { x + width * cosAngle, x + halfH * sinAngle, x - halfH * sinAngle, x - halfH * cosAngle };
        float[] ys = { y + width * sinAngle, y - halfH * cosAngle, y + halfH * cosAngle, y - halfH * sinAngle };
        float reach = Math.max(width, halfH);
        float minX = x - reach, minY = y - reach, maxX = x + reach, maxY = y + reach;

        if (texture == null) {
            GuiDraw.submit(graphics, MuiPipelines.GUI_TRIANGLE_STRIP, TextureSetup.noTexture(), minX, minY, maxX, maxY,
                    (buffer, pose) -> {
                        for (int i = 0; i < 4; i++) {
                            buffer.addVertexWith2DPose(pose, xs[i], ys[i]).setColor(color);
                        }
                    });
        } else {
            // there is no textured strip pipeline, so the quad is drawn as a fan: corners 0, 1, 3, 2
            float[] us = { 0.0f, 1.0f, 1.0f, 0.0f };
            float[] vs = { 0.0f, 0.0f, 1.0f, 1.0f };
            int[] order = { 0, 1, 3, 2 };
            GuiDraw.submit(graphics, MuiPipelines.GUI_TEXTURED_TRIANGLE_FAN, GuiDraw.textureSetup(texture.location),
                    minX, minY, maxX, maxY, (buffer, pose) -> {
                        for (int i = 0; i < 4; i++) {
                            int corner = order[i];
                            buffer.addVertexWith2DPose(pose, xs[corner], ys[corner]).setUv(us[i], vs[i])
                                    .setColor(color);
                        }
                    });
        }
    }
}
