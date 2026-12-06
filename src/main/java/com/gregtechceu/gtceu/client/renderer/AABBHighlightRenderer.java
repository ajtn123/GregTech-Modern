package com.gregtechceu.gtceu.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.Tolerate;

import java.util.List;

@OnlyIn(Dist.CLIENT)
@NoArgsConstructor
public class AABBHighlightRenderer {

    public static final AABBHighlightRenderer INSTANCE = new AABBHighlightRenderer();

    private final List<AABBHighlight> highlights = new ObjectArrayList<>();

    public void tick(PoseStack stack, MultiBufferSource.BufferSource bufferSource, Vec3 cameraPos) {
        if (highlights.isEmpty()) return;
        long time = System.currentTimeMillis();
        highlights.removeIf(h -> time - h.startMillis() >= h.durationMillis());
        if (highlights.isEmpty()) return;

        stack.pushPose();
        stack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        VertexConsumer buffer = bufferSource.getBuffer(RenderTypes.lines());
        float lineWidth = Minecraft.getInstance().gameRenderer.getGameRenderState().windowRenderState
                .appropriateLineWidth;
        for (AABBHighlight highlight : highlights) {
            highlight.render(buffer, stack, time, lineWidth);
        }
        stack.popPose();
        bufferSource.endBatch(RenderTypes.lines());
    }

    public void addHighlight(AABBHighlight highlight) {
        highlights.add(highlight);
    }

    public record AABBHighlight(AABB aabb, int colorARGB,
                                long startMillis, long durationMillis, long phaseMillis,
                                double thickness) {

        public void render(VertexConsumer buffer, PoseStack poseStack, long currentTimeMillis, float lineWidth) {
            if (currentTimeMillis < startMillis) return;
            if ((currentTimeMillis - startMillis) / phaseMillis % 2 == 1) return;

            ShapeRenderer.renderShape(poseStack, buffer, Shapes.create(aabb), 0, 0, 0, colorARGB, lineWidth);
        }

        public void remove() {
            // FIXME CME inbound here!
            AABBHighlightRenderer.INSTANCE.highlights.remove(this);
        }
    }

    public static AABBHighlightBuilder builder() {
        return new AABBHighlightBuilder();
    }

    @Accessors(chain = true, fluent = true)
    public static class AABBHighlightBuilder {

        @Setter
        private AABB aabb = null;
        @Setter
        private int colorARGB = 0xFFFFFFFF;
        @Setter
        private long startMillis = -1;
        @Setter
        private long durationMillis = 10000;
        @Setter
        private long phaseMillis = 300;
        @Setter
        private double thickness = 0.01D;

        @Tolerate
        public AABBHighlightBuilder aabb(BlockPos pos) {
            this.aabb = new AABB(pos);
            return this;
        }

        public AABBHighlightBuilder colorARGB(int alpha, int red, int green, int blue) {
            this.colorARGB = ARGB.color(alpha, red, green, blue);
            return this;
        }

        public AABBHighlight build() {
            if (aabb == null) {
                throw new IllegalArgumentException("AABB can't be null in AABBHighlightBuilder");
            }
            if (startMillis == -1) {
                startMillis = System.currentTimeMillis();
            }
            return new AABBHighlight(aabb, colorARGB, startMillis, durationMillis, phaseMillis, thickness);
        }
    }
}
