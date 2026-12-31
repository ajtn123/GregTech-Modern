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
            entry("Armor HUD", "Armor HUD"),
            entry("Auto I/O Interval", "Auto I/O Interval"),
            entry("Compatibility", "Compatibility"),
            entry("Create Compatibility", "Create Compatibility"),
            entry("Debug World Generation", "Debug World Generation"),
            entry("Development", "Development"),
            entry("Generate Bedrock Ores", "Generate Bedrock Ores"),
            entry("Generate Ores in Superflat Worlds", "Generate Ores in Superflat Worlds"),
            entry("Explosions Damage Terrain", "Explosions Damage Terrain"),
            entry("Energy Use Multiplier", "Energy Use Multiplier"),
            entry("EU to FE Ratio", "EU to FE Ratio"),
            entry("FE to EU Ratio", "FE to EU Ratio"),
            entry("Flint and Steel Requires Steel", "Flint and Steel Requires Steel"),
            entry("FTB Chunks Integration", "FTB Chunks Integration"),
            entry("GT6-Style Pipes and Cables", "GT6-Style Pipes and Cables"),
            entry("Hard Tool and Armor Recipes", "Hard Tool and Armor Recipes"),
            entry("High-Tier Content", "High-Tier Content"),
            entry("High-Pressure Liquid Boiler Base Output", "High-Pressure Liquid Boiler Base Output"),
            entry("High-Pressure Solar Boiler Base Output", "High-Pressure Solar Boiler Base Output"),
            entry("High-Pressure Solid Boiler Base Output", "High-Pressure Solid Boiler Base Output"),
            entry("HUD Location", "HUD Location"),
            entry("HUD X Offset", "HUD X Offset"),
            entry("HUD Y Offset", "HUD Y Offset"),
            entry("In-World Preview Duration", "In-World Preview Duration"),
            entry("Infinite Bedrock Ores and Fluids", "Infinite Bedrock Ores and Fluids"),
            entry("JourneyMap Integration", "JourneyMap Integration"),
            entry("Emissive Machine Textures", "Emissive Machine Textures"),
            entry("Machines Have Block Entity Renderers by Default", "Machines Have Block Entity Renderers by Default"),
            entry("ME Hatch Energy Use", "ME Hatch Energy Use"),
            entry("Only Owner Can Break", "Only Owner Can Break"),
            entry("Only Owner Can Open GUI", "Only Owner Can Open GUI"),
            entry("Largest Ore Icon Scale", "Largest Ore Icon Scale"),
            entry("OP Level to Bypass Ownership", "OP Level to Bypass Ownership"),
            entry("Remove Vanilla Ore Generation", "Remove Vanilla Ore Generation"),
            entry("Damage Chance of Electric Tools", "Damage Chance of Electric Tools"),
            entry("Weather and Terrain Explosions", "Weather and Terrain Explosions"),
            entry("Tooltip Position", "Tooltip Position"),
            entry("Tungsten Steel Boiler Heat Speed", "Tungsten Steel Boiler Heat Speed"),
            entry("Tungsten Steel Boiler Max Temperature", "Tungsten Steel Boiler Max Temperature"),
            entry("UI", "UI"),
            entry("Voltage Tier of Advanced Impeller", "Voltage Tier of Advanced Impeller"),
            entry("Voltage Tier of Advanced NanoSuit", "Voltage Tier of Advanced NanoSuit"),
            entry("Voltage Tier of Advanced QuarkTech", "Voltage Tier of Advanced QuarkTech"),
            entry("Voltage Tier of Impeller", "Voltage Tier of Impeller"),
            entry("Voltage Tier of NanoSuit", "Voltage Tier of NanoSuit"),
            entry("Voltage Tier of Night Vision", "Voltage Tier of Night Vision"),
            entry("Voltage Tier of QuarkTech", "Voltage Tier of QuarkTech"),
            entry("World Generation", "World Generation"),
            entry("Xaero's Map Integration", "Xaero's Map Integration"),
            entry("Zombies Spawn with Sabers", "Zombies Spawn with Sabers"));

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
