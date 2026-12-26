package com.gregtechceu.gtceu.api.data.worldgen.generator.veins;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.generator.VeinGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreBlockPlacer;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreVeinUtil;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.worldgen.GTVeinGenerators;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.WeightedEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration.TargetBlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Accessors(fluent = true, chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class DikeVeinGenerator extends VeinGenerator {

    public static final MapCodec<DikeVeinGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.list(DikeBlockDefinition.CODEC).fieldOf("blocks").forGetter(it -> it.blocks),
            Codec.INT.fieldOf("min_y").forGetter(it -> it.minYLevel),
            Codec.INT.fieldOf("max_y").forGetter(it -> it.maxYLevel)).apply(instance, DikeVeinGenerator::new));

    public List<DikeBlockDefinition> blocks;
    @Setter
    public int minYLevel;
    @Setter
    public int maxYLevel;

    @Override
    public List<VeinEntry> getAllEntries() {
        List<VeinEntry> entries = new ArrayList<>(this.blocks.size());
        for (var def : this.blocks) {
            VeinGenerator.mapTarget(def.block, def.weight).forEach(entries::add);
        }
        return entries;
    }

    @Override
    public Map<BlockPos, OreBlockPlacer> generate(WorldGenLevel level, RandomSource random, GTOreDefinition entry,
                                                  BlockPos origin) {
        Map<BlockPos, OreBlockPlacer> generatedBlocks = new Object2ObjectOpenHashMap<>();

        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(level.getSeed()));
        NormalNoise normalNoise = NormalNoise.create(worldgenRandom, -2, 4.0D);

        float density = entry.density();
        int size = entry.clusterSize().sample(random);

        int radius = Mth.ceil(size / 2f);
        int reach = Math.min(radius, getReach(radius));

        int yTop = maxYLevel;
        int yBottom = minYLevel;

        BlockPos basePos = horizontalCenter(level, origin);

        for (int dY = yBottom; dY <= yTop; dY++) {
            for (int dX = -reach; dX <= reach; dX++) {
                for (int dZ = -reach; dZ <= reach; dZ++) {
                    float dist = (dX * dX) + (dZ * dZ);
                    if (dist > radius * 2) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(basePos.getX() + dX, dY, basePos.getZ() + dZ);
                    if (normalNoise.getValue(dX, dY, dZ) >= 0.5 && random.nextFloat() <= density) {
                        final var randomSeed = random.nextLong(); // Fully deterministic regardless of chunk order

                        generatedBlocks.put(pos,
                                (access, section) -> placeBlock(access, section, randomSeed, pos, entry));
                    }
                }
            }
        }

        return generatedBlocks;
    }

    /** Override to use the prospecting center itself instead of a random column in its chunk. */
    protected BlockPos horizontalCenter(WorldGenLevel level, BlockPos origin) {
        ChunkPos chunk = ChunkPos.containing(origin);
        return new BlockPos(chunk.getMinBlockX() + level.getRandom().nextInt(16), origin.getY(),
                chunk.getMinBlockZ() + level.getRandom().nextInt(16));
    }

    /** A dike's radius bounds the squared distance from its center, so it is much narrower than its cluster size. */
    private static int getReach(int radius) {
        return Mth.ceil(Math.sqrt(radius * 2.0));
    }

    @Override
    public int getSearchSize(IntProvider clusterSize) {
        return 2 * getReach(Mth.ceil(clusterSize.maxInclusive() / 2f));
    }

    /** Dikes can restrict a broad layer to the rocks declared for their own material bands. */
    protected @Nullable TagPrefix oreHost(BlockState state) {
        return ChemicalHelper.getOrePrefix(state).orElse(null);
    }

    private void placeBlock(
                            BulkSectionAccess level, LevelChunkSection section, long randomSeed, BlockPos pos,
                            GTOreDefinition entry) {
        var rand = new XoroshiroRandomSource(randomSeed);
        DikeBlockDefinition blockDefinition = GTUtil.getRandomItem(rand, blocks);
        BlockState current = level.getBlockState(pos);

        int x = SectionPos.sectionRelative(pos.getX());
        int y = SectionPos.sectionRelative(pos.getY());
        int z = SectionPos.sectionRelative(pos.getZ());

        if (pos.getY() >= blockDefinition.minY() && pos.getY() <= blockDefinition.maxY()) {
            blockDefinition.block.ifLeft(blockStates -> {
                for (TargetBlockState targetState : blockStates) {
                    if (!OreVeinUtil.canPlaceOre(current, level::getBlockState, rand, entry, targetState,
                            pos.mutable()))
                        continue;
                    if (targetState.state.isAir())
                        continue;
                    section.setBlockState(x, y, z, targetState.state, false);
                    break;
                }
            }).ifRight(material -> {
                if (!OreVeinUtil.canPlaceOre(current, level::getBlockState, rand, entry, pos.mutable()))
                    return;
                var prefix = oreHost(current);
                if (prefix == null) return;
                Block toPlace = ChemicalHelper.getBlock(prefix, material);
                if (toPlace == null || toPlace.defaultBlockState().isAir())
                    return;
                section.setBlockState(x, y, z, toPlace.defaultBlockState(), false);
            });
        }
    }

    @Override
    public VeinGenerator build() {
        return this;
    }

    @Override
    public VeinGenerator copy() {
        return new DikeVeinGenerator(new ArrayList<>(blocks), minYLevel, maxYLevel);
    }

    @Override
    public VeinGeneratorType<?> type() {
        return GTVeinGenerators.DIKE.value();
    }

    public DikeVeinGenerator withBlock(Material block, int weight, int minY, int maxY) {
        return this.withBlock(new DikeBlockDefinition(block, weight, minY, maxY));
    }

    public DikeVeinGenerator withBlock(BlockState blockState, int weight, int minY, int maxY) {
        TargetBlockState target = OreConfiguration.target(AlwaysTrueTest.INSTANCE, blockState);
        return this.withBlock(new DikeBlockDefinition(List.of(target), weight, minY, maxY));
    }

    public DikeVeinGenerator withBlock(DikeBlockDefinition block) {
        if (this.blocks == null) this.blocks = new ArrayList<>();
        this.blocks.add(block);
        return this;
    }

    public record DikeBlockDefinition(Either<List<TargetBlockState>, Material> block, int weight, int minY, int maxY)
            implements WeightedEntry {

        // spotless:off
        public static final Codec<DikeBlockDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.either(TargetBlockState.CODEC.listOf(), GTRegistries.MATERIALS.byNameCodec()).fieldOf("block").forGetter(x -> x.block),
                        Codec.INT.fieldOf("weight").forGetter(x -> x.weight),
                        Codec.INT.fieldOf("min_y").orElse(320).forGetter(x -> x.minY),
                        Codec.INT.fieldOf("max_y").orElse(-64).forGetter(x -> x.maxY))
                .apply(instance, DikeBlockDefinition::new));

        // spotless:on
        public DikeBlockDefinition(Material block, int weight, int minY, int maxY) {
            this(Either.right(block), weight, minY, maxY);
        }

        public DikeBlockDefinition(Holder<Material> block, int weight, int minY, int maxY) {
            this(Either.right(block.value()), weight, minY, maxY);
        }

        public DikeBlockDefinition(List<TargetBlockState> block, int weight, int minY, int maxY) {
            this(Either.left(block), weight, minY, maxY);
        }
    }
}
