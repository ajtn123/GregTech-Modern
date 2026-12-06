package com.gregtechceu.gtceu.client.model.runtimegen;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.data.model.generator.ConfiguredModel;
import com.gregtechceu.gtceu.data.model.generator.ModelFile;
import com.gregtechceu.gtceu.data.model.generator.VariantBlockStateBuilder;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;

import net.minecraft.client.data.models.model.DelegatedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import org.jspecify.annotations.NullMarked;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@NullMarked
@ParametersAreNonnullByDefault
public class SurfaceRockModelGenerator {

    private static final Set<SurfaceRockModelGenerator> MODELS = new HashSet<>();

    public static void reinitModels() {
        for (SurfaceRockModelGenerator model : MODELS) {
            Identifier blockId = BuiltInRegistries.BLOCK.getKey(model.block);
            Identifier modelId = blockId.withPrefix("block/");

            GTDynamicResourcePack.addBlockModel(blockId, new DelegatedModel(GTCEu.id("block/surface_rock")));
            ModelFile modelFile = new ModelFile.UncheckedModelFile(modelId);
            VariantBlockStateBuilder blockState = new VariantBlockStateBuilder(model.block);
            blockState.forAllStates(state -> new ConfiguredModel[] { switch (state.getValue(BlockStateProperties.FACING)) {
                case DOWN -> new ConfiguredModel(modelFile);
                case UP -> new ConfiguredModel(modelFile, 180, 0, false);
                case NORTH -> new ConfiguredModel(modelFile, 0, 90, false);
                case SOUTH -> new ConfiguredModel(modelFile, 0, 270, false);
                case WEST -> new ConfiguredModel(modelFile, 270, 0, false);
                case EAST -> new ConfiguredModel(modelFile, 90, 0, false);
            } });
            GTDynamicResourcePack.addBlockState(model.block, blockState);
            GTDynamicResourcePack.addItemModel(blockId, new DelegatedModel(modelId));
        }
    }

    private final Block block;

    protected SurfaceRockModelGenerator(Block block) {
        this.block = block;
    }

    public static void add(Block block) {
        MODELS.add(new SurfaceRockModelGenerator(block));
    }
}
