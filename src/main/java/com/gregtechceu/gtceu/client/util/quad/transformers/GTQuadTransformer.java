package com.gregtechceu.gtceu.client.util.quad.transformers;

import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.neoforged.neoforge.client.model.quad.MutableQuad;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Transforms a quad into a new one. 26.1 quads are immutable records, so this replaces NeoForge's in-place
 * {@code IQuadTransformer}. Transformers keep GT's quad metadata (texture key and face layer).
 */
@FunctionalInterface
public interface GTQuadTransformer {

    GTQuadTransformer IDENTITY = quad -> quad;

    BakedQuad apply(BakedQuad quad);

    default GTQuadTransformer andThen(GTQuadTransformer after) {
        if (this == IDENTITY) return after;
        if (after == IDENTITY) return this;
        return quad -> after.apply(this.apply(quad));
    }

    default List<BakedQuad> applyAll(List<BakedQuad> quads) {
        if (this == IDENTITY) return quads;
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            result.add(apply(quad));
        }
        return result;
    }

    /**
     * @return a transformer that edits a mutable copy of each quad
     */
    static GTQuadTransformer mutating(Consumer<MutableQuad> edit) {
        return quad -> {
            MutableQuad mutable = new MutableQuad().setFrom(quad);
            edit.accept(mutable);
            return GTQuadTransformers.copyMetadata(quad, mutable.toBakedQuad());
        };
    }
}
