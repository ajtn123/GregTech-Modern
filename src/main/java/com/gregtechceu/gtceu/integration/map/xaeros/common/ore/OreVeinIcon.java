package com.gregtechceu.gtceu.integration.map.xaeros.common.ore;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.map.layer.builtin.OreRenderLayer;

import net.minecraft.client.Minecraft;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

/**
 * Draws an ore vein's icon on Xaero's maps: the vein's raw ore, tinted with its material's colors, and a border.
 * Xaero's 26.1 element graphics only blit untinted sprites, so the icon is drawn into the map's buffers.
 */
public final class OreVeinIcon {

    private OreVeinIcon() {}

    /**
     * Draws the icon centered on the pose's origin.
     *
     * @param secondaryLayer whether to draw the raw ore's secondary layer too
     */
    public static void draw(PoseStack poseStack, MultiBufferSource buffers, OreVeinElement element,
                            boolean secondaryLayer) {
        int size = ConfigHolder.INSTANCE.compat.minimap.oreIconSize;
        float half = size / 2f;
        Material material = OreRenderLayer.getMaterial(element.getVein());
        MaterialIconSet iconSet = material == null ? MaterialIconSet.DULL.value() : material.getMaterialIconSet();
        int primaryColor = material == null ? 0xFFFFFFFF : material.getMaterialARGB() | 0xFF000000;
        Matrix4f pose = poseStack.last().pose();

        sprite(pose, buffers, MaterialIconType.rawOre.getItemTexturePath(iconSet, true), -half, -half, half, half,
                primaryColor);
        if (secondaryLayer && material != null) {
            sprite(pose, buffers, MaterialIconType.rawOre.getItemTexturePath(iconSet, "secondary", true),
                    -half, -half, half, half, material.getMaterialSecondaryARGB() | 0xFF000000);
        }

        int borderColor = ConfigHolder.INSTANCE.compat.minimap.getBorderColor(primaryColor);
        if ((borderColor & 0xFF000000) != 0) {
            float thickness = Math.max(1, size / 16);
            VertexConsumer consumer = buffers.getBuffer(RenderTypes.textBackground());
            rect(pose, consumer, -half, -half, half, -half + thickness, borderColor);
            rect(pose, consumer, -half, half - thickness, half, half, borderColor);
            rect(pose, consumer, -half, -half, -half + thickness, half, borderColor);
            rect(pose, consumer, half - thickness, -half, half, half, borderColor);
        }
    }

    private static void sprite(Matrix4f pose, MultiBufferSource buffers, Identifier texture,
                               float x1, float y1, float x2, float y2, int color) {
        if (texture == null) return;
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager()
                .getAtlasOrThrow(AtlasIds.ITEMS).getSprite(texture);
        VertexConsumer consumer = buffers.getBuffer(RenderTypes.text(sprite.atlasLocation()));
        int light = LightCoordsUtil.FULL_BRIGHT;
        consumer.addVertex(pose, x1, y2, 0).setColor(color).setUv(sprite.getU0(), sprite.getV1()).setLight(light);
        consumer.addVertex(pose, x2, y2, 0).setColor(color).setUv(sprite.getU1(), sprite.getV1()).setLight(light);
        consumer.addVertex(pose, x2, y1, 0).setColor(color).setUv(sprite.getU1(), sprite.getV0()).setLight(light);
        consumer.addVertex(pose, x1, y1, 0).setColor(color).setUv(sprite.getU0(), sprite.getV0()).setLight(light);
    }

    private static void rect(Matrix4f pose, VertexConsumer consumer, float x1, float y1, float x2, float y2,
                             int color) {
        int light = LightCoordsUtil.FULL_BRIGHT;
        consumer.addVertex(pose, x1, y2, 0).setColor(color).setLight(light);
        consumer.addVertex(pose, x2, y2, 0).setColor(color).setLight(light);
        consumer.addVertex(pose, x2, y1, 0).setColor(color).setLight(light);
        consumer.addVertex(pose, x1, y1, 0).setColor(color).setLight(light);
    }
}
