package com.gregtechceu.gtceu.client.renderer;

import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import brachy.modularui.drawable.schema.RenderFilter;
import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shows a multiblock's structure in the world, around its controller: each block of the pattern, scaled down a bit
 * so the blocks already in place stay visible.
 * <p>
 * The blocks are drawn like moving piston blocks, lit by the level they stand in. Block entity renderers and fluids
 * of the pattern are not drawn.
 */
@OnlyIn(Dist.CLIENT)
public class PatternPreviewRenderer {

    public static final PatternPreviewRenderer INSTANCE = new PatternPreviewRenderer();

    private static final float BLOCK_SCALE = 0.8F;

    private @Nullable MutableSchema schema;
    private RenderFilter renderFilter = RenderFilter.ALL;
    private @Nullable BlockPos controllerPos;
    private final AtomicInteger timeout = new AtomicInteger(-1);

    /** The blocks to draw, in world space; rebuilt when the preview changes. */
    private @Nullable List<MovingBlockRenderState> blocks;

    // Layer to show in the render preview, MAX_INT is show all
    private int layers = Integer.MAX_VALUE;

    public void showPreview(BlockPos controllerPos, MutableSchema schema, RenderFilter renderFilter, int duration) {
        this.controllerPos = controllerPos;
        this.schema = schema;
        this.renderFilter = renderFilter;
        timeout.set(duration);

        notifyRecompile();
    }

    public void showPreviewCycleLevel(BlockPos controllerPos, MutableSchema schema, int duration) {
        if (controllerPos.equals(this.controllerPos)) {
            var bounds = schema.getBounds();
            int min = bounds.getFirst().getY();
            int max = bounds.getSecond().getY();
            if (layers == Integer.MAX_VALUE) {
                layers = min;
            } else {
                layers += 1;
                if (layers > max) {
                    layers = Integer.MAX_VALUE;
                }
            }
        } else {
            layers = Integer.MAX_VALUE;
        }
        RenderFilter renderFilter;
        if (layers == Integer.MAX_VALUE) {
            renderFilter = RenderFilter.ALL;
        } else {
            int shownLayer = layers;
            renderFilter = (pos, state) -> pos.getY() == shownLayer;
        }
        showPreview(controllerPos, schema, renderFilter, duration);
    }

    public void clientTick() {
        if (timeout.get() > 0 && timeout.decrementAndGet() <= 0) {
            dispose();
        }
    }

    public void notifyRecompile() {
        this.blocks = null;
    }

    public void dispose() {
        this.schema = null;
        this.controllerPos = null;
        this.blocks = null;
        this.timeout.set(-1);
    }

    /**
     * Submits the preview's blocks.
     *
     * @param poseStack the level's pose stack, in camera space
     */
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, Vec3 cameraPos) {
        if (timeout.get() <= 0) return;
        List<MovingBlockRenderState> blocks = getOrBuildBlocks();
        if (blocks == null) return;

        for (MovingBlockRenderState block : blocks) {
            BlockPos pos = block.blockPos;
            poseStack.pushPose();
            poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
            // scale the rendered model down by a bit
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.scale(BLOCK_SCALE, BLOCK_SCALE, BLOCK_SCALE);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            collector.submitMovingBlock(poseStack, block);
            poseStack.popPose();
        }
    }

    private @Nullable List<MovingBlockRenderState> getOrBuildBlocks() {
        if (this.blocks != null) return this.blocks;

        ClientLevel level = Minecraft.getInstance().level;
        if (this.schema == null || this.controllerPos == null || level == null) return null;

        List<MovingBlockRenderState> blocks = new ArrayList<>();
        for (Map.Entry<BlockPos, BlockState> entry : this.schema) {
            BlockPos relativePos = entry.getKey();
            BlockState state = entry.getValue();
            if (state.isAir() || state.getRenderShape() != RenderShape.MODEL) continue;
            if (!renderFilter.shouldRender(relativePos, state)) continue;

            BlockPos worldPos = this.controllerPos.offset(relativePos);
            MovingBlockRenderState block = new MovingBlockRenderState();
            block.blockPos = worldPos;
            block.randomSeedPos = worldPos;
            block.blockState = state;
            block.biome = level.getBiome(worldPos);
            block.cardinalLighting = level.cardinalLighting();
            block.lightEngine = level.getLightEngine();
            blocks.add(block);
        }
        this.blocks = blocks;
        return blocks;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PatternPreviewRenderer that)) return false;

        return Objects.equals(this.schema, that.schema);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.schema);
    }
}
