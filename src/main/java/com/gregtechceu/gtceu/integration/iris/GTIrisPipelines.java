package com.gregtechceu.gtceu.integration.iris;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.bloom.BloomShaderManager;
import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.ApiStatus;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Tells Iris which of its programs draws each of GT's render pipelines while a shader pack is in use.
 * <p>
 * Before 26.1 Iris chose by shader: GT's position-color render types were drawn with its basic program. Iris for 26.1
 * needs every pipeline assigned through its API, and logs an error for each one that is not. GT does not compile
 * against Iris, so the API is called by reflection.
 */
@ApiStatus.Internal
@UtilityClass
public class GTIrisPipelines {

    /** Assigns GT's pipelines, if Iris is loaded. Call once the mods are set up. */
    public static void assign() {
        if (!GTCEu.Mods.isIrisOculusLoaded()) return;

        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            @SuppressWarnings({ "unchecked", "rawtypes" })
            Class<? extends Enum> program = (Class<? extends Enum>) Class
                    .forName("net.irisshaders.iris.api.v0.IrisProgram");
            Object instance = api.getMethod("getInstance").invoke(null);
            Method assignPipeline = api.getMethod("assignPipeline", RenderPipeline.class, program);

            // the fusion ring is also drawn while a shader pack is in use
            assign(assignPipeline, instance, program, "BASIC", List.of(GTRenderTypes.LIGHT_RING_PIPELINE,
                    GTRenderTypes.BLOOM_TRIANGLE_STRIP_PIPELINE, GTRenderTypes.BLOOM_QUADS_PIPELINE));
            assign(assignPipeline, instance, program, "TERRAIN_CUTOUT",
                    List.of(GTRenderTypes.BLOOM_BLOCK_PIPELINE, GTRenderTypes.BLOOM_BLOCK_SODIUM_PIPELINE));
            // bloom is off while a shader pack is in use, so these are never drawn by Iris
            assign(assignPipeline, instance, program, "BASIC", BloomShaderManager.postPipelines());
        } catch (ReflectiveOperationException | LinkageError e) {
            GTCEu.LOGGER.warn("Could not assign GT's render pipelines to Iris programs", e);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void assign(Method assignPipeline, Object api, Class<? extends Enum> program, String name,
                               List<RenderPipeline> pipelines) throws ReflectiveOperationException {
        Object irisProgram = Enum.valueOf(program, name);
        for (RenderPipeline pipeline : pipelines) {
            assignPipeline.invoke(api, pipeline, irisProgram);
        }
    }
}
