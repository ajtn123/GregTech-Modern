package com.gregtechceu.gtceu.api.data.worldgen;

import com.gregtechceu.gtceu.api.data.worldgen.generator.veins.NoopVeinGenerator;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.utils.WeightedEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class WorldGeneratorUtils {

    public static final RuleTest END_ORE_REPLACEABLES = new TagMatchTest(CustomTags.ENDSTONE_ORE_REPLACEABLES);

    private static final Map<ServerLevel, WorldOreVeinCache> oreVeinCache = Collections.synchronizedMap(new WeakHashMap<>());

    public record WeightedVein(Holder<GTOreDefinition> vein, int weight) implements WeightedEntry {}

    private static class WorldOreVeinCache {

        private final List<Holder<GTOreDefinition>> worldVeins;
        private final Optional<List<WeightedVein>> fixedWeights;
        private final Map<Holder<Biome>, List<WeightedVein>> biomeVeins = new ConcurrentHashMap<>();

        public WorldOreVeinCache(ServerLevel level) {
            this.worldVeins = level.registryAccess().lookupOrThrow(GTRegistries.Keys.ORE_VEIN).listElements()
                    .filter(vein -> !(vein.value().veinGenerator() instanceof NoopVeinGenerator))
                    .filter(entry -> entry.value().dimensionFilter().stream()
                            .anyMatch(dim -> WorldGeneratorUtils.isSameDimension(dim, level.dimension())))
                    .collect(Collectors.toUnmodifiableList());
            var fixed = worldVeins.stream().map(Holder::value)
                    .allMatch(vein -> (vein.biomes() == null || vein.biomes().size() == 0) &&
                            vein.biomeWeightModifier().isEmpty());
            fixedWeights = fixed ? Optional.of(worldVeins.stream()
                    .filter(vein -> vein.value().weight() > 0)
                    .map(vein -> new WeightedVein(vein, vein.value().weight())).toList()) : Optional.empty();
        }

        private List<WeightedVein> getEntry(Holder<Biome> biome) {
            return biomeVeins.computeIfAbsent(biome, key -> worldVeins.stream()
                    .filter(vein -> vein.value().isForBiome(key))
                    .map(vein -> new WeightedVein(vein, vein.value().weightForBiome(key)))
                    .filter(vein -> vein.weight > 0)
                    .toList());
        }
    }

    public static List<WeightedVein> getCachedBiomeVeins(ServerLevel level, Holder<Biome> biome) {
        return getCachedBiomeVeins(level, () -> biome);
    }

    /** Dimensions whose definitions have no biome filters or modifiers need no noise lookup. */
    public static List<WeightedVein> getCachedBiomeVeins(ServerLevel level, Supplier<Holder<Biome>> biome) {
        var cache = oreVeinCache.computeIfAbsent(level, WorldOreVeinCache::new);
        return cache.fixedWeights.orElseGet(() -> cache.getEntry(biome.get()));
    }

    public static boolean isSameDimension(ResourceKey<Level> first, ResourceKey<Level> second) {
        return first == second;
    }

    public static <T> Map<ChunkPos, Map<BlockPos, T>> groupByChunks(Map<BlockPos, T> input) {
        return input.entrySet().stream().collect(Collectors.groupingBy(
                entry -> ChunkPos.containing(entry.getKey()),
                Object2ObjectOpenHashMap::new,
                Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, Object2ObjectOpenHashMap::new)));
    }

    public static Map<ChunkPos, List<BlockPos>> groupByChunks(Collection<BlockPos> positions) {
        return positions.stream().collect(Collectors.groupingBy(ChunkPos::containing));
    }

    public static Collection<ChunkPos> getChunks(Collection<BlockPos> positions) {
        return positions.stream()
                .collect(Collectors.groupingBy(ChunkPos::containing))
                .keySet();
    }

    public static void generateChunks(WorldGenLevel level, ChunkStatus requiredStatus, Collection<ChunkPos> chunks) {
        List<ChunkPos> previouslyUnloadedChunks = new ObjectArrayList<>();
        var chunkSource = level.getChunkSource();

        for (ChunkPos chunkPos : chunks) {
            var chunk = chunkSource.getChunk(chunkPos.x(), chunkPos.z(), false);

            if (chunk == null) {
                previouslyUnloadedChunks.add(chunkPos);
            }

            chunkSource.getChunk(chunkPos.x(), chunkPos.z(), requiredStatus, true);
        }

        if (level instanceof ServerLevel serverLevel) {
            previouslyUnloadedChunks.forEach(chunk -> serverLevel.unload(serverLevel.getChunk(chunk.x(), chunk.z())));
        }
    }

    public static Optional<BlockPos> findBlockPos(BlockPos initialPos, Predicate<BlockPos> predicate,
                                                  Consumer<BlockPos.MutableBlockPos> step, int maxSteps) {
        var currentPos = initialPos.mutable();

        while (maxSteps-- >= 0) {
            step.accept(currentPos);

            if (predicate.test(currentPos))
                return Optional.of(currentPos.immutable());
        }

        return Optional.empty();
    }

    public static void invalidateOreVeinCache() {
        oreVeinCache.clear();
    }
}
