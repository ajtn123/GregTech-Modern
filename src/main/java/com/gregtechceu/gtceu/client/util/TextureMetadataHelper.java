package com.gregtechceu.gtceu.client.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.model.ctm.GTTextureMetadata;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.TriState;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;

@UtilityClass
public class TextureMetadataHelper {

    private static final Map<Identifier, Optional<GTTextureMetadata>> metadataCache = new ConcurrentHashMap<>();

    public static Optional<GTTextureMetadata> getMetadata(Identifier res) {
        return metadataCache.computeIfAbsent(res, loc -> {
            try {
                return Minecraft.getInstance().getResourceManager().getResource(res)
                        .flatMap(GTTextureMetadata::getForResourceUnsafe);
            } catch (Exception e) {
                // the real exception that's caught should always be an IOException,
                // but @SneakyThrows hides that from us so we catch all exceptions instead.
                GTCEu.LOGGER.error("Error loading metadata for location {}", res, e);

                return Optional.empty();
            }
        });
    }

    public static Optional<GTTextureMetadata> getMetadata(TextureAtlasSprite sprite) {
        return getMetadata(spriteToAbsolute(sprite.contents().name()));
    }

    public static Optional<GTTextureMetadata> getMetadata(Material material) {
        return getMetadata(spriteToAbsolute(material.sprite()));
    }

    public static Optional<GTTextureMetadata> getMetadataFromRelativeLocation(Identifier relativeLocation) {
        return getMetadata(spriteToAbsolute(relativeLocation));
    }

    public static Identifier spriteToAbsolute(Identifier sprite) {
        if (!sprite.getPath().startsWith("textures/")) {
            sprite = sprite.withPrefix("textures/");
        }
        if (!sprite.getPath().endsWith(".png")) {
            sprite = sprite.withSuffix(".png");
        }
        return sprite;
    }

    public static boolean hasBloom(BakedQuad quad, int[] ambientPackedLights) {
        return hasBloom(quad.materialInfo().sprite(), () -> isEmissive(quad, ambientPackedLights));
    }

    /**
     * @param sprite   the sprite of a face
     * @param emissive whether the face emits more light than its surroundings give it
     * @return whether the face has bloom: its texture metadata says so, or it is emissive and emissive textures have
     *         bloom
     */
    public static boolean hasBloom(@Nullable TextureAtlasSprite sprite, BooleanSupplier emissive) {
        if (sprite != null) {
            var metadata = getMetadata(sprite);
            if (metadata.isPresent()) {
                TriState bloomValue = metadata.get().bloom();
                if (bloomValue == TriState.TRUE) return true;
                // Explicitly disable bloom if it's set to FALSE in the metadata
                else if (bloomValue == TriState.FALSE) return false;

                // fall through to emissivity config check if default
            }
        }

        if (ConfigHolder.INSTANCE.client.bloom.emissiveTexturesHaveBloom) {
            return emissive.getAsBoolean();
        }

        return false;
    }

    /**
     * @return whether any of the four packed lights is brighter, in block or sky light, than the ambient light of the
     *         same vertex
     */
    public static boolean isBrighterThanAmbient(IntUnaryOperator packedLights, int[] ambientPackedLights) {
        for (int i = 0; i < 4; i++) {
            int light = packedLights.applyAsInt(i);
            int ambientLight = ambientPackedLights[i];
            if (LightCoordsUtil.block(light) > LightCoordsUtil.block(ambientLight) ||
                    LightCoordsUtil.sky(light) > LightCoordsUtil.sky(ambientLight)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return whether the quad emits more light than its surroundings give it; 26.1 quads carry one light emission
     *         value (block and sky light) instead of a lightmap per vertex
     */
    public static boolean isEmissive(BakedQuad quad, int[] ambientPackedLights) {
        int emission = quad.materialInfo().lightEmission();

        for (int i = 0; i < 4; i++) {
            int ambientLight = ambientPackedLights[i];
            if (emission > LightCoordsUtil.block(ambientLight) || emission > LightCoordsUtil.sky(ambientLight)) {
                return true;
            }
        }
        return false;
    }

    static void invalidateCaches() {
        metadataCache.clear();
    }
}
