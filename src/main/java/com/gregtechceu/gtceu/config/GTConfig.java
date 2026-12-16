package com.gregtechceu.gtceu.config;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Bind native config values to the fields used by GT machines and addons. */
public final class GTConfig {

    private static final Set<String> OPTION_IDS = new LinkedHashSet<>();
    private static final Map<String, Boolean> FLAGS = new HashMap<>();

    private final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
    private final List<Consumer<Boolean>> updates = new ArrayList<>();
    private final ConfigHolder config = ConfigHolder.INSTANCE;

    public static void register(IEventBus bus, ModContainer container) {
        // Registration loads STARTUP synchronously, before GT decides which tiers to register.
        new GTConfig().startup().register(bus, container, ModConfig.Type.STARTUP, "gtceu.toml");
        new GTConfig().server().register(bus, container, ModConfig.Type.SERVER, "gtceu-server.toml");
        new GTConfig().client().register(bus, container, ModConfig.Type.CLIENT, "gtceu-client.toml");
    }

    public static Set<String> optionIds() {
        return Set.copyOf(OPTION_IDS);
    }

    public static boolean enabled(String path) {
        return FLAGS.getOrDefault(path, false);
    }

    private <T> void bind(ModConfigSpec.ConfigValue<T> option, Consumer<T> setter) {
        OPTION_IDS.addAll(option.getPath());
        String path = String.join(".", option.getPath());
        updates.add(reset -> {
            T value = reset ? option.getDefault() : option.get();
            setter.accept(value);
            if (value instanceof Boolean flag) FLAGS.put(path, flag);
        });
    }

