package com.gregtechceu.gtceu.client.renderer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Records what immediate-mode code writes into a {@link MultiBufferSource}, to submit it later. 26.1 block entity and
 * entity renderers no longer draw into buffers; they submit geometry to a {@link SubmitNodeCollector}. This lets GT's
 * renderers keep drawing into buffers: run them against this source in {@code submit}, then call
 * {@link #submit(SubmitNodeCollector)}.
 * <p>
 * Vertices are recorded as written, already transformed by the caller's pose, and replayed with an identity pose.
 */
public class RecordingBufferSource implements MultiBufferSource {

    private final Map<RenderType, Recording> recordings = new LinkedHashMap<>();
    private final List<Runnable> deferred = new ArrayList<>();
    private SubmitNodeCollector target;

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return recordings.computeIfAbsent(renderType, type -> new Recording());
    }

    public boolean isEmpty() {
        return deferred.isEmpty() && recordings.values().stream().allMatch(Recording::isEmpty);
    }

    /**
     * Defers a submission that cannot be written into a buffer, such as an item, to {@link #submit}, at a copy of the
     * current pose.
     */
    public void defer(PoseStack poseStack, BiConsumer<PoseStack, SubmitNodeCollector> submission) {
        PoseStack.Pose pose = poseStack.last().copy();
        deferred.add(() -> {
            PoseStack copy = new PoseStack();
            copy.last().set(pose);
            submission.accept(copy, target);
        });
    }

    /**
     * Writes a submission into a buffer source: deferred when it records, skipped otherwise.
     */
    public static void defer(MultiBufferSource buffer, PoseStack poseStack,
                             BiConsumer<PoseStack, SubmitNodeCollector> submission) {
        if (buffer instanceof RecordingBufferSource recording) {
            recording.defer(poseStack, submission);
        }
    }

    /**
     * Submits the recorded geometry, one custom geometry node per render type, and clears this source.
     */
    public void submit(SubmitNodeCollector collector) {
        PoseStack identity = new PoseStack();
        for (var entry : recordings.entrySet()) {
            Recording recording = entry.getValue();
            if (recording.isEmpty()) continue;
            collector.submitCustomGeometry(identity, entry.getKey(), (pose, buffer) -> recording.replay(buffer));
        }
        recordings.clear();
        target = collector;
        try {
            deferred.forEach(Runnable::run);
        } finally {
            deferred.clear();
            target = null;
        }
    }

    private static final class Recording implements VertexConsumer {

        private static final int VERTEX = 0, COLOR = 1, UV = 2, UV1 = 3, UV2 = 4, NORMAL = 5, LINE_WIDTH = 6;

        private final IntArrayList ops = new IntArrayList();
        private final IntArrayList ints = new IntArrayList();
        private final FloatArrayList floats = new FloatArrayList();

        boolean isEmpty() {
            return ops.isEmpty();
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            ops.add(VERTEX);
            floats.add(x);
            floats.add(y);
            floats.add(z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return setColor((a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | (b & 0xFF));
        }

        @Override
        public VertexConsumer setColor(int color) {
            ops.add(COLOR);
            ints.add(color);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            ops.add(UV);
            floats.add(u);
            floats.add(v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            ops.add(UV1);
            ints.add(u);
            ints.add(v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            ops.add(UV2);
            ints.add(u);
            ints.add(v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            ops.add(NORMAL);
            floats.add(x);
            floats.add(y);
            floats.add(z);
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            ops.add(LINE_WIDTH);
            floats.add(width);
            return this;
        }

        void replay(VertexConsumer buffer) {
            int i = 0, f = 0;
            for (int n = 0; n < ops.size(); n++) {
                switch (ops.getInt(n)) {
                    case VERTEX -> {
                        buffer.addVertex(floats.getFloat(f), floats.getFloat(f + 1), floats.getFloat(f + 2));
                        f += 3;
                    }
                    case COLOR -> buffer.setColor(ints.getInt(i++));
                    case UV -> {
                        buffer.setUv(floats.getFloat(f), floats.getFloat(f + 1));
                        f += 2;
                    }
                    case UV1 -> {
                        buffer.setUv1(ints.getInt(i), ints.getInt(i + 1));
                        i += 2;
                    }
                    case UV2 -> {
                        buffer.setUv2(ints.getInt(i), ints.getInt(i + 1));
                        i += 2;
                    }
                    case NORMAL -> {
                        buffer.setNormal(floats.getFloat(f), floats.getFloat(f + 1), floats.getFloat(f + 2));
                        f += 3;
                    }
                    case LINE_WIDTH -> buffer.setLineWidth(floats.getFloat(f++));
                    default -> throw new IllegalStateException();
                }
            }
        }
    }
}
