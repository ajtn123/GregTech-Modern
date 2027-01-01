package com.gregtechceu.gtceu.client.model.ctm;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Pass dynamic machine faces to the pack renderer. Fusion handles standard block models directly. */
@UtilityClass
public class ConnectedTextures {

    @FunctionalInterface
    public interface Renderer {
        void render(BlockAndTintGetter level, BlockPos pos, BlockState state, BakedQuad face, List<BakedQuad> output);
    }

    private static Predicate<TextureAtlasSprite> handles;
    private static Renderer renderer;

    public static void setRenderer(Predicate<TextureAtlasSprite> handles, Renderer renderer) {
        ConnectedTextures.handles = handles;
        ConnectedTextures.renderer = renderer;
    }

    public static List<BakedQuad> connect(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                          List<BakedQuad> quads) {
        if (renderer == null || quads.isEmpty()) return quads;
        List<BakedQuad> connected = null;
        int index = 0;
        for (BakedQuad quad : quads) {
            if (handles.test(quad.materialInfo().sprite())) {
                if (connected == null) {
                    connected = new ArrayList<>(quads.size());
                    connected.addAll(quads.subList(0, index));
                }
                renderer.render(level, pos, state, quad, connected);
            } else if (connected != null) {
                connected.add(quad);
            }
            index++;
        }
        return connected == null ? quads : connected;
    }
}
