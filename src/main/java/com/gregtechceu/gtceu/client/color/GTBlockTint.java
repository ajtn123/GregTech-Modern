package com.gregtechceu.gtceu.client.color;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A block's tint, by the tint index of its model's quads, as an ARGB color or {@code -1} for none. The level and
 * position are null outside the world, such as for a block's item or a particle without a position.
 */
@FunctionalInterface
public interface GTBlockTint {

    /** How many tint indices a block's tint covers: GT models use indices up to 9. */
    int TINT_LAYERS = 10;

    int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex);

    /**
     * The tint as 26.1 block tint sources, one per tint index.
     */
    default List<BlockTintSource> toSources() {
        List<BlockTintSource> sources = new ArrayList<>(TINT_LAYERS);
        for (int i = 0; i < TINT_LAYERS; i++) {
            final int index = i;
            sources.add(new BlockTintSource() {

                @Override
                public int color(BlockState state) {
                    return GTItemTints.opaqueIfRGB(getColor(state, null, null, index));
                }

                @Override
                public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                    return GTItemTints.opaqueIfRGB(getColor(state, level, pos, index));
                }
            });
        }
        return sources;
    }
}
