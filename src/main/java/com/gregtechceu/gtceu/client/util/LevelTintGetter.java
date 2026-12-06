package com.gregtechceu.gtceu.client.util;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import org.jetbrains.annotations.Nullable;

/**
 * A level as a {@link BlockAndTintGetter}. In 26.1 only the client level is one; other levels, such as ModularUI's
 * preview level, are adapted here, with biome tints and the default cardinal lighting.
 */
@OnlyIn(Dist.CLIENT)
public final class LevelTintGetter implements BlockAndTintGetter {

    private final Level level;

    private LevelTintGetter(Level level) {
        this.level = level;
    }

    /**
     * @return the level itself if it is a tint getter, otherwise an adapter for it
     */
    public static BlockAndTintGetter of(Level level) {
        return level instanceof BlockAndTintGetter getter ? getter : new LevelTintGetter(level);
    }

    @Override
    public CardinalLighting cardinalLighting() {
        return CardinalLighting.DEFAULT;
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver color) {
        return color.getColor(level.getBiome(pos).value(), pos.getX(), pos.getZ());
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return level.getLightEngine();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return level.getBlockEntity(pos);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return level.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return level.getFluidState(pos);
    }

    @Override
    public int getHeight() {
        return level.getHeight();
    }

    @Override
    public int getMinY() {
        return level.getMinY();
    }
}
