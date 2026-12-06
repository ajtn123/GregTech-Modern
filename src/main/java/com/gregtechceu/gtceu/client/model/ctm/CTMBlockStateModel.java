package com.gregtechceu.gtceu.client.model.ctm;

import com.gregtechceu.gtceu.client.model.QuadListPart;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Wraps a block state model whose textures connect (GT's CTM texture metadata), replacing the culled faces of its
 * parts with connected quads for the block's neighbours.
 */
public class CTMBlockStateModel extends DelegateBlockStateModel {

    public CTMBlockStateModel(BlockStateModel parent) {
        super(parent);
    }

    public BlockStateModel getParent() {
        return this.delegate;
    }

    @Override
    public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                              RandomSource random) {
        // the geometry depends on the neighbours
        return null;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
                             List<BlockStateModelPart> parts) {
        List<BlockStateModelPart> parentParts = new ArrayList<>();
        super.collectParts(level, pos, state, random, parentParts);

        TextureConnections connections = TextureConnections.getInstance();
        for (BlockStateModelPart part : parentParts) {
            Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
            for (Direction side : Direction.values()) {
                var quads = part.getQuads(side);
                if (quads.isEmpty()) continue;
                connections.fillSubmapCache(level, pos, state, side);
                culled.put(side, CTMMeshBuilder.buildCTMQuads(connections, quads, side));
            }
            parts.add(new QuadListPart(culled, part.getQuads(null), part.useAmbientOcclusion(),
                    part.particleMaterial()));
        }
    }
}
