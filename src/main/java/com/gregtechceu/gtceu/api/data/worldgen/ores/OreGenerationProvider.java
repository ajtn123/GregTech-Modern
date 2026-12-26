// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.data.worldgen.ores;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.addon.AddonFinder;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.IWorldGenLayer;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGeneratorUtils;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGeneratorUtils.WeightedVein;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.block.SurfaceRockBlock;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * A GT addon may extend this class to own natural ores. GregTech still owns the registrars, the vein
 * registry, chunk clipping, indicators and prospecting metadata. With no provider the defaults apply.
 */
public class OreGenerationProvider {

    private static volatile OreGenerationProvider active = new OreGenerationProvider();

    /** Observe successful worldgen placements and add chunk-local deposits outside the normal vein grid. */
    public interface ChunkOres {

        void placed(BlockPos pos, BlockState state);

        void finish(BulkSectionAccess access);
    }

    public @Nullable ChunkOres beginChunk(WorldGenLevel level, ChunkGenerator generator, ChunkAccess chunk) {
        return null;
    }

    public static OreGenerationProvider get() {
        return active;
    }

    /** Discover at block registration, after post-material events. Never scan mods during vanilla bootstrap. */
    @ApiStatus.Internal
    public static void discover() {
        String owner = null;
        OreGenerationProvider selected = null;
        for (var entry : AddonFinder.getAddons().entrySet()) {
            if (!(entry.getValue() instanceof OreGenerationProvider provider)) continue;
            if (owner != null) {
                throw new IllegalStateException("Multiple ore generation providers: " + owner + " and " + entry.getKey());
            }
            owner = entry.getKey();
            selected = provider;
        }
        if (selected != null) {
            selected.prepare();
            active = selected;
            GTCEu.LOGGER.info("Using ore generation provider from {}", owner);
        }
    }

    /** Resolve material rules here. Block and item suppliers can still be unbound. */
    protected void prepare() {}

    public record OreFactories(TagPrefix.BlockConstructor block, TagPrefix.BlockItemConstructor item) {

        public OreFactories {
            Objects.requireNonNull(block);
            Objects.requireNonNull(item);
        }
    }

    /** Called for each ore material and host. Return null to omit a pair. */
    public @Nullable OreFactories ore(TagPrefix host, Material material) {
        return host.isIgnored(material) ? null : new OreFactories(host.blockConstructor(), host.blockItemConstructor());
    }

    /** Called once per ore material. Return null to omit the indicator. */
    public @Nullable Function<Block.Properties, SurfaceRockBlock> indicator(Material material) {
        return properties -> new SurfaceRockBlock(properties, material);
    }

    /** Exact registered host states always take priority. */
    public Optional<TagPrefix> extraHost(BlockState state) {
        return Optional.empty();
    }

    /**
     * Each holder is consumed immediately to roll its center with the same random source. Keep the
     * stream sequential and lazy to preserve the draw order of existing worlds.
     */
    public Stream<Holder<GTOreDefinition>> selectVeins(List<IWorldGenLayer> layers, List<WeightedVein> candidates,
                                                       RandomSource random) {
        return layers.stream().map(layer -> GTUtil.getRandomItem(random, candidates.stream()
                .filter(vein -> vein.vein().value().layer().equals(layer)).toList()))
                .filter(Objects::nonNull)
                .map(WeightedVein::vein);
    }

    public record Selection(Holder<GTOreDefinition> vein, BlockPos center, RandomSource heightRandom) {}

    /** A provider may sample biomes at each pool's final X/Z before drawing. The default retains GT's layer offsets. */
    public Stream<Selection> selectPlacements(WorldGenLevel level, ChunkPos chunk, BlockPos center,
                                               List<IWorldGenLayer> layers, RandomSource random) {
        var candidates = WorldGeneratorUtils.getCachedBiomeVeins(level.getLevel(),
                () -> level.getUncachedNoiseBiome(QuartPos.fromBlock(center.getX()), QuartPos.fromBlock(center.getY()),
                        QuartPos.fromBlock(center.getZ())));
        var registry = level.registryAccess().lookupOrThrow(GTRegistries.Keys.WORLD_GEN_LAYER);
        return selectVeins(layers, candidates, random).map(vein -> {
            var seed = registry.getKey(vein.value().layer()).hashCode();
            var layerRandom = new XoroshiroRandomSource(random.nextLong() ^ (long) seed);
            var origin = OreVeinUtil.getVeinCenter(chunk, layerRandom).orElse(center);
            return new Selection(vein, origin, layerRandom);
        });
    }

    /** Concrete hosts used by this deposit, for recipe lookup and supply reports. */
    public Stream<Block> oreBlocks(GTOreDefinition vein, Material material) {
        return TagPrefix.ORES.keySet().stream().map(prefix -> ChemicalHelper.getBlock(prefix, material))
                .filter(Objects::nonNull);
    }

    public List<Component> veinHints(GTOreDefinition vein) {
        return List.of();
    }

    /** Providers supplying a complete catalog can opt out of the standalone ore vein pack. */
    public boolean suppliesDefaultVeins() {
        return false;
    }

    /** True only when the provider implements the removeVanillaOreGen setting at feature level. */
    public boolean managesVanillaFeatures() {
        return false;
    }
}