    private void register(IEventBus bus, ModContainer container, ModConfig.Type type, String file) {
        var spec = builder.build();
        bus.addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == spec) updates.forEach(update -> update.accept(false));
        });
        bus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == spec) updates.forEach(update -> update.accept(false));
        });
        bus.addListener((ModConfigEvent.Unloading event) -> {
            if (event.getConfig().getSpec() == spec) updates.forEach(update -> update.accept(true));
        });
        container.registerConfig(type, spec, file);
    }

    private GTConfig startup() {
        bind(builder
                .comment("Whether to generate Flawed and Chipped Gems for materials and recipes involving them.",
                        "Useful for mods like TerraFirmaCraft.", "Default: false")
                .translation("config.gtceu.option.generateLowQualityGems").gameRestart()
                .define("recipes.generateLowQualityGems", config.recipes.generateLowQualityGems),
                value -> config.recipes.generateLowQualityGems = value);
        bind(builder
                .comment("Whether to remove Block/Ingot compression and decompression in the Crafting Table.",
                        "Default: true")
                .translation("config.gtceu.option.disableManualCompression").worldRestart()
                .define("recipes.disableManualCompression", config.recipes.disableManualCompression),
                value -> config.recipes.disableManualCompression = value);
        bind(builder
                .comment("Whether to make crafting recipes for Bricks, Firebricks, Nether Bricks, and Coke Bricks harder.",
                        "Default: false")
                .translation("config.gtceu.option.harderBrickRecipes").worldRestart()
                .define("recipes.harderBrickRecipes", config.recipes.harderBrickRecipes),
                value -> config.recipes.harderBrickRecipes = value);
        bind(builder
                .comment("Whether to nerf Wood crafting to 2 Planks from 1 Log, and 2 Sticks from 2 Planks.",
                        "Default: false")
                .translation("config.gtceu.option.nerfWoodCrafting").worldRestart()
                .define("recipes.nerfWoodCrafting", config.recipes.nerfWoodCrafting),
                value -> config.recipes.nerfWoodCrafting = value);
        bind(builder
                .comment("Whether to make Wood related recipes harder.", "Excludes sticks and planks.",
                        "Default: false")
                .translation("config.gtceu.option.hardWoodRecipes").worldRestart()
                .define("recipes.hardWoodRecipes", config.recipes.hardWoodRecipes),
                value -> config.recipes.hardWoodRecipes = value);
        bind(builder
                .comment("Recipes for Buckets, Cauldrons, Hoppers, and Iron Bars" +
                        " require Iron Plates, Rods, and more.", "Default: true")
                .translation("config.gtceu.option.hardIronRecipes").worldRestart()
                .define("recipes.hardIronRecipes", config.recipes.hardIronRecipes),
                value -> config.recipes.hardIronRecipes = value);
        bind(builder
                .comment("Whether to make Redstone related recipes harder.", "Default: false")
                .translation("config.gtceu.option.hardRedstoneRecipes").worldRestart()
                .define("recipes.hardRedstoneRecipes", config.recipes.hardRedstoneRecipes),
                value -> config.recipes.hardRedstoneRecipes = value);
        bind(builder
                .comment("Whether to make Vanilla Tools and Armor recipes harder.",
                        "Excludes Flint and Steel, and Buckets.", "Default: false")
                .translation("config.gtceu.option.hardToolArmorRecipes").worldRestart()
                .define("recipes.hardToolArmorRecipes", config.recipes.hardToolArmorRecipes),
                value -> config.recipes.hardToolArmorRecipes = value);
        bind(builder
                .comment("Whether to make miscellaneous recipes harder.", "Default: false")
                .translation("config.gtceu.option.hardMiscRecipes").worldRestart()
                .define("recipes.hardMiscRecipes", config.recipes.hardMiscRecipes),
                value -> config.recipes.hardMiscRecipes = value);
        bind(builder
                .comment("Whether to make Glass related recipes harder. Default: true")
                .translation("config.gtceu.option.hardGlassRecipes").worldRestart()
                .define("recipes.hardGlassRecipes", config.recipes.hardGlassRecipes),
                value -> config.recipes.hardGlassRecipes = value);
        bind(builder
                .comment("Whether to nerf the Paper crafting recipe.", "Default: true")
                .translation("config.gtceu.option.nerfPaperCrafting").worldRestart()
                .define("recipes.nerfPaperCrafting", config.recipes.nerfPaperCrafting),
                value -> config.recipes.nerfPaperCrafting = value);
        bind(builder
                .comment("Recipes for items like Iron Doors, Trapdoors, Anvil" +
                        " require Iron Plates, Rods, and more.", "Default: true")
                .translation("config.gtceu.option.hardAdvancedIronRecipes").worldRestart()
                .define("recipes.hardAdvancedIronRecipes", config.recipes.hardAdvancedIronRecipes),
                value -> config.recipes.hardAdvancedIronRecipes = value);
        bind(builder
                .comment("Whether to make coloring blocks like Concrete or Glass harder.", "Default: false")
                .translation("config.gtceu.option.hardDyeRecipes").worldRestart()
                .define("recipes.hardDyeRecipes", config.recipes.hardDyeRecipes),
                value -> config.recipes.hardDyeRecipes = value);
        bind(builder
                .comment("Whether to remove charcoal smelting recipes from the vanilla furnace.",
                        "Default: true")
                .translation("config.gtceu.option.harderCharcoalRecipe").worldRestart()
                .define("recipes.harderCharcoalRecipe", config.recipes.harderCharcoalRecipe),
                value -> config.recipes.harderCharcoalRecipe = value);
        bind(builder
                .comment("Whether to make the Flint and Steel recipe require steel parts.", "Default: true.")
                .translation("config.gtceu.option.flintAndSteelRequireSteel").worldRestart()
                .define("recipes.flintAndSteelRequireSteel", config.recipes.flintAndSteelRequireSteel),
                value -> config.recipes.flintAndSteelRequireSteel = value);
        bind(builder
                .comment("Whether to remove Vanilla Block Recipes from the Crafting Table.", "Default: false")
                .translation("config.gtceu.option.removeVanillaBlockRecipes").worldRestart()
                .define("recipes.removeVanillaBlockRecipes", config.recipes.removeVanillaBlockRecipes),
                value -> config.recipes.removeVanillaBlockRecipes = value);
        bind(builder
                .comment("Whether to remove Vanilla TNT Recipe from the Crafting Table.", "Default: true")
                .translation("config.gtceu.option.removeVanillaTNTRecipe").worldRestart()
                .define("recipes.removeVanillaTNTRecipe", config.recipes.removeVanillaTNTRecipe),
                value -> config.recipes.removeVanillaTNTRecipe = value);
        bind(builder
                .comment("How many Multiblock Casings to make per craft. Either 1, 2, or 3.", "Default: 2")
                .translation("config.gtceu.option.casingsPerCraft").worldRestart()
                .defineInRange("recipes.casingsPerCraft", config.recipes.casingsPerCraft, 1, 3),
                value -> config.recipes.casingsPerCraft = value);
        bind(builder
                .comment("Whether to nerf the output amounts of the first circuit in a set to 1 (from 2) and SoC to 2 (from 4).",
                        "Default: false")
                .translation("config.gtceu.option.harderCircuitRecipes").worldRestart()
                .define("recipes.harderCircuitRecipes", config.recipes.harderCircuitRecipes),
                value -> config.recipes.harderCircuitRecipes = value);
        bind(builder
                .comment("Whether to nerf machine controller recipes.", "Default: false")
                .translation("config.gtceu.option.hardMultiRecipes").worldRestart()
                .define("recipes.hardMultiRecipes", config.recipes.hardMultiRecipes),
                value -> config.recipes.hardMultiRecipes = value);
        bind(builder
                .comment("Whether tools should have enchants or not. Like the flint sword getting fire aspect.",
                        "Default: false")
                .translation("config.gtceu.option.enchantedTools").gameRestart()
                .define("recipes.enchantedTools", config.recipes.enchantedTools),
                value -> config.recipes.enchantedTools = value);
        bind(builder
                .comment("Whether to enable macerator decomposition recycling", "Default: true")
                .translation("config.gtceu.option.enableMaceratorRecycling")
                .define("recipes.enableMaceratorRecycling", config.recipes.enableMaceratorRecycling),
                value -> config.recipes.enableMaceratorRecycling = value);
        bind(builder
                .comment("Percentage yield of macerator decomposition recycling outputs, 1.0 means 100%",
                        "Default: 1.0f")
                .translation("config.gtceu.option.maceratorRecyclingYield")
                .defineInRange("recipes.maceratorRecyclingYield", (double) config.recipes.maceratorRecyclingYield, 0.0f, 1.0f),
                value -> config.recipes.maceratorRecyclingYield = value.floatValue());
        bind(builder
                .comment("Whether to enable arc furnace decomposition recycling", "Default: true")
                .translation("config.gtceu.option.enableArcRecycling")
                .define("recipes.enableArcRecycling", config.recipes.enableArcRecycling),
                value -> config.recipes.enableArcRecycling = value);
        bind(builder
                .comment("Percentage yield of arc furnace decomposition recycling outputs, 1.0 means 100%",
                        "Default: 1.0f")
                .translation("config.gtceu.option.arcRecyclingYield")
                .defineInRange("recipes.arcRecyclingYield", (double) config.recipes.arcRecyclingYield, 0.0f, 1.0f),
                value -> config.recipes.arcRecyclingYield = value.floatValue());
        bind(builder
                .comment("Whether to enable extractor decomposition recycling", "Default: true")
                .translation("config.gtceu.option.enableExtractorRecycling")
                .define("recipes.enableExtractorRecycling", config.recipes.enableExtractorRecycling),
                value -> config.recipes.enableExtractorRecycling = value);
        bind(builder
                .comment("Percentage yield of extractor decomposition recycling outputs, 1.0 means 100%",
                        "Default: 1.0f")
                .translation("config.gtceu.option.extractorRecyclingYield")
                .defineInRange("recipes.extractorRecyclingYield", (double) config.recipes.extractorRecyclingYield, 0.0f, 1.0f),
                value -> config.recipes.extractorRecyclingYield = value.floatValue());
        bind(builder
                .comment("Whether to hide facades of all blocks in JEI and creative search menu.",
                        "Default: true")
                .translation("config.gtceu.option.hideFacadesInRecipeViewer")
                .define("compat.hideFacadesInRecipeViewer", config.compat.hideFacadesInRecipeViewer),
                value -> config.compat.hideFacadesInRecipeViewer = value);
        bind(builder
                .comment("Whether to hide filled cells in JEI and creative search menu.", "Default: true")
                .translation("config.gtceu.option.hideFilledCellsInRecipeViewer")
                .define("compat.hideFilledCellsInRecipeViewer", config.compat.hideFilledCellsInRecipeViewer),
                value -> config.compat.hideFilledCellsInRecipeViewer = value);
        bind(builder
                .comment("Whether to hide the ore processing diagrams in JEI", "Default: false")
                .translation("config.gtceu.option.hideOreProcessingDiagrams")
                .define("compat.hideOreProcessingDiagrams", config.compat.hideOreProcessingDiagrams),
                value -> config.compat.hideOreProcessingDiagrams = value);
        bind(builder
                .comment("Whether Gregtech should remove smelting recipes from the vanilla furnace for ingots requiring the Electric Blast Furnace.",
                        "Default: true")
                .translation("config.gtceu.option.removeSmeltingForEBFMetals")
                .define("compat.removeSmeltingForEBFMetals", config.compat.removeSmeltingForEBFMetals),
                value -> config.compat.removeSmeltingForEBFMetals = value);
        bind(builder
                .comment("Whether dimension markers should show the dimension tier value.", "Default: false")
                .translation("config.gtceu.option.showDimensionTier")
                .define("compat.showDimensionTier", config.compat.showDimensionTier),
                value -> config.compat.showDimensionTier = value);
        bind(builder
                .comment("Whether Create compatibility will be available.", "Default: true")
                .translation("config.gtceu.option.createCompat")
                .define("compat.createCompat", config.compat.createCompat),
                value -> config.compat.createCompat = value);
        bind(builder
                .comment("Enable Native GTEU to Forge Energy (RF and alike) on GT Cables and Wires.",
                        "This does not enable nor disable Converters.", "Default: true")
                .translation("config.gtceu.option.nativeEUToFE")
                .define("compat.energy.nativeEUToFE", config.compat.energy.nativeEUToFE),
                value -> config.compat.energy.nativeEUToFE = value);
        bind(builder
                .comment("Forge Energy to GTEU ratio for converting FE to EU.", "Only affects converters.",
                        "Default: 4 FE == 1 EU")
                .translation("config.gtceu.option.feToEuRatio")
                .defineInRange("compat.energy.feToEuRatio", config.compat.energy.feToEuRatio, 1, Integer.MAX_VALUE),
                value -> config.compat.energy.feToEuRatio = value);
        bind(builder
                .comment("GTEU to Forge Energy ratio for converting EU to FE.",
                        "Affects native conversion and Converters.", "Default: 4 FE == 1 EU")
                .translation("config.gtceu.option.euToFeRatio")
                .defineInRange("compat.energy.euToFeRatio", config.compat.energy.euToFeRatio, 1, Integer.MAX_VALUE),
                value -> config.compat.energy.euToFeRatio = value);
        bind(builder
                .comment("The interval between ME Hatch/Bus interact ME network.",
                        "It may cause lag if the interval is too small.", "Default: 2 sec")
                .translation("config.gtceu.option.updateIntervals")
                .defineInRange("compat.ae2.updateIntervals", config.compat.ae2.updateIntervals, 1, Integer.MAX_VALUE),
                value -> config.compat.ae2.updateIntervals = value);
        bind(builder
                .comment("The energy consumption of ME Hatch/Bus.", "Default: 4.0AE/t")
                .translation("config.gtceu.option.meHatchEnergyUsage").worldRestart()
                .defineInRange("compat.ae2.meHatchEnergyUsage", config.compat.ae2.meHatchEnergyUsage, 0.0, Integer.MAX_VALUE),
                value -> config.compat.ae2.meHatchEnergyUsage = value);
        bind(builder
                .comment("Rubber Tree spawn chance (decimal % per chunk)", "Default: 0.5")
                .translation("config.gtceu.option.rubberTreeSpawnChance")
                .defineInRange("worldgen.rubberTreeSpawnChance", (double) config.worldgen.rubberTreeSpawnChance, 0f, 1f),
                value -> config.worldgen.rubberTreeSpawnChance = value.floatValue());
        bind(builder
                .comment("Should Sand-like ores fall?", "This includes gravel, sand, and red sand ores.",
                        "Default: false (no falling ores)")
                .translation("config.gtceu.option.sandOresFall")
                .define("worldgen.sandOresFall", config.worldgen.sandOresFall),
                value -> config.worldgen.sandOresFall = value);
        bind(builder
                .comment("Whether to increase number of rolls for dungeon chests. Increases dungeon loot drastically.",
                        "Default: true")
                .translation("config.gtceu.option.increaseDungeonLoot")
                .define("worldgen.increaseDungeonLoot", config.worldgen.increaseDungeonLoot),
                value -> config.worldgen.increaseDungeonLoot = value);
        bind(builder
                .comment("Allow GregTech to add additional GregTech Items as loot in various structures.",
                        "Default: true")
                .translation("config.gtceu.option.addLoot")
                .define("worldgen.addLoot", config.worldgen.addLoot),
                value -> config.worldgen.addLoot = value);
        bind(builder
                .comment("The grid size (in chunks) for ore vein generation",
                        "Default: 3")
                .translation("config.gtceu.option.oreVeinGridSize")
                .defineInRange("worldgen.oreVeins.oreVeinGridSize", config.worldgen.oreVeins.oreVeinGridSize, 1, 32),
                value -> config.worldgen.oreVeins.oreVeinGridSize = value);
        bind(builder
                .comment("The maximum random offset (in blocks) from the grid for generating an ore vein.",
                        "Default: 12")
                .translation("config.gtceu.option.oreVeinRandomOffset")
                .defineInRange("worldgen.oreVeins.oreVeinRandomOffset", config.worldgen.oreVeins.oreVeinRandomOffset, 0, 32 * 16),
                value -> config.worldgen.oreVeins.oreVeinRandomOffset = value);
        bind(builder
                .comment("Prevents regular vanilla ores from being generated outside GregTech ore veins",
                        "Default: true")
                .translation("config.gtceu.option.removeVanillaOreGen").worldRestart()
                .define("worldgen.oreVeins.removeVanillaOreGen", config.worldgen.oreVeins.removeVanillaOreGen),
                value -> config.worldgen.oreVeins.removeVanillaOreGen = value);
        bind(builder
                .comment("Prevents vanilla's large ore veins from being generated", "Default: true")
                .translation("config.gtceu.option.removeVanillaLargeOreVeins").worldRestart()
                .define("worldgen.oreVeins.removeVanillaLargeOreVeins", config.worldgen.oreVeins.removeVanillaLargeOreVeins),
                value -> config.worldgen.oreVeins.removeVanillaLargeOreVeins = value);
        bind(builder
                .comment("Distance between bedrock ore veins in chunks, if enabled.", "Default: 16")
                .translation("config.gtceu.option.bedrockOreDistance")
                .defineInRange("worldgen.oreVeins.bedrockOreDistance", config.worldgen.oreVeins.bedrockOreDistance, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.worldgen.oreVeins.bedrockOreDistance = value);
        bind(builder
                .comment("Make bedrock ore/fluid veins infinite?", "Default: false")
                .translation("config.gtceu.option.infiniteBedrockOresFluids")
                .define("worldgen.oreVeins.infiniteBedrockOresFluids", config.worldgen.oreVeins.infiniteBedrockOresFluids),
                value -> config.worldgen.oreVeins.infiniteBedrockOresFluids = value);
        bind(builder
                .comment("Generate ores indicators above ore veins", "Default: true")
                .translation("config.gtceu.option.oreIndicators")
                .define("worldgen.oreVeins.oreIndicators", config.worldgen.oreVeins.oreIndicators),
                value -> config.worldgen.oreVeins.oreIndicators = value);
        bind(builder
                .comment("Sets the maximum number of chunks that may be cached for ore vein generation.",
                        "Higher values may improve world generation performance, but at the cost of more RAM usage.",
                        "If you substantially increase the ore vein grid size, random vein offset, or have very large (custom) veins, you may need to increase this value as well.",
                        "Default: 512")
                .translation("config.gtceu.option.oreGenerationChunkCacheSize").worldRestart()
                .defineInRange("worldgen.oreVeins.oreGenerationChunkCacheSize", config.worldgen.oreVeins.oreGenerationChunkCacheSize, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.worldgen.oreVeins.oreGenerationChunkCacheSize = value);
        bind(builder
                .comment("Sets the maximum number of chunks for which ore indicators may be cached.",
                        "If you register any custom veins with very large indicator ranges (or modify existing ones that way), you may need to increase this value.",
                        "Default: 2048")
                .translation("config.gtceu.option.oreIndicatorChunkCacheSize").worldRestart()
                .defineInRange("worldgen.oreVeins.oreIndicatorChunkCacheSize", config.worldgen.oreVeins.oreIndicatorChunkCacheSize, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.worldgen.oreVeins.oreIndicatorChunkCacheSize = value);
        bind(builder
                .comment("Whether to require a Wrench, Wirecutter, or other GregTech tools to break machines, casings, wires, and more.",
                        "Default: true")
                .translation("config.gtceu.option.requireGTToolsForBlocks").worldRestart()
                .define("machines.requireGTToolsForBlocks", config.machines.requireGTToolsForBlocks),
                value -> config.machines.requireGTToolsForBlocks = value);
        bind(builder
                .comment("Whether to play machine sounds while machines are active.", "Default: true")
                .translation("config.gtceu.option.machineSounds")
                .define("machines.machineSounds", config.machines.machineSounds),
                value -> config.machines.machineSounds = value);
        bind(builder
                .comment("Duration in ticks that batching will try to reach.", "Default: 100")
                .translation("config.gtceu.option.batchDuration")
                .defineInRange("machines.batchDuration", config.machines.batchDuration, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.batchDuration = value);
        bind(builder
                .comment("Whether Steam Multiblocks should use Steel instead of Bronze.", "Default: false")
                .translation("config.gtceu.option.steelSteamMultiblocks").gameRestart()
                .define("machines.steelSteamMultiblocks", config.machines.steelSteamMultiblocks),
                value -> config.machines.steelSteamMultiblocks = value);
        bind(builder
                .comment("Whether to enable the cleanroom, required for various recipes.", "Default: true")
                .translation("config.gtceu.option.enableCleanroom").worldRestart()
                .define("machines.enableCleanroom", config.machines.enableCleanroom),
                value -> config.machines.enableCleanroom = value);
        bind(builder
                .comment("Whether multiblocks should ignore all cleanroom requirements.",
                        "This does nothing if enableCleanroom is false.", "Default: false")
                .translation("config.gtceu.option.cleanMultiblocks")
                .define("machines.cleanMultiblocks", config.machines.cleanMultiblocks),
                value -> config.machines.cleanMultiblocks = value);
        bind(builder
                .comment("Whether the miner should attempt to replace the block mined with a cobbled version of the ore",
                        "Default: true")
                .translation("config.gtceu.option.replaceWithCobbleVersion")
                .define("machines.replaceWithCobbleVersion", config.machines.replaceWithCobbleVersion),
                value -> config.machines.replaceWithCobbleVersion = value);
        bind(builder
                .comment("Block to replace mined ores with in the miner and multiblock miner.",
                        "Default: minecraft:cobblestone")
                .translation("config.gtceu.option.replaceMinedBlocksWith")
                .define("machines.replaceMinedBlocksWith", config.machines.replaceMinedBlocksWith),
                value -> config.machines.replaceMinedBlocksWith = value);
        bind(builder
                .comment("Whether to enable Assembly Line research for recipes.", "Default: true")
                .translation("config.gtceu.option.enableResearch").gameRestart()
                .define("machines.enableResearch", config.machines.enableResearch),
                value -> config.machines.enableResearch = value);
        bind(builder
                .comment("Whether to enable the Maintenance Hatch, required for Multiblocks.", "Default: true")
                .translation("config.gtceu.option.enableMaintenance").gameRestart()
                .define("machines.enableMaintenance", config.machines.enableMaintenance),
                value -> config.machines.enableMaintenance = value);
        bind(builder
                .comment("How several energy hatches raise a multiblock's recipe tier (GTO's dual chamber",
                        "pressurization). 1: one tier above the highest hatch when two or more hatches share the highest",
                        "voltage. 2: the same, but only when every energy hatch has that voltage. 3: one tier above the",
                        "lowest hatch when there are two or more hatches.", "Default: 1")
                .translation("config.gtceu.option.dualChamberPressurizationMode")
                .defineInRange("machines.dualChamberPressurizationMode", config.machines.dualChamberPressurizationMode, 1, 3),
                value -> config.machines.dualChamberPressurizationMode = value);
        bind(builder
                .comment("Whether a multiblock that does not form when its chunk loads tells its owner in chat.",
                        "Owners who are offline get the message when they log in. From the GTO edition.",
                        "Default: true")
                .translation("config.gtceu.option.sendMultiblockErrorMessages")
                .define("machines.sendMultiblockErrorMessages", config.machines.sendMultiblockErrorMessages),
                value -> config.machines.sendMultiblockErrorMessages = value);
        bind(builder
                .comment("How often to check for maintenance, rolling a 1/6000 chance every X ticks (before secondary effects like Configurable Maintenance Hatch).",
                        "In default settings, this equates to a 5% chance every hour of a machine running.",
                        "Default: 1000 (ticks)")
                .translation("config.gtceu.option.maintenanceCheckRate")
                .defineInRange("machines.maintenanceCheckRate", config.machines.maintenanceCheckRate, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.maintenanceCheckRate = value);
        bind(builder
                .comment("How often, in ticks, machines, buses and hatches push to or pull from neighbouring blocks on their own.",
                        "Each cycle moves as much as fits, so a higher value saves server time and adds latency;",
                        "throughput drops only if an output fills between cycles. The GTO edition uses 20.",
                        "Default: 5")
                .translation("config.gtceu.option.autoIOInterval")
                .defineInRange("machines.autoIOInterval", config.machines.autoIOInterval, 1, 100),
                value -> config.machines.autoIOInterval = value);
        bind(builder
                .comment("Whether to enable World Accelerators, which accelerate ticks for surrounding Tile Entities, Crops, etc.",
                        "Default: true")
                .translation("config.gtceu.option.enableWorldAccelerators").gameRestart()
                .define("machines.enableWorldAccelerators", config.machines.enableWorldAccelerators),
                value -> config.machines.enableWorldAccelerators = value);
        bind(builder
                .comment("List of TileEntities that the World Accelerator should not accelerate.",
                        "GregTech TileEntities are always blocked.",
                        "Entries must be in a fully qualified format. For example: appeng.tile.networking.TileController",
                        "Default: none")
                .translation("config.gtceu.option.worldAcceleratorBlacklist").gameRestart()
                .defineListAllowEmpty("machines.worldAcceleratorBlacklist", List.of(config.machines.worldAcceleratorBlacklist), () -> "", item -> item instanceof String),
                value -> config.machines.worldAcceleratorBlacklist = value.toArray(String[]::new));
        bind(builder
                .comment("Whether to add a \"Bedrock Ore Miner\" (also enables bedrock ore generation)",
                        "Default: false")
                .translation("config.gtceu.option.doBedrockOres").gameRestart()
                .define("machines.doBedrockOres", config.machines.doBedrockOres),
                value -> config.machines.doBedrockOres = value);
        bind(builder
                .comment("What Kind of material should the bedrock ore miner output?", "Default: \"raw\"")
                .translation("config.gtceu.option.bedrockOreDropTagPrefix")
                .define("machines.bedrockOreDropTagPrefix", config.machines.bedrockOreDropTagPrefix),
                value -> config.machines.bedrockOreDropTagPrefix = value);
        bind(builder
                .comment("The base amount of ticks per block for electric singleblock ore miners",
                        "Default: 320")
                .translation("config.gtceu.option.minerSpeed")
                .defineInRange("machines.minerSpeed", config.machines.minerSpeed, 120, 800),
                value -> config.machines.minerSpeed = value);
        bind(builder
                .comment("Makes nearly every GCYM Multiblock require blocks which set their maximum voltages.",
                        "Default: false")
                .translation("config.gtceu.option.enableTieredCasings").gameRestart()
                .define("machines.enableTieredCasings", config.machines.enableTieredCasings),
                value -> config.machines.enableTieredCasings = value);
        bind(builder
                .comment("If High Tier (>UV-tier) GT content should be registered.",
                        "Items and Machines enabled with this config will have missing recipes by default.",
                        "This is intended for modpack developers only, and is not playable without custom tweaks or addons.",
                        "Other mods can override this to true, regardless of the config file.",
                        "Default: false")
                .translation("config.gtceu.option.highTierContent").gameRestart()
                .define("machines.highTierContent", config.machines.highTierContent),
                value -> config.machines.highTierContent = value);
        bind(builder
                .comment("Whether the Assembly Line should require the item inputs to be in order.",
                        "Default: true")
                .translation("config.gtceu.option.orderedAssemblyLineItems")
                .define("machines.orderedAssemblyLineItems", config.machines.orderedAssemblyLineItems),
                value -> config.machines.orderedAssemblyLineItems = value);
        bind(builder
                .comment("Whether the Assembly Line should require the fluid inputs to be in order.",
                        "(Requires Ordered Assembly Line Item Inputs to be enabled.)", "Default: true")
                .translation("config.gtceu.option.orderedAssemblyLineFluids")
                .define("machines.orderedAssemblyLineFluids", config.machines.orderedAssemblyLineFluids),
                value -> config.machines.orderedAssemblyLineFluids = value);
        bind(builder
                .comment("Default maximum parallel of steam multiblocks",
                        "Default: 8")
                .translation("config.gtceu.option.steamMultiParallelAmount").gameRestart()
                .defineInRange("machines.steamMultiParallelAmount", config.machines.steamMultiParallelAmount, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.steamMultiParallelAmount = value);
        bind(builder
                .comment("The amount of steam a Steam Solid Boiler produces per second at max temperature.",
                        "Default: 120")
                .translation("config.gtceu.option.solidBoilerBaseOutput").gameRestart()
                .defineInRange("machines.smallBoilers.solidBoilerBaseOutput", config.machines.smallBoilers.solidBoilerBaseOutput, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.smallBoilers.solidBoilerBaseOutput = value);
        bind(builder
                .comment("The amount of steam a High Pressure Steam Solid Boiler produces per second at max temperature.",
                        "Default: 300")
                .translation("config.gtceu.option.hpSolidBoilerBaseOutput").gameRestart()
                .defineInRange("machines.smallBoilers.hpSolidBoilerBaseOutput", config.machines.smallBoilers.hpSolidBoilerBaseOutput, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.smallBoilers.hpSolidBoilerBaseOutput = value);
        bind(builder
                .comment("The amount of steam a Steam Liquid Boiler produces per second at max temperature.",
                        "Default: 240")
                .translation("config.gtceu.option.liquidBoilerBaseOutput").gameRestart()
                .defineInRange("machines.smallBoilers.liquidBoilerBaseOutput", config.machines.smallBoilers.liquidBoilerBaseOutput, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.smallBoilers.liquidBoilerBaseOutput = value);
        bind(builder
                .comment("The amount of steam a High Pressure Steam Liquid Boiler produces per second at max temperature.",
                        "Default: 600")
                .translation("config.gtceu.option.hpLiquidBoilerBaseOutput").gameRestart()
                .defineInRange("machines.smallBoilers.hpLiquidBoilerBaseOutput", config.machines.smallBoilers.hpLiquidBoilerBaseOutput, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.smallBoilers.hpLiquidBoilerBaseOutput = value);
        bind(builder
                .comment("The amount of steam a Steam Solar Boiler produces per second at max temperature.",
                        "Default: 120")
                .translation("config.gtceu.option.solarBoilerBaseOutput").gameRestart()
                .defineInRange("machines.smallBoilers.solarBoilerBaseOutput", config.machines.smallBoilers.solarBoilerBaseOutput, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.smallBoilers.solarBoilerBaseOutput = value);
        bind(builder
                .comment("The amount of steam a High Pressure Steam Solar Boiler produces per second at max temperature.",
                        "Default: 360")
                .translation("config.gtceu.option.hpSolarBoilerBaseOutput").gameRestart()
                .defineInRange("machines.smallBoilers.hpSolarBoilerBaseOutput", config.machines.smallBoilers.hpSolarBoilerBaseOutput, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.smallBoilers.hpSolarBoilerBaseOutput = value);
        bind(builder
                .comment("The conversion rate between water and steam in Large Boilers.", "Default: 160")
                .translation("config.gtceu.option.steamPerWater").gameRestart()
                .defineInRange("machines.largeBoilers.steamPerWater", config.machines.largeBoilers.steamPerWater, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.steamPerWater = value);
        bind(builder
                .comment("The max temperature of the Large Bronze Boiler.", "Default: 800")
                .translation("config.gtceu.option.bronzeBoilerMaxTemperature").gameRestart()
                .defineInRange("machines.largeBoilers.bronzeBoilerMaxTemperature", config.machines.largeBoilers.bronzeBoilerMaxTemperature, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.bronzeBoilerMaxTemperature = value);
        bind(builder
                .comment("The heat speed of the Large Bronze Boiler.", "Default: 1")
                .translation("config.gtceu.option.bronzeBoilerHeatSpeed").gameRestart()
                .defineInRange("machines.largeBoilers.bronzeBoilerHeatSpeed", config.machines.largeBoilers.bronzeBoilerHeatSpeed, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.bronzeBoilerHeatSpeed = value);
        bind(builder
                .comment("The max temperature of the Large Steel Boiler.", "Default: 1800")
                .translation("config.gtceu.option.steelBoilerMaxTemperature").gameRestart()
                .defineInRange("machines.largeBoilers.steelBoilerMaxTemperature", config.machines.largeBoilers.steelBoilerMaxTemperature, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.steelBoilerMaxTemperature = value);
        bind(builder
                .comment("The heat speed of the Large Steel Boiler.", "Default: 1")
                .translation("config.gtceu.option.steelBoilerHeatSpeed").gameRestart()
                .defineInRange("machines.largeBoilers.steelBoilerHeatSpeed", config.machines.largeBoilers.steelBoilerHeatSpeed, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.steelBoilerHeatSpeed = value);
        bind(builder
                .comment("The max temperature of the Large Titanium Boiler.", "Default: 3200")
                .translation("config.gtceu.option.titaniumBoilerMaxTemperature").gameRestart()
                .defineInRange("machines.largeBoilers.titaniumBoilerMaxTemperature", config.machines.largeBoilers.titaniumBoilerMaxTemperature, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.titaniumBoilerMaxTemperature = value);
        bind(builder
                .comment("The heat speed of the Large Titanium Boiler.", "Default: 1")
                .translation("config.gtceu.option.titaniumBoilerHeatSpeed").gameRestart()
                .defineInRange("machines.largeBoilers.titaniumBoilerHeatSpeed", config.machines.largeBoilers.titaniumBoilerHeatSpeed, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.titaniumBoilerHeatSpeed = value);
        bind(builder
                .comment("The max temperature of the Large Tungstensteel Boiler.", "Default: 6400")
                .translation("config.gtceu.option.tungstensteelBoilerMaxTemperature").gameRestart()
                .defineInRange("machines.largeBoilers.tungstensteelBoilerMaxTemperature", config.machines.largeBoilers.tungstensteelBoilerMaxTemperature, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.tungstensteelBoilerMaxTemperature = value);
        bind(builder
                .comment("The heat speed of the Large Tungstensteel Boiler.", "Default: 2")
                .translation("config.gtceu.option.tungstensteelBoilerHeatSpeed").gameRestart()
                .defineInRange("machines.largeBoilers.tungstensteelBoilerHeatSpeed", config.machines.largeBoilers.tungstensteelBoilerHeatSpeed, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.largeBoilers.tungstensteelBoilerHeatSpeed = value);
        bind(builder
                .comment("Random chance for electric tools to take actual damage", "Default: 10%")
                .translation("config.gtceu.option.rngDamageElectricTools")
                .defineInRange("tools.rngDamageElectricTools", config.tools.rngDamageElectricTools, 0, 100),
                value -> config.tools.rngDamageElectricTools = value);
        bind(builder
                .comment("Amount of blocks that can be spray painted at once", "Default: 16")
                .translation("config.gtceu.option.sprayCanChainLength")
                .defineInRange("tools.sprayCanChainLength", config.tools.sprayCanChainLength, 1, 512),
                value -> config.tools.sprayCanChainLength = value);
        bind(builder
                .comment("Delay in ticks between each log being broken when tree felling", "Default: 2")
                .translation("config.gtceu.option.treeFellingDelay")
                .defineInRange("tools.treeFellingDelay", config.tools.treeFellingDelay, 1, 400),
                value -> config.tools.treeFellingDelay = value);
        bind(builder
                .comment("NightVision Goggles Voltage Tier. Default: 1 (LV)")
                .translation("config.gtceu.option.voltageTierNightVision").gameRestart()
                .defineInRange("tools.voltageTierNightVision", config.tools.voltageTierNightVision, 0, 14),
                value -> config.tools.voltageTierNightVision = value);
        bind(builder
                .comment("NanoSuit Voltage Tier. Default: 3 (HV)")
                .translation("config.gtceu.option.voltageTierNanoSuit").gameRestart()
                .defineInRange("tools.voltageTierNanoSuit", config.tools.voltageTierNanoSuit, 0, 14),
                value -> config.tools.voltageTierNanoSuit = value);
        bind(builder
                .comment("Advanced NanoSuit Chestplate Voltage Tier.", "Default: 3 (HV)")
                .translation("config.gtceu.option.voltageTierAdvNanoSuit").gameRestart()
                .defineInRange("tools.voltageTierAdvNanoSuit", config.tools.voltageTierAdvNanoSuit, 0, 14),
                value -> config.tools.voltageTierAdvNanoSuit = value);
        bind(builder
                .comment("QuarkTech Suit Voltage Tier.", "Default: 5 (IV)")
                .translation("config.gtceu.option.voltageTierQuarkTech").gameRestart()
                .defineInRange("tools.voltageTierQuarkTech", config.tools.voltageTierQuarkTech, 0, 14),
                value -> config.tools.voltageTierQuarkTech = value);
        bind(builder
                .comment("Advanced QuarkTech Suit Chestplate Voltage Tier.", "Default: 6 (LuV)")
                .translation("config.gtceu.option.voltageTierAdvQuarkTech").gameRestart()
                .defineInRange("tools.voltageTierAdvQuarkTech", config.tools.voltageTierAdvQuarkTech, 0, 14),
                value -> config.tools.voltageTierAdvQuarkTech = value);
        bind(builder
                .comment("Electric Impeller Jetpack Voltage Tier.", "Default: 2 (MV)")
                .translation("config.gtceu.option.voltageTierImpeller").gameRestart()
                .defineInRange("tools.voltageTierImpeller", config.tools.voltageTierImpeller, 0, 14),
                value -> config.tools.voltageTierImpeller = value);
        bind(builder
                .comment("Advanced Electric Jetpack Voltage Tier.", "Default: 3 (HV)")
                .translation("config.gtceu.option.voltageTierAdvImpeller").gameRestart()
                .defineInRange("tools.voltageTierAdvImpeller", config.tools.voltageTierAdvImpeller, 0, 14),
                value -> config.tools.voltageTierAdvImpeller = value);
        bind(builder
                .comment("Should Zombies spawn with charged, active NanoSabers on hard difficulty?",
                        "Default: true")
                .translation("config.gtceu.option.zombieSpawnWithSabers")
                .define("tools.nanoSaber.zombieSpawnWithSabers", config.tools.nanoSaber.zombieSpawnWithSabers),
                value -> config.tools.nanoSaber.zombieSpawnWithSabers = value);
        bind(builder
                .comment("Allow Fortune to multiply GregTech ore drops after base yields and hammer conversion.",
                        "Does not affect Silk Touch drops. Default: false")
                .translation("config.gtceu.option.enableOreFortune")
                .define("gameplay.enableOreFortune", config.gameplay.enableOreFortune),
                value -> config.gameplay.enableOreFortune = value);
        bind(builder
                .comment("List of domains that are allowed in the image module")
                .translation("config.gtceu.option.allowedImageDomains")
                .defineListAllowEmpty("gameplay.allowedImageDomains", List.of(config.gameplay.allowedImageDomains), () -> "", item -> item instanceof String),
                value -> config.gameplay.allowedImageDomains = value.toArray(String[]::new));
        bind(builder
                .comment("Debug general events? (will print recipe conficts etc. to server's debug.log)",
                        "Default: false")
                .translation("config.gtceu.option.debug")
                .define("dev.debug", config.dev.debug),
                value -> config.dev.debug = value);
        bind(builder
                .comment("Debug ore vein placement? (will print placed veins to server's debug.log)",
                        "Default: false (no placement printout in debug.log)")
                .translation("config.gtceu.option.debugWorldgen")
                .define("dev.debugWorldgen", config.dev.debugWorldgen),
                value -> config.dev.debugWorldgen = value);
        bind(builder
                .comment("Generate ores in superflat worlds?", "Default: false")
                .translation("config.gtceu.option.doSuperflatOres")
                .define("dev.doSuperflatOres", config.dev.doSuperflatOres),
                value -> config.dev.doSuperflatOres = value);
        bind(builder
                .comment("Dump all registered GT recipes?", "Default: false")
                .translation("config.gtceu.option.dumpRecipes")
                .define("dev.dumpRecipes", config.dev.dumpRecipes),
                value -> config.dev.dumpRecipes = value);
        bind(builder
                .comment("Dump all registered GT models/blockstates/etc?", "Default: false")
                .translation("config.gtceu.option.dumpAssets")
                .define("dev.dumpAssets", config.dev.dumpAssets),
                value -> config.dev.dumpAssets = value);
        bind(builder
                .comment("Executes ./gradlew :processResources when F3+T is pressed",
                        "Only works in a development environment", "Default: false")
                .translation("config.gtceu.option.autoRebuildResources")
                .define("dev.autoRebuildResources", config.dev.autoRebuildResources),
                value -> config.dev.autoRebuildResources = value);
        return this;
    }

    private GTConfig client() {
        bind(builder
                .comment("The radius, in blocks, that picking up a surface rock will search for veins in.",
                        "0 to disable.", "Default: 24")
                .translation("config.gtceu.option.surfaceRockProspectRange")
                .defineInRange("compat.minimap.surfaceRockProspectRange", config.compat.minimap.surfaceRockProspectRange, 0, Integer.MAX_VALUE),
                value -> config.compat.minimap.surfaceRockProspectRange = value);
        bind(builder
                .comment("The radius, in blocks, that clicking an ore block will search for veins in.",
                        "0 to disable", "Default: 24")
                .translation("config.gtceu.option.oreBlockProspectRange")
                .defineInRange("compat.minimap.oreBlockProspectRange", config.compat.minimap.oreBlockProspectRange, 0, Integer.MAX_VALUE),
                value -> config.compat.minimap.oreBlockProspectRange = value);
        bind(builder
                .comment("The map scale at which displayed ores will stop scaling.")
                .translation("config.gtceu.option.oreScaleStop")
                .defineInRange("compat.minimap.oreScaleStop", (double) config.compat.minimap.oreScaleStop, 0.1, 16),
                value -> config.compat.minimap.oreScaleStop = value.floatValue());
        bind(builder
                .comment("The size, in pixels, of ore icons on the map")
                .translation("config.gtceu.option.oreIconSize")
                .defineInRange("compat.minimap.oreIconSize", config.compat.minimap.oreIconSize, 4, Integer.MAX_VALUE),
                value -> config.compat.minimap.oreIconSize = value);
        bind(builder
                .comment("The string prepending ore names in the ore vein tooltip")
                .translation("config.gtceu.option.oreNamePrefix")
                .define("compat.minimap.oreNamePrefix", config.compat.minimap.oreNamePrefix),
                value -> config.compat.minimap.oreNamePrefix = value);
        bind(builder
                .comment("The color to draw a box around the ore icon with.",
                        "Accepts either an ARGB hex color prefixed with # or the string 'material' to use the ore's material color")
                .translation("config.gtceu.option.borderColor")
                .define("compat.minimap.borderColor", config.compat.minimap.borderColor),
                value -> config.compat.minimap.borderColor = value);
        bind(builder
                .comment("Which part of the screen to anchor buttons to", "Default: BOTTOM_LEFT")
                .translation("config.gtceu.option.buttonAnchor")
                .defineEnum("compat.minimap.buttonAnchor", config.compat.minimap.buttonAnchor),
                value -> config.compat.minimap.buttonAnchor = value);
        bind(builder
                .comment("Which direction the buttons will go", "Default: VERTICAL")
                .translation("config.gtceu.option.direction")
                .defineEnum("compat.minimap.direction", config.compat.minimap.direction),
                value -> config.compat.minimap.direction = value);
        bind(builder
                .comment("How horizontally far away from the anchor to place the buttons", "Default: 20")
                .translation("config.gtceu.option.xOffset")
                .defineInRange("compat.minimap.xOffset", config.compat.minimap.xOffset, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.compat.minimap.xOffset = value);
        bind(builder
                .comment("How vertically far away from the anchor to place the buttons", "Default: 0")
                .translation("config.gtceu.option.yOffset")
                .defineInRange("compat.minimap.yOffset", config.compat.minimap.yOffset, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.compat.minimap.yOffset = value);
        bind(builder
                .comment("FTB Chunks integration enabled")
                .translation("config.gtceu.option.ftbChunksIntegration").gameRestart()
                .define("compat.minimap.toggle.ftbChunksIntegration", config.compat.minimap.toggle.ftbChunksIntegration),
                value -> config.compat.minimap.toggle.ftbChunksIntegration = value);
        bind(builder
                .comment("Journey Map integration enabled")
                .translation("config.gtceu.option.journeyMapIntegration").gameRestart()
                .define("compat.minimap.toggle.journeyMapIntegration", config.compat.minimap.toggle.journeyMapIntegration),
                value -> config.compat.minimap.toggle.journeyMapIntegration = value);
        bind(builder
                .comment("Xaerox's map integration enabled")
                .translation("config.gtceu.option.xaerosMapIntegration").gameRestart()
                .define("compat.minimap.toggle.xaerosMapIntegration", config.compat.minimap.toggle.xaerosMapIntegration),
                value -> config.compat.minimap.toggle.xaerosMapIntegration = value);
        bind(builder
                .comment("Whether or not to display all temperatures in Celsius instead of Kelvin")
                .translation("config.gtceu.option.temperaturesInCelsius")
                .define("client.temperaturesInCelsius", config.client.temperaturesInCelsius),
                value -> config.client.temperaturesInCelsius = value);
        bind(builder
                .comment("Whether or not to enable Emissive Textures for GregTech Machines.", "Default: true")
                .translation("config.gtceu.option.machinesEmissiveTextures")
                .define("client.machinesEmissiveTextures", config.client.machinesEmissiveTextures),
                value -> config.client.machinesEmissiveTextures = value);
        bind(builder
                .comment("Whether most machines will have block entity renderers, mainly used for rendering certain covers. (Restart required)",
                        "Disable if experiencing performance issues.", "Default: true")
                .translation("config.gtceu.option.machinesHaveBERsByDefault")
                .define("client.machinesHaveBERsByDefault", config.client.machinesHaveBERsByDefault),
                value -> config.client.machinesHaveBERsByDefault = value);
        bind(builder
                .comment("Whether april fools \"features\" should always be enabled.", "Default: false")
                .translation("config.gtceu.option.aprilFoolsMode")
                .define("client.aprilFoolsMode", config.client.aprilFoolsMode),
                value -> config.client.aprilFoolsMode = value);
        bind(builder
                .comment("Whether or not sounds should be played when using tools outside of crafting.",
                        "Default: true")
                .translation("config.gtceu.option.toolUseSounds")
                .define("client.toolUseSounds", config.client.toolUseSounds),
                value -> config.client.toolUseSounds = value);
        bind(builder
                .comment("Whether or not sounds should be played when crafting with tools.", "Default: true")
                .translation("config.gtceu.option.toolCraftingSounds")
                .define("client.toolCraftingSounds", config.client.toolCraftingSounds),
                value -> config.client.toolCraftingSounds = value);
        bind(builder
                .comment("The default color to overlay onto machines.",
                        "#FFFFFF is no coloring (default).",
                        "#D2DCFF is the classic blue from GT5.")
                .translation("config.gtceu.option.defaultPaintingColor")
                .define("client.defaultPaintingColor", config.client.defaultPaintingColor, item -> item instanceof String color && color.matches("#[0-9a-fA-F]{1,6}")),
                value -> config.client.defaultPaintingColor = value);
        bind(builder
                .comment("Use VBO cache for multiblock preview.",
                        "Disable if you have issues with rendering multiblocks.", "Default: true")
                .translation("config.gtceu.option.useVBO").worldRestart()
                .define("client.useVBO", config.client.useVBO),
                value -> config.client.useVBO = value);
        bind(builder
                .comment("Duration of the multiblock in-world preview (in seconds)", "Default: 10")
                .translation("config.gtceu.option.inWorldPreviewDuration")
                .defineInRange("client.inWorldPreviewDuration", config.client.inWorldPreviewDuration, 1, 999),
                value -> config.client.inWorldPreviewDuration = value);
        bind(builder
                .comment("Sets HUD location", "1 - left-upper corner", "2 - right-upper corner",
                        "3 - left-bottom corner", "4 - right-bottom corner", "Default: 1")
                .translation("config.gtceu.option.hudLocation")
                .defineInRange("client.armorHud.hudLocation", config.client.armorHud.hudLocation, 1, 4),
                value -> config.client.armorHud.hudLocation = value);
        bind(builder
                .comment("Horizontal offset of HUD.", "Default: 0")
                .translation("config.gtceu.option.hudOffsetX")
                .defineInRange("client.armorHud.hudOffsetX", config.client.armorHud.hudOffsetX, 0, 100),
                value -> config.client.armorHud.hudOffsetX = value);
        bind(builder
                .comment("Vertical offset of HUD.", "Default: 0")
                .translation("config.gtceu.option.hudOffsetY")
                .defineInRange("client.armorHud.hudOffsetY", config.client.armorHud.hudOffsetY, 0, 100),
                value -> config.client.armorHud.hudOffsetY = value);
        bind(builder
                .comment("Bloom Algorithm",
                        "Requires reloading all chunks",
                        "UNITY - Unity-like Bloom (rescale)",
                        "UNREAL - Unreal-like Bloom (gaussian blur)",
                        "DISABLED - No bloom",
                        "Default: UNREAL")
                .translation("config.gtceu.option.type")
                .defineEnum("client.bloom.type", config.client.bloom.type),
                value -> config.client.bloom.type = value);
        bind(builder
                .comment("Whether or not to add bloom to emissive textures", "Default: true")
                .translation("config.gtceu.option.emissiveTexturesHaveBloom")
                .define("client.bloom.emissiveTexturesHaveBloom", config.client.bloom.emissiveTexturesHaveBloom),
                value -> config.client.bloom.emissiveTexturesHaveBloom = value);
        bind(builder
                .comment("The brightness after bloom should not exceed this value. It can be used to limit the brightness of highlights (e.g., daytime)",
                        "This value should be greater than minBrightness.",
                        "OUTPUT = BACKGROUND + BLOOM * strength * (base + min + (1 - BACKGROUND_BRIGHTNESS) * ({max} - min)))",
                        "Default: 0.5")
                .translation("config.gtceu.option.maxBrightness")
                .defineInRange("client.bloom.maxBrightness", (double) config.client.bloom.maxBrightness, 0, Float.MAX_VALUE),
                value -> config.client.bloom.maxBrightness = value.floatValue());
        bind(builder
                .comment("The brightness after bloom should not smaller than this value. It can be used to limit the brightness of dusky parts (e.g., night/caves)",
                        "This value should be lower than maxBrightness.",
                        "OUTPUT = BACKGROUND + BLOOM * strength * (base + {min} + (1 - BACKGROUND_BRIGHTNESS) * (max - {min})))",
                        "Default: 0.2")
                .translation("config.gtceu.option.minBrightness")
                .defineInRange("client.bloom.minBrightness", (double) config.client.bloom.minBrightness, 0, Float.MAX_VALUE),
                value -> config.client.bloom.minBrightness = value.floatValue());
        bind(builder
                .comment("The base brightness of the bloom.", "It is similar to strength",
                        "This value should be lower than maxBrightness.",
                        "OUTPUT = BACKGROUND + BLOOM * strength * ({base} + min + (1 - BACKGROUND_BRIGHTNESS) * (max - min)))",
                        "Default: 0.1")
                .translation("config.gtceu.option.baseBrightness")
                .defineInRange("client.bloom.baseBrightness", (double) config.client.bloom.baseBrightness, 0, Float.MAX_VALUE),
                value -> config.client.bloom.baseBrightness = value.floatValue());
        bind(builder
                .comment("Bloom Strength",
                        "OUTPUT = BACKGROUND + BLOOM * {strength} * (base + min + (1 - BACKGROUND_BRIGHTNESS) * (max - min)))",
                        "Default: 1.5")
                .translation("config.gtceu.option.strength")
                .defineInRange("client.bloom.strength", (double) config.client.bloom.strength, 0, Float.MAX_VALUE),
                value -> config.client.bloom.strength = value.floatValue());
        bind(builder
                .comment("Blur Sample Step (bloom range)", "Default: 1.0")
                .translation("config.gtceu.option.blurSampleStep")
                .defineInRange("client.bloom.blurSampleStep", (double) config.client.bloom.blurSampleStep, 0, Float.MAX_VALUE),
                value -> config.client.bloom.blurSampleStep = value.floatValue());
        bind(builder
                .comment("Render fluids in multiblocks that support them?", "Default: true")
                .translation("config.gtceu.option.renderFluids")
                .define("client.renderer.renderFluids", config.client.renderer.renderFluids),
                value -> config.client.renderer.renderFluids = value);
        bind(builder
                .comment("Render growing plants in multiblocks that support them?", "Default: true")
                .translation("config.gtceu.option.renderGrowingPlants")
                .define("client.renderer.renderGrowingPlants", config.client.renderer.renderGrowingPlants),
                value -> config.client.renderer.renderGrowingPlants = value);
        bind(builder
                .comment("Whether or not to color material/ore block highlights in the material color",
                        "Default: true")
                .translation("config.gtceu.option.coloredMaterialBlockOutline")
                .define("client.renderer.coloredMaterialBlockOutline", config.client.renderer.coloredMaterialBlockOutline),
                value -> config.client.renderer.coloredMaterialBlockOutline = value);
        bind(builder
                .comment("Whether or not to color tiered machine highlights in the tier color",
                        "Default: true")
                .translation("config.gtceu.option.coloredTieredMachineOutline")
                .define("client.renderer.coloredTieredMachineOutline", config.client.renderer.coloredTieredMachineOutline),
                value -> config.client.renderer.coloredTieredMachineOutline = value);
        bind(builder
                .comment("Whether or not to color wire/cable highlights based on voltage tier or material color",
                        "Default: true")
                .translation("config.gtceu.option.coloredWireOutline")
                .define("client.renderer.coloredWireOutline", config.client.renderer.coloredWireOutline),
                value -> config.client.renderer.coloredWireOutline = value);
        bind(builder
                .comment("The color of the assembly line lasers",
                        "Default: #1FA1FC")
                .translation("config.gtceu.option.assemblyLineLaser")
                .define("client.renderer.assemblyLineLaser", config.client.renderer.assemblyLineLaser, item -> item instanceof String color && color.matches("#[0-9a-fA-F]{1,6}")),
                value -> config.client.renderer.assemblyLineLaser = value);
        bind(builder
                .comment("Set true to render the including fluid icons to GT Drums",
                        "Default: false")
                .translation("config.gtceu.option.drum")
                .define("client.tankItemFluidPreview.drum", config.client.tankItemFluidPreview.drum),
                value -> config.client.tankItemFluidPreview.drum = value);
        bind(builder
                .comment("Set true to render the including fluid icons to Super and Quantum Tanks",
                        "Default: false")
                .translation("config.gtceu.option.quantumTank")
                .define("client.tankItemFluidPreview.quantumTank", config.client.tankItemFluidPreview.quantumTank),
                value -> config.client.tankItemFluidPreview.quantumTank = value);
        bind(builder
                .comment("If progress bar should step in texture pixels or screen pixels. (Screen pixels are way smaller and therefore smoother)",
                        "Default: true")
                .translation("config.gtceu.option.smoothProgressBar")
                .define("client.ui.smoothProgressBar", config.client.ui.smoothProgressBar),
                value -> config.client.ui.smoothProgressBar = value);
        bind(builder
                .comment("Duration of GregTech panel animations in ms.",
                        "Default: 250")
                .translation("config.gtceu.option.animationTime")
                .defineInRange("client.ui.animationTime", config.client.ui.animationTime, 1, 500),
                value -> config.client.ui.animationTime = value);
        bind(builder
                .comment("Default tooltip position around the widget or its panel.",
                        "Default: VERTICAL")
                .translation("config.gtceu.option.tooltipPos")
                .defineEnum("client.ui.tooltipPos", config.client.ui.tooltipPos),
                value -> config.client.ui.tooltipPos = value);
        bind(builder
                .comment("The default color to overlay onto Machine (and other) UIs.",
                        "#FFFFFF is no coloring (like GTCE) (default).",
                        "#D2DCFF is the classic blue from GT5.")
                .translation("config.gtceu.option.defaultUIColor")
                .define("client.ui.defaultUIColor", config.client.ui.defaultUIColor, item -> item instanceof String color && color.matches("#[0-9a-fA-F]{1,6}")),
                value -> config.client.ui.defaultUIColor = value);
        bind(builder
                .comment("If true, pressing the ESC key in a text field will restore the last text instead of confirming current one.",
                        "Default: fakse")
                .translation("config.gtceu.option.escRestoresLastText")
                .define("client.ui.escRestoresLastText", config.client.ui.escRestoresLastText),
                value -> config.client.ui.escRestoresLastText = value);
        bind(builder
                .comment("If true and not specified otherwise, screens will try to use the 'vanilla_dark' theme.",
                        "Default: false")
                .translation("config.gtceu.option.useDarkThemeByDefault")
                .define("client.ui.useDarkThemeByDefault", config.client.ui.useDarkThemeByDefault),
                value -> config.client.ui.useDarkThemeByDefault = value);
        bind(builder
                .comment("If true, vanilla tooltips will be replaced with MUI's RichTooltip",
                        "Default: false")
                .translation("config.gtceu.option.replaceVanillaTooltips")
                .define("client.ui.replaceVanillaTooltips", config.client.ui.replaceVanillaTooltips),
                value -> config.client.ui.replaceVanillaTooltips = value);
        return this;
    }

    private GTConfig server() {
        bind(builder
                .comment("Whether machines explode in rainy weather or when placed next to certain terrain, such as fire or lava",
                        "Default: true")
                .translation("config.gtceu.option.shouldWeatherOrTerrainExplosion")
                .define("machines.shouldWeatherOrTerrainExplosion", config.machines.shouldWeatherOrTerrainExplosion),
                value -> config.machines.shouldWeatherOrTerrainExplosion = value);
        bind(builder
                .comment("How players use Super and Quantum Chests and Tanks.",
                        "GTCEU: original chest interactions; right-click tanks to fill or empty containers.",
                        "DRAWER: right-click the display to insert, left-click to extract; hold to repeat, sneak to extract a stack.",
                        "Right-click twice quickly to insert everything that matches.",
                        "Default: GTCEU")
                .translation("config.gtceu.option.superStorageInteraction")
                .defineEnum("machines.superStorageInteraction", config.machines.superStorageInteraction),
                value -> config.machines.superStorageInteraction = value);
        bind(builder
                .comment("Energy use multiplier for electric items.", "Default: 100")
                .translation("config.gtceu.option.energyUsageMultiplier")
                .defineInRange("machines.energyUsageMultiplier", config.machines.energyUsageMultiplier, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.energyUsageMultiplier = value);
        bind(builder
                .comment("Energy use multiplier for prospectors.", "Default: 100")
                .translation("config.gtceu.option.prospectorEnergyUseMultiplier")
                .defineInRange("machines.prospectorEnergyUseMultiplier", config.machines.prospectorEnergyUseMultiplier, Integer.MIN_VALUE, Integer.MAX_VALUE),
                value -> config.machines.prospectorEnergyUseMultiplier = value);
        bind(builder
                .comment("Whether machines or boilers damage the terrain when they explode.",
                        "Note machines and boilers always explode when overloaded with power or met with special conditions, regardless of this config.",
                        "Default: true")
                .translation("config.gtceu.option.doesExplosionDamagesTerrain")
                .define("machines.doesExplosionDamagesTerrain", config.machines.doesExplosionDamagesTerrain),
                value -> config.machines.doesExplosionDamagesTerrain = value);
        bind(builder
                .comment("Enables Safe Active Transformers, removing their ability to explode if unformed while transmitting/receiving power.",
                        "Default: false")
                .translation("config.gtceu.option.harmlessActiveTransformers")
                .define("machines.harmlessActiveTransformers", config.machines.harmlessActiveTransformers),
                value -> config.machines.harmlessActiveTransformers = value);
        bind(builder
                .comment("Multiplies how long every recipe takes in GregTech machines, before overclocking.",
                        "Covers electric, steam, primitive and multiblock machines; generator and boiler fuel use",
                        "generatorDurationMultiplier instead. Recipe viewers show the multiplied time.",
                        "Default: 1.0")
                .translation("config.gtceu.option.recipeDurationMultiplier")
                .defineInRange("machines.recipeDurationMultiplier", config.machines.recipeDurationMultiplier, 0.01, 100),
                value -> config.machines.recipeDurationMultiplier = value);
        bind(builder
                .comment("Multiplies how long generator and boiler fuel recipes run. As the output per tick",
                        "stays the same, this also multiplies the energy or steam each unit of fuel gives.",
                        "Default: 1.0")
                .translation("config.gtceu.option.generatorDurationMultiplier")
                .defineInRange("machines.generatorDurationMultiplier", config.machines.generatorDurationMultiplier, 0.01, 100),
                value -> config.machines.generatorDurationMultiplier = value);
        bind(builder
                .comment("Whether to use GT6-style pipe and cable connections, meaning they will not auto-connect " +
                        "unless placed directly onto another pipe or cable.",
                        "Default: true")
                .translation("config.gtceu.option.gt6StylePipesCables")
                .define("machines.gt6StylePipesCables", config.machines.gt6StylePipesCables),
                value -> config.machines.gt6StylePipesCables = value);
        bind(builder
                .comment("Whether the machine's circuit slot need to be inserted a real circuit.")
                .translation("config.gtceu.option.ghostCircuit")
                .define("machines.ghostCircuit", config.machines.ghostCircuit),
                value -> config.machines.ghostCircuit = value);
        bind(builder
                .comment("Whether ONLY owners can open a machine gui", "Default: false")
                .translation("config.gtceu.option.onlyOwnerGUI")
                .define("machines.onlyOwnerGUI", config.machines.onlyOwnerGUI),
                value -> config.machines.onlyOwnerGUI = value);
        bind(builder
                .comment("Whether ONLY owners can break a machine", "Default: false")
                .translation("config.gtceu.option.onlyOwnerBreak")
                .define("machines.onlyOwnerBreak", config.machines.onlyOwnerBreak),
                value -> config.machines.onlyOwnerBreak = value);
        bind(builder
                .comment("Minimum op level to bypass the ownership checks", "Default: 2")
                .translation("config.gtceu.option.ownerOPBypass")
                .defineInRange("machines.ownerOPBypass", config.machines.ownerOPBypass, 0, 4),
                value -> config.machines.ownerOPBypass = value);
        bind(builder
                .comment("Enable hazardous materials", "Default: true")
                .translation("config.gtceu.option.hazardsEnabled")
                .define("gameplay.hazardsEnabled", config.gameplay.hazardsEnabled),
                value -> config.gameplay.hazardsEnabled = value);
        bind(builder
                .comment("Whether hazards are applied to all valid items, or just GT's.",
                        "true = all, false = GT only.", "Default: true")
                .translation("config.gtceu.option.universalHazards")
                .define("gameplay.universalHazards", config.gameplay.universalHazards),
                value -> config.gameplay.universalHazards = value);
        return this;
    }
}
