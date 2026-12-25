package com.gregtechceu.gtceu.client.bloom;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.core.config.GTEarlyConfig;

import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Whether bloom is on, and the post chain that draws it.
 * <p>
 * Bloom is off with OptiFine, while an Iris shader pack is in use, when the bloom type is {@link BloomType#DISABLED}
 * and when its post chain failed to load.
 */
@UtilityClass
public class BloomShaderManager {

    // checked from the first client tick on, once the mods (and Iris's API) are set up
    private static volatile boolean shaderPackActive = GTEarlyConfig.OPTIFINE_PRESENT;
    private static volatile boolean loadFailed = false;
    private static @Nullable BloomPostChain chain;

    public static boolean isBloomAvailable() {
        return !shaderPackActive;
    }

    /** Whether a shader pack owns the effect passes, independent of the user's bloom setting. */
    public static boolean isShaderPackActive() {
        return shaderPackActive;
    }

    /** @return whether bloom is drawn. Safe to call from chunk compile threads. */
    public static boolean isBloomActive() {
        return isBloomAvailable() && !loadFailed && ConfigHolder.INSTANCE.client.bloom.type != BloomType.DISABLED;
    }

    /** Registers the pipelines of the bloom post passes. */
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        BloomPostChain.registerPipelines(event);
    }

    /** @return the pipelines of the bloom post passes */
    public static List<RenderPipeline> postPipelines() {
        return BloomPostChain.PIPELINES;
    }

    /** Checks again whether a shader pack has been turned on or off. */
    static void updateAvailability() {
        shaderPackActive = GTEarlyConfig.OPTIFINE_PRESENT ||
                (GTCEu.Mods.isIrisOculusLoaded() && IrisCallWrapper.isShaderActive());
    }

    /**
     * @return the post chain of the configured bloom type, created or recreated as needed and sized to the main
     *         target, or {@code null} if bloom is off. Render thread only.
     */
    static @Nullable BloomPostChain chain(RenderTarget main) {
        BloomType type = ConfigHolder.INSTANCE.client.bloom.type;
        if (chain != null && chain.type != type) {
            // the type changed: a failed type may load now
            closeChain();
            loadFailed = false;
        }
        if (!isBloomActive()) {
            closeChain();
            return null;
        }
        if (chain == null) {
            try {
                chain = new BloomPostChain(type, main);
            } catch (Exception e) {
                GTCEu.LOGGER.error("Failed to load the {} bloom post chain", type, e);
                loadFailed = true;
                return null;
            }
        }
        chain.resizeTo(main);
        return chain;
    }

    /** @return the target the bloom geometry is drawn into, or {@code null} if bloom is off */
    static @Nullable TextureTarget bloomTarget() {
        return chain != null ? chain.finalTarget() : null;
    }

    private static void closeChain() {
        if (chain != null) {
            chain.close();
            chain = null;
        }
    }

    /** Asks Iris through its API, by reflection: GT does not compile against Iris. */
    private static final class IrisCallWrapper {

        private static @Nullable Method getInstance;
        private static @Nullable Method isShaderPackInUse;
        private static boolean failed;

        private static boolean isShaderActive() {
            if (failed) return false;
            try {
                if (getInstance == null || isShaderPackInUse == null) {
                    Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    getInstance = api.getMethod("getInstance");
                    isShaderPackInUse = api.getMethod("isShaderPackInUse");
                }
                return (boolean) isShaderPackInUse.invoke(getInstance.invoke(null));
            } catch (ReflectiveOperationException | LinkageError e) {
                GTCEu.LOGGER.warn("Could not ask Iris whether a shader pack is in use; assuming none", e);
                failed = true;
                return false;
            }
        }
    }
}
