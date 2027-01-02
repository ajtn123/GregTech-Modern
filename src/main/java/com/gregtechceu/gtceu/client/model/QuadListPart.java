package com.gregtechceu.gtceu.client.model;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;

import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A model part made of quads collected for one block; side {@code null} holds the unculled quads.
 */
public record QuadListPart(Map<Direction, List<BakedQuad>> culled, List<BakedQuad> unculled,
                           boolean useAmbientOcclusion, Material.Baked particleMaterial)
        implements BlockStateModelPart {

    public static QuadListPart collect(GTBakedModel model, QuadSource source, Material.Baked particleMaterial) {
        Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
        for (Direction side : Direction.values()) {
            List<BakedQuad> quads = source.getQuads(side);
            if (!quads.isEmpty()) culled.put(side, quads);
        }
        return new QuadListPart(culled, source.getQuads(null), model.useAmbientOcclusion(), particleMaterial);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable Direction direction) {
        return direction == null ? unculled : culled.getOrDefault(direction, List.of());
    }

    @Override
    public TriState ambientOcclusion() {
        return useAmbientOcclusion ? TriState.DEFAULT : TriState.FALSE;
    }

    /** @deprecated Required by BlockStateModelPart. Use ambientOcclusion() instead. */
    @Override
    @Deprecated
    public boolean useAmbientOcclusion() {
        return useAmbientOcclusion;
    }

    @Override
    public int materialFlags() {
        int flags = 0;
        for (BakedQuad quad : unculled) flags |= quad.materialInfo().flags();
        for (List<BakedQuad> quads : culled.values()) {
            for (BakedQuad quad : quads) flags |= quad.materialInfo().flags();
        }
        return flags;
    }

    @FunctionalInterface
    public interface QuadSource {

        List<BakedQuad> getQuads(@Nullable Direction side);
    }
}
