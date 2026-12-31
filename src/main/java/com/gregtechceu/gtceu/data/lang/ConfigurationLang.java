package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.config.GTConfig;

import com.tterrag.registrate.providers.RegistrateLangProvider;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import static java.util.Map.entry;

public class ConfigurationLang {

    private static final Pattern WORD_START = Pattern.compile("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])");
    private static final Pattern SMALL_WORD = Pattern.compile(" (By|For|From|In|Per|To|With) ");

    /** Names of the options whose ID doesn't read well once it is split into words. */
    private static final Map<String, String> NAMES = Map.ofEntries(
            entry("ae2", "AE2"),
            entry("armorHud", "Armor HUD"),
            entry("autoIOInterval", "Auto I/O Interval"),
            entry("compat", "Compatibility"),
            entry("createCompat", "Create Compatibility"),
            entry("debugWorldgen", "Debug World Generation"),
            entry("dev", "Development"),
            entry("doBedrockOres", "Generate Bedrock Ores"),
            entry("doSuperflatOres", "Generate Ores in Superflat Worlds"),
            entry("doesExplosionDamagesTerrain", "Explosions Damage Terrain"),
            entry("energyUsageMultiplier", "Energy Use Multiplier"),
            entry("euToFeRatio", "EU to FE Ratio"),
            entry("feToEuRatio", "FE to EU Ratio"),
            entry("flintAndSteelRequireSteel", "Flint and Steel Requires Steel"),
            entry("ftbChunksIntegration", "FTB Chunks Integration"),
            entry("gt6StylePipesCables", "GT6-Style Pipes and Cables"),
            entry("hardToolArmorRecipes", "Hard Tool and Armor Recipes"),
            entry("highTierContent", "High-Tier Content"),
            entry("hpLiquidBoilerBaseOutput", "High-Pressure Liquid Boiler Base Output"),
            entry("hpSolarBoilerBaseOutput", "High-Pressure Solar Boiler Base Output"),
            entry("hpSolidBoilerBaseOutput", "High-Pressure Solid Boiler Base Output"),
            entry("hudLocation", "HUD Location"),
            entry("hudOffsetX", "HUD X Offset"),
            entry("hudOffsetY", "HUD Y Offset"),
            entry("inWorldPreviewDuration", "In-World Preview Duration"),
            entry("infiniteBedrockOresFluids", "Infinite Bedrock Ores and Fluids"),
            entry("journeyMapIntegration", "JourneyMap Integration"),
            entry("machinesEmissiveTextures", "Emissive Machine Textures"),
            entry("machinesHaveBERsByDefault", "Machines Have Block Entity Renderers by Default"),
            entry("meHatchEnergyUsage", "ME Hatch Energy Use"),
            entry("onlyOwnerBreak", "Only Owner Can Break"),
            entry("onlyOwnerGUI", "Only Owner Can Open GUI"),
            entry("oreScaleStop", "Largest Ore Icon Scale"),
            entry("ownerOPBypass", "OP Level to Bypass Ownership"),
            entry("removeVanillaOreGen", "Remove Vanilla Ore Generation"),
            entry("rngDamageElectricTools", "Damage Chance of Electric Tools"),
            entry("shouldWeatherOrTerrainExplosion", "Weather and Terrain Explosions"),
            entry("tooltipPos", "Tooltip Position"),
            entry("tungstensteelBoilerHeatSpeed", "Tungsten Steel Boiler Heat Speed"),
            entry("tungstensteelBoilerMaxTemperature", "Tungsten Steel Boiler Max Temperature"),
            entry("ui", "UI"),
            entry("voltageTierAdvImpeller", "Voltage Tier of Advanced Impeller"),
            entry("voltageTierAdvNanoSuit", "Voltage Tier of Advanced NanoSuit"),
            entry("voltageTierAdvQuarkTech", "Voltage Tier of Advanced QuarkTech"),
            entry("voltageTierImpeller", "Voltage Tier of Impeller"),
            entry("voltageTierNanoSuit", "Voltage Tier of NanoSuit"),
            entry("voltageTierNightVision", "Voltage Tier of Night Vision"),
            entry("voltageTierQuarkTech", "Voltage Tier of QuarkTech"),
            entry("worldgen", "World Generation"),
            entry("xaerosMapIntegration", "Xaero's Map Integration"),
            entry("zombieSpawnWithSabers", "Zombies Spawn with Sabers"));

    public static void init(final RegistrateLangProvider provider) {
        provider.add("config.screen.gtceu", GTCEu.NAME + " Configuration");

        GTConfig.optionIds().forEach(id -> provider.add("config.gtceu.option." + id, optionName(id)));

        provider.add("config.gtceu.option.bloomType.load_error",
                "Could not load the shaders for the bloom effect, see %s for details");
    }

    /** The words of an option's ID, such as "Remove Smelting for EBF Metals". */
    private static String optionName(String id) {
        String name = NAMES.get(id);
        if (name != null) return name;
        String words = StringUtils.capitalize(WORD_START.matcher(id).replaceAll(" "));
        return SMALL_WORD.matcher(words).replaceAll((MatchResult word) -> word.group().toLowerCase(Locale.ROOT));
    }
}
