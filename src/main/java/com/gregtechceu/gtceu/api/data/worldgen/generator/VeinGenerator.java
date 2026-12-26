package com.gregtechceu.gtceu.api.data.worldgen.generator;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreBlockPlacer;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.latvian.mods.rhino.util.HideFromJS;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.ObjectIntPair;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public abstract class VeinGenerator {

    public static final Codec<VeinGenerator> DIRECT_CODEC = GTRegistries.VEIN_GENERATORS.byNameCodec()
            .dispatch(VeinGenerator::type, VeinGeneratorType::codec);

    public VeinGenerator() {}

    /**
     * @return List of [block|material, chance]
     */
    public abstract List<VeinEntry> getAllEntries();

    /** A composite profile may choose one subrange deterministically from the world seed and center X/Z. */
    public HeightRangePlacement heightRange(GTOreDefinition entry, long seed, BlockPos center) {
        return entry.heightRange();
    }

    public List<BlockState> getAllBlocks() {
        return getAllEntries().stream()
                .map(VeinEntry::mapToBlockState)
                .toList();
    }

    public List<Material> getAllMaterials() {
        return getAllEntries().stream()
                .sorted((a, b) -> Integer.compare(b.chance, a.chance))
                .map(VeinEntry::mapToMaterial)
                .filter(Objects::nonNull)
                .toList();
    }

    public IntList getAllChances() {
        return IntArrayList.toList(getAllEntries().stream().mapToInt(VeinEntry::chance));
    }

    public List<ObjectIntPair<Material>> getValidMaterialsChances() {
        return getAllEntries().stream()
                .map(entry -> ObjectIntPair.of(entry.mapToMaterial(), entry.chance))
                .filter(pair -> pair.first() != null)
                .toList();
    }

    /**
     * Generate a map of all ore placers (by block position), for each block in this ore vein.
     *
     * <p>
     * Note that, if in any way possible, this is NOT supposed to directly place any of the vein's blocks, as their
     * respective ore placers are invoked at a later time, when the chunk containing them is actually generated.
     */
    @HideFromJS
    public abstract Map<BlockPos, OreBlockPlacer> generate(WorldGenLevel level, RandomSource random,
                                                           GTOreDefinition entry, BlockPos origin);

    /**
     * The horizontal size that chunks use to decide how far away to look for this vein.
     * Every chunk in every dimension searches as far as the largest vein, so a size beyond the real extent slows all terrain.
     */
    @HideFromJS
    public int getSearchSize(IntProvider clusterSize) {
        return (clusterSize.minInclusive() + clusterSize.maxInclusive()) / 2;
    }

    @HideFromJS
    public abstract VeinGenerator build();

    public abstract VeinGenerator copy();

    public abstract VeinGeneratorType<?> type();

    public record VeinEntry(Either<BlockState, Material> vein, int chance) {

        public static VeinEntry ofBlock(BlockState state, int chance) {
            return new VeinEntry(Either.left(state), chance);
        }

        public static VeinEntry ofMaterial(Material mat, int chance) {
            return new VeinEntry(Either.right(mat), chance);
        }

        public <T> T map(Function<BlockState, T> left, Function<Material, T> right) {
            return vein.map(left, right);
        }

        public BlockState mapToBlockState() {
            return vein.map(Function.identity(), material ->
                    Objects.requireNonNullElse(ChemicalHelper.getRepresentativeOre(material), Blocks.AIR)
                            .defaultBlockState());
        }

        public @Nullable Material mapToMaterial() {
            return vein.map(state -> ChemicalHelper.getMaterialStack(state.getBlock()).isEmpty() ? null :
                    ChemicalHelper.getMaterialStack(state.getBlock()).material(), Function.identity());
        }
    }

    public static Stream<Either<BlockState, Material>> mapTarget(Either<List<OreConfiguration.TargetBlockState>, Material> target) {
        return target.map(tbs -> tbs.stream().map(state -> Either.left(state.state)),
                mat -> Stream.of(Either.right(mat)));
    }

    public static Stream<VeinEntry> mapTarget(Either<List<OreConfiguration.TargetBlockState>, Material> target,
                                              int weight) {
        return mapTarget(target).map(entry -> new VeinEntry(entry, weight));
    }

    public record VeinGeneratorType<T extends VeinGenerator>(MapCodec<T> codec, Supplier<T> defaultInstance) {}
}
