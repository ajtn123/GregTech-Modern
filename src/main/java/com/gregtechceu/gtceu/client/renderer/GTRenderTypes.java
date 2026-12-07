package com.gregtechceu.gtceu.client.renderer;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

/**
 * GT's render types. Since 1.21.5 a render type is a {@link RenderSetup} over a {@link RenderPipeline}; GT's own
 * pipelines are registered with {@link #registerPipelines}.
 * <p>
 * The face layer render type of earlier versions is gone: the face layer pass only served Sodium, whose
 * compatibility waits for the renderer port.
 */
public final class GTRenderTypes {

    /**
     * The render state of everything drawn into the bloom target, as GT set it up before 26.1: depth tested against
     * the level's depth but not written, pulled towards the camera by a polygon offset so that it wins against the
     * faces it was copied from, back faces culled and no blending.
     */
    public static final DepthStencilState BLOOM_DEPTH_STATE = new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL,
            false, -0.5F, -5.0F);

    /** Untextured colored triangle strips, both sides drawn, opaque and depth tested. */
    public static final RenderPipeline LIGHT_RING_PIPELINE = RenderPipeline
            .builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(GTCEu.id("pipeline/light_ring"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLE_STRIP)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .build();

    /**
     * Block faces with bloom, drawn per chunk section from GT's own section meshes. Like vanilla's terrain pipeline,
     * the vertices are relative to their section, whose position comes from the {@code ChunkSection} uniform.
     */
    public static final RenderPipeline BLOOM_BLOCK_PIPELINE = RenderPipeline.builder(RenderPipelines.FOG_SNIPPET)
            .withLocation(GTCEu.id("pipeline/bloom_block"))
            .withVertexShader(GTCEu.id("core/rendertype_bloom"))
            .withFragmentShader(GTCEu.id("core/rendertype_bloom"))
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withUniform("ChunkSection", UniformType.UNIFORM_BUFFER)
            .withUniform("Globals", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withSampler("Sampler2")
            .withVertexFormat(DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS)
            .withDepthStencilState(BLOOM_DEPTH_STATE)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .build();

    /**
     * {@link #BLOOM_BLOCK_PIPELINE} for faces collected from Sodium's chunk meshing. Before 26.1 GT drew these with a
     * Sodium chunk pass of its own whose alpha cutoff discarded nothing, so the fully transparent texels of a face
     * reach the bloom target too, with their color.
     */
    public static final RenderPipeline BLOOM_BLOCK_SODIUM_PIPELINE = BLOOM_BLOCK_PIPELINE.toBuilder()
            .withLocation(GTCEu.id("pipeline/bloom_block_sodium"))
            .withShaderDefine("KEEP_TRANSPARENT")
            .build();

    /** Untextured colored triangle strips drawn into the bloom target, such as the fusion reactor's ring. */
    public static final RenderPipeline BLOOM_TRIANGLE_STRIP_PIPELINE = RenderPipeline
            .builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(GTCEu.id("pipeline/bloom_triangle_strip"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLE_STRIP)
            .withDepthStencilState(BLOOM_DEPTH_STATE)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .build();

    /** Untextured colored quads drawn into the bloom target, such as glowing particles. */
    public static final RenderPipeline BLOOM_QUADS_PIPELINE = RenderPipeline
            .builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(GTCEu.id("pipeline/bloom_quads"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .withDepthStencilState(BLOOM_DEPTH_STATE)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .build();

    private static final RenderType LIGHT_RING = RenderType.create("gtceu:light_ring",
            RenderSetup.builder(LIGHT_RING_PIPELINE).createRenderSetup());

    private static final RenderType BLOOM_TRIANGLE_STRIP = RenderType.create("gtceu:bloom_triangle_strip",
            RenderSetup.builder(BLOOM_TRIANGLE_STRIP_PIPELINE).createRenderSetup());

    private static final RenderType BLOOM_QUADS = RenderType.create("gtceu:bloom_quads",
            RenderSetup.builder(BLOOM_QUADS_PIPELINE).createRenderSetup());

    /** Translucent untextured quads, both sides drawn. */
    private static final RenderType MONITOR = RenderType.create("gtceu:central_monitor",
            RenderSetup.builder(RenderPipelines.DEBUG_QUADS).sortOnUpload().createRenderSetup());

    /** Additive untextured quads, like lightning, drawn to the main target. */
    private static final RenderType ASSEMBLY_LINE = RenderType.create("gtceu:assembly_line",
            RenderSetup.builder(RenderPipelines.LIGHTNING).sortOnUpload().createRenderSetup());

    private GTRenderTypes() {}

    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(LIGHT_RING_PIPELINE);
        event.registerPipeline(BLOOM_BLOCK_PIPELINE);
        event.registerPipeline(BLOOM_BLOCK_SODIUM_PIPELINE);
        event.registerPipeline(BLOOM_TRIANGLE_STRIP_PIPELINE);
        event.registerPipeline(BLOOM_QUADS_PIPELINE);
    }

    public static RenderType lightRing() {
        return LIGHT_RING;
    }

    /** Colored triangle strips drawn with the bloom render state; for bloom effects only. */
    public static RenderType bloomTriangleStrip() {
        return BLOOM_TRIANGLE_STRIP;
    }

    /** Colored quads drawn with the bloom render state; for bloom effects only. */
    public static RenderType bloomQuads() {
        return BLOOM_QUADS;
    }

    public static RenderType assemblyLine() {
        return ASSEMBLY_LINE;
    }

    public static RenderType getMonitor() {
        return MONITOR;
    }
}
