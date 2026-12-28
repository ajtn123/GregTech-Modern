package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.builder.SoundEntryBuilder;
import com.gregtechceu.gtceu.common.data.*;
import com.gregtechceu.gtceu.common.data.worldgen.GTBiomeModifiers;
import com.gregtechceu.gtceu.common.data.worldgen.GTConfiguredFeatures;
import com.gregtechceu.gtceu.common.data.worldgen.GTDensityFunctions;
import com.gregtechceu.gtceu.common.data.worldgen.GTPlacedFeatures;
import com.gregtechceu.gtceu.common.registry.GTRegistration;
import com.gregtechceu.gtceu.data.datamap.DataMapsHandler;
import com.gregtechceu.gtceu.data.lang.LangHandler;
import com.gregtechceu.gtceu.data.loot.GTLootModifications;
import com.gregtechceu.gtceu.data.loot.GTLootTables;
import com.gregtechceu.gtceu.data.model.BlockstateModelLoader;
import com.gregtechceu.gtceu.data.tags.*;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.tterrag.registrate.providers.ProviderType;

import java.util.Set;

@EventBusSubscriber(modid = GTCEu.MOD_ID)
public class GTDatagen {

    public static void initPre() {
        GTRegistration.REGISTRATE.addDataGenerator(GTProviderTypes.GT_BLOCKSTATE, BlockstateModelLoader::init);
    }

    public static void initPost() {
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.BLOCK_TAGS, BlockTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, ItemTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.FLUID_TAGS, FluidTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.ENTITY_TAGS, EntityTypeTagLoader::init);
        GTRegistration.REGISTRATE.addDataGenerator(GTProviderTypes.TAG_PREFIX_TAGS, TagPrefixTagLoader::init);

        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.LANG, LangHandler::init);
        GTRegistration.REGISTRATE.addDataGenerator(ProviderType.DATA_MAP, DataMapsHandler::init);
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        generator.addProvider(true, new SoundEntryBuilder.SoundEntryProvider(generator.getPackOutput(), GTCEu.MOD_ID));
        // 26.1 has client and server data runs; like NeoForge and Registrate, GT generates all of its data in the
        // client run
        PackOutput packOutput = generator.getPackOutput();
        var registries = event.getLookupProvider();
        var set = Set.of(GTCEu.MOD_ID);
        generator.addProvider(true, new BiomeTagsLoader(packOutput, registries));
        DatapackBuiltinEntriesProvider provider = generator.addProvider(true, new DatapackBuiltinEntriesProvider(
                packOutput, registries, new RegistrySetBuilder()
                        .add(Registries.DAMAGE_TYPE, GTDamageTypes::bootstrap)
                        .add(Registries.CONFIGURED_FEATURE, GTConfiguredFeatures::bootstrap)
                        .add(Registries.PLACED_FEATURE, GTPlacedFeatures::bootstrap)
                        .add(Registries.DENSITY_FUNCTION, GTDensityFunctions::bootstrap)
                        .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, GTBiomeModifiers::bootstrap)
                        .add(Registries.JUKEBOX_SONG, GTJukeboxSongs::bootstrap)
                        .add(Registries.ENCHANTMENT_PROVIDER, GTEnchantmentProviders::bootstrap),
                set));
        // Keep the standalone catalog out of the mod's always-enabled data. An ore provider can
        // own the same registry keys without depending on mod data pack ordering.
        PackOutput defaults = new PackOutput(packOutput.getOutputFolder().resolve("default_ore_veins"));
        generator.addProvider(true, new DatapackBuiltinEntriesProvider(defaults, registries,
                new RegistrySetBuilder()
                        .add(GTRegistries.Keys.ORE_VEIN, GTOreVeins::bootstrap)
                        .add(GTRegistries.Keys.BEDROCK_FLUID, GTBedrockFluids::bootstrap), set) {

            @Override
            public String getName() {
                return "GregTech default deposits";
            }
        });
        generator.addProvider(true,
                new DamageTypeTagsLoader(packOutput, provider.getRegistryProvider()));
        generator.addProvider(true, new GTLootTables(packOutput, provider.getRegistryProvider()));
        generator.addProvider(true, new GTLootModifications(packOutput, provider.getRegistryProvider()));
    }
}
