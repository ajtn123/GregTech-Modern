package com.gregtechceu.gtceu.client.bloom;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.jetbrains.annotations.ApiStatus;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * The bloom post-processing chains, {@code bloom_unity} and {@code bloom_unreal} before 26.1.
 * <p>
 * 26.1's post chains differ from the ones GT's chains were written for, so the passes run here, as they ran then:
 * every target is the size of the screen, a pass clears its output to transparent black before drawing, the passes
 * write their output without blending (blending was left off by the bloom geometry's render state), a pass samples
 * all its inputs linearly or all of them nearest, and the down-sampling passes draw nothing. The chain
 * reads the bloom geometry from the {@code final} target and writes its result back into it; the result is then
 * blended onto the main target by its alpha, alpha itself left alone.
 */
@ApiStatus.Internal
final class BloomPostChain implements AutoCloseable {

    static final String FINAL = "final";
    private static final String MAIN = "minecraft:main";

    /** The {@code BloomPass} uniform block of {@code gtceu:bloom_pass.glsl}. */
    private static final int UBO_SIZE = new Std140SizeCalculator()
            .putVec2() // InSize
            .putVec2() // OutSize
            .putVec2() // BlurDir
            .putFloat() // Radius
            .putFloat() // SampleStep
            .putFloat() // BloomStrength
            .putFloat() // BaseBrightness
            .putFloat() // MaxBrightness
            .putFloat() // MinBrightness
            .putFloat() // BloomRadius
            .get();

    private static final RenderPipeline BLIT = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
            .withLocation(GTCEu.id("pipeline/bloom/blit"))
            .withVertexShader("core/screenquad")
            .withFragmentShader("core/blit_screen")
            .withSampler("InSampler")
            .build();
    private static final RenderPipeline BLUR = program("blur");
    private static final RenderPipeline DOWN_SAMPLING = program("down_sampling");
    private static final RenderPipeline UP_SAMPLING = program("up_sampling", "DownTexture");
    private static final RenderPipeline UNITY_COMPOSITE = program("unity_composite", "HighlightSampler",
            "MainSampler");
    private static final RenderPipeline UNREAL_COMPOSITE = program("unreal_composite", "HighlightSampler",
            "BlurTexture1", "BlurTexture2", "BlurTexture3", "BlurTexture4");

    private static RenderPipeline program(String name, String... auxSamplers) {
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                .withLocation(GTCEu.id("pipeline/bloom/" + name))
                .withVertexShader("core/screenquad")
                .withFragmentShader(GTCEu.id("program/" + name))
                .withSampler("DiffuseSampler")
                .withUniform("BloomPass", UniformType.UNIFORM_BUFFER);
        for (String sampler : auxSamplers) {
            builder.withSampler(sampler);
        }
        return builder.build();
    }

    static final List<RenderPipeline> PIPELINES = List.of(BLIT, BLUR, DOWN_SAMPLING, UP_SAMPLING, UNITY_COMPOSITE,
            UNREAL_COMPOSITE);

    static void registerPipelines(RegisterRenderPipelinesEvent event) {
        PIPELINES.forEach(event::registerPipeline);
    }

    private record Aux(String sampler, String target) {}

    private record Pass(RenderPipeline pipeline, String in, String out, boolean linear, List<Aux> aux,
                        float blurDirX, float blurDirY, float radius, float bloomRadius) {

        String inSampler() {
            return pipeline == BLIT ? "InSampler" : "DiffuseSampler";
        }
    }

    private static Pass blit(String in, String out) {
        return new Pass(BLIT, in, out, false, List.of(), 1, 1, 5, 1);
    }

    private static Pass pass(RenderPipeline pipeline, String in, String out, Aux... aux) {
        return new Pass(pipeline, in, out, true, List.of(aux), 1, 1, 5, 1);
    }

    private static Pass blur(String in, String out, float dirX, float dirY, float radius) {
        return new Pass(BLUR, in, out, true, List.of(), dirX, dirY, radius, 1);
    }

    // the passes of assets/gtceu/shaders/post/bloom_unity.json before 26.1
    private static List<Pass> unity() {
        return List.of(
                blit(FINAL, "swap_a2"),
                pass(DOWN_SAMPLING, "swap_a2", "swap_a4"),
                pass(DOWN_SAMPLING, "swap_a4", "swap_1"),
                pass(DOWN_SAMPLING, "swap_1", "swap_2"),
                pass(UP_SAMPLING, "swap_2", "swap_1", new Aux("DownTexture", "swap_a4")),
                pass(UP_SAMPLING, "swap_1", "swap_2", new Aux("DownTexture", "swap_a2")),
                pass(UP_SAMPLING, "swap_2", "swap_1", new Aux("DownTexture", FINAL)),
                // Copy the original buffer to a temporary one so we can output to the actual one in composite
                blit(FINAL, "swap_2"),
                pass(UNITY_COMPOSITE, "swap_1", FINAL,
                        new Aux("HighlightSampler", "swap_2"), new Aux("MainSampler", MAIN)));
    }

    // the passes of assets/gtceu/shaders/post/bloom_unreal.json before 26.1
    private static List<Pass> unreal() {
        return List.of(
                blur(FINAL, "swap_b0", 1, 0, 3),
                blur("swap_b0", "swap_b1", 0, 1, 3),
                blur("swap_b1", "swap_b0", 1, 0, 5),
                blur("swap_b0", "swap_b2", 0, 1, 5),
                blur("swap_b2", "swap_b0", 1, 0, 7),
                blur("swap_b0", "swap_b3", 0, 1, 7),
                blur("swap_b3", "swap_b0", 1, 0, 9),
                blur("swap_b0", "swap_b4", 0, 1, 9),
                // Copy the original buffer to a temporary one so we can output to the actual one in composite
                blit(FINAL, "swap_b0"),
                pass(UNREAL_COMPOSITE, MAIN, FINAL,
                        new Aux("HighlightSampler", "swap_b0"), new Aux("BlurTexture1", "swap_b1"),
                        new Aux("BlurTexture2", "swap_b2"), new Aux("BlurTexture3", "swap_b3"),
                        new Aux("BlurTexture4", "swap_b4")));
    }

    final BloomType type;
    private final List<Pass> passes;
    private final Map<String, TextureTarget> targets = new LinkedHashMap<>();
    private final List<GpuBuffer> uniforms = new ArrayList<>();

    BloomPostChain(BloomType type, RenderTarget main) {
        this.type = type;
        this.passes = switch (type) {
            case UNITY -> unity();
            case UNREAL -> unreal();
            case DISABLED -> throw new IllegalArgumentException("Bloom is disabled");
        };
        for (Pass pass : passes) {
            for (String target : targetsOf(pass)) {
                if (target.equals(MAIN) || targets.containsKey(target)) continue;
                // the bloom geometry is depth tested against a copy of the main depth, in the final target
                boolean depth = target.equals(FINAL);
                targets.put(target, new TextureTarget("GT bloom " + target, main.width, main.height, depth,
                        depth && main.useStencil));
            }
            uniforms.add(RenderSystem.getDevice().createBuffer(() -> "GT bloom pass",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, UBO_SIZE));
        }
    }

    private static List<String> targetsOf(Pass pass) {
        List<String> names = new ArrayList<>();
        names.add(pass.in());
        names.add(pass.out());
        pass.aux().forEach(aux -> names.add(aux.target()));
        return names;
    }

    TextureTarget finalTarget() {
        return targets.get(FINAL);
    }

    /** Resizes the targets to the main target, if they differ. */
    void resizeTo(RenderTarget main) {
        for (TextureTarget target : targets.values()) {
            if (target.width != main.width || target.height != main.height) {
                target.resize(main.width, main.height);
            }
        }
    }

    private GpuTextureView view(String name, RenderTarget main) {
        RenderTarget target = name.equals(MAIN) ? main : targets.get(name);
        return target.getColorTextureView();
    }

    private RenderTarget target(String name, RenderTarget main) {
        return name.equals(MAIN) ? main : targets.get(name);
    }

    /** Runs the passes. They read the bloom geometry from the {@code final} target and write the result into it. */
    void process(RenderTarget main) {
        var config = ConfigHolder.INSTANCE.client.bloom;
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();

        for (int i = 0; i < passes.size(); i++) {
            Pass pass = passes.get(i);
            RenderTarget in = target(pass.in(), main);
            RenderTarget out = target(pass.out(), main);
            GpuBuffer uniform = uniforms.get(i);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                Std140Builder builder = Std140Builder.onStack(stack, UBO_SIZE);
                builder.putVec2(in.width, in.height)
                        .putVec2(out.width, out.height)
                        .putVec2(pass.blurDirX(), pass.blurDirY())
                        .putFloat(pass.radius())
                        .putFloat((float) config.blurSampleStep)
                        .putFloat((float) config.strength)
                        .putFloat((float) config.baseBrightness)
                        .putFloat((float) config.maxBrightness)
                        .putFloat((float) config.minBrightness)
                        .putFloat(pass.bloomRadius());
                encoder.writeToBuffer(uniform.slice(), builder.get());
            }

            var sampler = RenderSystem.getSamplerCache()
                    .getClampToEdge(pass.linear() ? FilterMode.LINEAR : FilterMode.NEAREST);

            encoder.clearColorTexture(out.getColorTexture(), 0);
            if (pass.pipeline() == DOWN_SAMPLING) {
                // Before 26.1 the down_sampling program did not declare the ProjMat uniform, so it was never set and
                // stayed zero: every vertex landed on one point and the pass drew nothing. Its output stayed cleared,
                // and the unity bloom is drawn from the up-sampling passes alone. Kept that way to look the same.
                continue;
            }
            try (RenderPass renderPass = encoder.createRenderPass(() -> "GT bloom " + pass.pipeline().getLocation(),
                    out.getColorTextureView(), OptionalInt.empty())) {
                renderPass.setPipeline(pass.pipeline());
                RenderSystem.bindDefaultUniforms(renderPass);
                if (pass.pipeline() != BLIT) {
                    renderPass.setUniform("BloomPass", uniform);
                }
                renderPass.bindTexture(pass.inSampler(), view(pass.in(), main), sampler);
                for (Aux aux : pass.aux()) {
                    renderPass.bindTexture(aux.sampler(), view(aux.target(), main), sampler);
                }
                renderPass.draw(0, 3);
            }
        }
    }

    @Override
    public void close() {
        targets.values().forEach(RenderTarget::destroyBuffers);
        targets.clear();
        uniforms.forEach(GpuBuffer::close);
        uniforms.clear();
    }
}
