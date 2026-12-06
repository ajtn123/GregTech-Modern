package com.gregtechceu.gtceu.common.mui.widgets.prospector;

import com.gregtechceu.gtceu.api.item.component.prospector.ProspectingUpdatePacket;
import org.joml.Matrix3x2fStack;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.gregtechceu.gtceu.api.item.component.prospector.ProspectorMode;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.screen.viewport.GuiContext;
import brachy.modularui.theme.WidgetTheme;
import com.mojang.blaze3d.platform.NativeImage;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import java.lang.reflect.Array;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@NullMarked
@OnlyIn(Dist.CLIENT)
/**
 * The prospector map: a texture of the prospected cells, drawn with the special grid and the player's arrow on top.
 */
public class ProspectorMapTexture<T> implements IDrawable, AutoCloseable {

    private static final UITexture ARROW = GuiTextures.PLAY.withColorOverride(0xFFFF0000);

    private final ProspectorMapHandler<T> mapHandler;
    @Getter
    private final int imageWidth;
    @Getter
    private final int imageHeight;
    public final T[][][] data;
    private final T[] emptyCell;
    /** Made when the first data arrives, since 26.1 textures are GPU objects that need the render thread. */
    private @Nullable DynamicTexture texture;

    public ProspectorMapTexture(ProspectorMapHandler<T> mapHandler) {
        this.mapHandler = mapHandler;

        ProspectorMode<T> mode = mapHandler.getMode();
        int diameter = mapHandler.getChunkRadius() * 2 - 1;

        this.imageWidth = this.imageHeight = diameter * 16 + 1;
        // noinspection unchecked
        this.data = (T[][][]) Array.newInstance(mode.getItemClass(),
                diameter * mode.cellSize, diameter * mode.cellSize, 0);
        // noinspection unchecked
        this.emptyCell = (T[]) Array.newInstance(mode.getItemClass(), 0);
    }

    private T[] applySelectionFilter(T @Nullable [] items) {
        if (items == null || items.length == 0) return this.emptyCell;

        String selected = mapHandler.getSelected();
        if (selected == null) return items;

        ProspectorMode<T> mode = mapHandler.getMode();
        int matches = 0;
        for (T item : items) {
            if (selected.equals(mode.getUniqueId(item))) matches++;
        }
        if (matches == items.length) return items;
        if (matches == 0) return this.emptyCell;

        // noinspection unchecked
        T[] filtered = (T[]) Array.newInstance(mode.getItemClass(), matches);
        int i = 0;
        for (T item : items) {
            if (selected.equals(mode.getUniqueId(item))) filtered[i++] = item;
        }
        return filtered;
    }

    public void updateTexture(ProspectingUpdatePacket<T> packet) {
        int ox = packet.chunkX - mapHandler.getPlayerChunkPos().x();
        int oz = packet.chunkZ - mapHandler.getPlayerChunkPos().z();

        int currentColumn = (mapHandler.getChunkRadius() - 1) + ox;
        int currentRow = (mapHandler.getChunkRadius() - 1) + oz;
        if (currentRow < 0) {
            return;
        }

        ProspectorMode<T> mode = mapHandler.getMode();
        for (int x = 0; x < mode.cellSize; x++) {
            System.arraycopy(packet.data[x], 0, data[x + currentColumn * mode.cellSize], currentRow * mode.cellSize,
                    mode.cellSize);
        }

        loadToImage();
    }

    private void drawImage(NativeImage image) {
        ProspectorMode<T> mode = mapHandler.getMode();

        for (int x = 0; x < this.imageWidth; x++) {
            for (int z = 0; z < this.imageHeight; z++) {
                // the last row/column is the closing grid line, past the end of the data
                boolean edge = x == this.imageWidth - 1 || z == this.imageHeight - 1;

                boolean drewColor = false;
                // draw items
                if (!edge) {
                    T[] items = this.data[x * mode.cellSize / 16][z * mode.cellSize / 16];
                    for (T item : items) {
                        if (mapHandler.getSelected() == null ||
                                mapHandler.getSelected().equals(mode.getUniqueId(item))) {
                            int color = mode.getItemColor(item);
                            image.setPixel(x, z, color | 0xFF000000);

                            drewColor = true;
                            break;
                        }
                    }
                }
                if (!drewColor) {
                    // draw background color
                    image.setPixel(x, z, (mapHandler.isDarkMode() ? 0xFF666666 : 0xFFFFFFFF));
                }
                if (x % 16 == 0 || z % 16 == 0) {
                    // an opaque black grid line
                    image.setPixel(x, z, 0xFF000000);
                }
            }
        }
    }

    public void loadToImage() {
        if (this.texture == null) {
            this.texture = new DynamicTexture(() -> "GT prospector map", this.imageWidth, this.imageHeight, false);
        }
        drawImage(this.texture.getPixels());
        this.texture.upload();
    }

    @Override
    public void close() {
        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }
    }

    @Override
    public void draw(GuiContext context, int x, int y, int width, int height, WidgetTheme widgetTheme) {
        if (this.texture == null) return;

        context.getGraphics().blit(this.texture.getTextureView(), this.texture.getSampler(),
                x, y, x + width, y + height, 0.0f, 1.0f, 0.0f, 1.0f);

        // draw special grid (e.g. fluid)
        final ProspectorMode<T> mode = mapHandler.getMode();
        final int diameter = mapHandler.getChunkRadius() * 2 - 1;
        for (int cx = 0; cx < diameter; cx++) {
            for (int cz = 0; cz < diameter; cz++) {
                T[] items = applySelectionFilter(this.data[cx * mode.cellSize][cz * mode.cellSize]);
                if (items.length == 0) continue;

                mode.drawSpecialGrid(context, items, x + cx * 16 + 1, y + cz * 16 + 1, 15, 15);
            }
        }

        Player player = this.mapHandler.getPlayer();
        // the map is anchored to the chunk the player was in when it was opened, not to the one they're in now
        ChunkPos mapChunkPos = this.mapHandler.getPlayerChunkPos();
        int chunkRadius = this.mapHandler.getChunkRadius();

        float playerRotationDeg = ((player.getVisualRotationYInDegrees() % 360.0f) + 180f) - 90.0f;
        int playerXGui = player.getBlockX() - (mapChunkPos.x() - chunkRadius + 1) * 16;
        int playerYGui = player.getBlockZ() - (mapChunkPos.z() - chunkRadius + 1) * 16;
        if (playerXGui < 0 || playerXGui >= diameter * 16 || playerYGui < 0 || playerYGui >= diameter * 16) {
            return;
        }

        Matrix3x2fStack pose = context.graphicsPose();

        // the arrow draws above the map
        context.getGraphics().nextStratum();
        pose.pushMatrix();
        pose.translate(x + playerXGui, y + playerYGui);
        pose.rotate(Mth.DEG_TO_RAD * playerRotationDeg);
        pose.translate(-5.f, -5.f);

        ARROW.draw(context, 0, 0, 10, 10, widgetTheme);
        pose.popMatrix();
    }
}
