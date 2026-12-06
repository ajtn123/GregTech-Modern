package com.gregtechceu.gtceu.client.renderer;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

/**
 * GT's render types. Since 1.21.5 a render type is a {@link RenderSetup} over a {@link RenderPipeline}; GT's own
 * pipelines are registered with {@link #registerPipelines}.
 * <p>
 * The bloom and face layer render types of earlier versions are gone: bloom waits for a renderer port, and the
 * face layer pass only served Sodium, whose compatibility waits for the renderer port.
 */
public final class GTRenderTypes {

    /** Untextured colored triangle strips, both sides drawn, on top of everything. */
    public static final RenderPipeline LIGHT_RING_PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(GTCEu.id("pipeline/light_ring"))
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLE_STRIP)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .build();

    private static final RenderType LIGHT_RING = RenderType.create("gtceu:light_ring",
            RenderSetup.builder(LIGHT_RING_PIPELINE).createRenderSetup());

    /** Translucent untextured quads, both sides drawn. */
    private static final RenderType MONITOR = RenderType.create("gtceu:central_monitor",
            RenderSetup.builder(RenderPipelines.DEBUG_QUADS).sortOnUpload().createRenderSetup());

    /** Additive untextured quads, like lightning, drawn to the main target. */
    private static final RenderType ASSEMBLY_LINE = RenderType.create("gtceu:assembly_line",
            RenderSetup.builder(RenderPipelines.LIGHTNING).sortOnUpload().createRenderSetup());

    private GTRenderTypes() {}

    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(LIGHT_RING_PIPELINE);
    }

    public static RenderType lightRing() {
        return LIGHT_RING;
    }

    public static RenderType assemblyLine() {
        return ASSEMBLY_LINE;
    }

    public static RenderType getMonitor() {
        return MONITOR;
    }
}
