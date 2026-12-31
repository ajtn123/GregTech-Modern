package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.bedrockfluid.BedrockFluidDefinition;
import com.gregtechceu.gtceu.common.data.GTBedrockFluids;
import com.gregtechceu.gtceu.common.data.GTOreVeins;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import com.tterrag.registrate.providers.RegistrateLangProvider;

public class IntegrationLang {

    public static void init(RegistrateLangProvider provider) {
        initRecipeViewerLang(provider);
        initWailaLikeLang(provider);
        initMinimapLang(provider);
        initOwnershipLang(provider);
    }

    /** JEI, REI */
    private static void initRecipeViewerLang(RegistrateLangProvider provider) {
        provider.add("gtceu.jei.multiblock_info", "Multiblock Info");
        provider.add("gtceu.jei.ore_processing_diagram", "Ore Processing Diagram");
        provider.add("gtceu.jei.ore_vein_diagram", "Ore Vein Diagram");
        provider.add("gtceu.jei.programmed_circuit", "Programmed Circuit Page");
        provider.add("gtceu.jei.bedrock_fluid_diagram", "Bedrock Fluid Diagram");
        provider.add("gtceu.jei.bedrock_ore_diagram", "Bedrock Ore Diagram");
        provider.add("gtceu.jei.bedrock_vein_diagram.yield", "Yield: %s");
        provider.add("gtceu.jei.bedrock_vein_diagram.depleted", "Depleted Yield: %s");
        provider.add("gtceu.jei.ore_vein_diagram.chance", "Chance: %s");
        provider.add("gtceu.jei.ore_vein_diagram.spawn_range", "Spawn Height:");
        provider.add("gtceu.jei.ore_vein_diagram.weight", "Weight: %s");
        provider.add("gtceu.jei.ore_vein_diagram.dimensions", "Dimensions:");
        for (ResourceKey<GTOreDefinition> key : GTOreVeins.ALL_KEYS) {
            Identifier id = key.identifier();
            String name = id.getPath();
            provider.add(id.toLanguageKey("ore_vein"), RegistrateLangProvider.toEnglishName(name));
        }
        LangHandler.replace(provider, "ore_vein.gtceu.oilsands", "Oil Sands");
        for (ResourceKey<BedrockFluidDefinition> key : GTBedrockFluids.ALL_KEYS) {
            Identifier id = key.identifier();
            String name = id.getPath();
            provider.add(id.toLanguageKey("bedrock_fluid"), RegistrateLangProvider.toEnglishName(name));
        }

        provider.add("gtceu.rei.group.potion_fluids", "Potion Fluids");
    }

    /** Jade */
    private static void initWailaLikeLang(RegistrateLangProvider provider) {
        provider.add("gtceu.top.working_disabled", "Working Disabled");
        provider.add("gtceu.top.energy_consumption", "Energy Use");
        provider.add("gtceu.top.energy_production", "Energy Production");
        provider.add("gtceu.top.transform_up", "§cTransform Up:§r %s → %s");
        provider.add("gtceu.top.transform_down", "§aTransform Down:§r %s → %s");
        provider.add("gtceu.top.transform_input", "§6Input:§r %s");
        provider.add("gtceu.top.transform_output", "§9Output:§r %s");
        provider.add("gtceu.top.convert_eu", "Converting §eEU§r → §cFE§r");
        provider.add("gtceu.top.convert_fe", "Converting §cFE§r → §eEU§r");
        provider.add("gtceu.top.fuel_min_consume", "Needs");
        provider.add("gtceu.top.fuel_none", "No fuel");
        provider.add("gtceu.top.invalid_structure", "Structure Incomplete");
        provider.add("gtceu.top.valid_structure", "Structure Formed");
        provider.add("gtceu.top.obstructed_structure", "Structure Obstructed");
        provider.add("gtceu.top.maintenance_fixed", "Maintenance Fine");
        provider.add("gtceu.top.maintenance_broken", "Needs Maintenance");
        provider.add("gtceu.top.maintenance.wrench", "Pipe is loose");
        provider.add("gtceu.top.maintenance.screwdriver", "Screws are loose");
        provider.add("gtceu.top.maintenance.soft_mallet", "Something is stuck");
        provider.add("gtceu.top.maintenance.hard_hammer", "Plating is dented");
        provider.add("gtceu.top.maintenance.wire_cutter", "Wires burned out");
        provider.add("gtceu.top.maintenance.crowbar", "That doesn't belong there");
        provider.add("gtceu.top.primitive_pump_production", "Production: %s mB/t");
        provider.add("gtceu.top.filter.label", "Filter:");
        provider.add("gtceu.top.link_cover.color", "Color:");
        provider.add("gtceu.top.mode.export", "Exporting");
        provider.add("gtceu.top.mode.import", "Importing");
        provider.add("gtceu.top.unit.items", "Items");
        provider.add("gtceu.top.unit.fluid_milibuckets", "mB");
        provider.add("gtceu.top.unit.fluid_buckets", "B");
        provider.add("gtceu.top.recipe_output", "Recipe Outputs:");
        provider.add("gtceu.top.item_auto_output", "Item Output: %s");
        provider.add("gtceu.top.fluid_auto_output", "Fluid Output: %s");
        provider.add("gtceu.top.auto_output", "Auto-Output");
        provider.add("gtceu.top.allow_output_input", "Allow Input");
        provider.add("gtceu.top.cable_voltage", "Voltage: ");
        provider.add("gtceu.top.cable_amperage", "Amperage: ");
        provider.add("gtceu.top.cable_overloaded", "OVERHEATING: %s%%");
        provider.add("gtceu.top.exhaust_vent_direction", "Exhaust Vent: %s");
        provider.add("gtceu.top.exhaust_vent_blocked", "Blocked");
        provider.add("gtceu.top.tick_time", "Tick Time: %s/t");
        provider.add("gtceu.top.machine_mode", "Machine Mode: ");
        provider.add("gtceu.top.stained", "Color: %s");
        provider.add("gtceu.top.buffer_not_bound", "Not Bound to a Buffer");
        provider.add("gtceu.top.buffer_bound_pos", "Bound to X: %s, Y: %s, Z: %s");
        provider.add("gtceu.top.proxies_bound", "Buffer Proxies Bound: %s");

        provider.add("gtceu.jade.energy_stored", "%d / %d EU");
        provider.add("gtceu.jade.progress_computation", "%s / %s CWU");
        provider.add("gtceu.jade.progress_sec", "%s / %s s");
        provider.add("gtceu.jade.progress_tick", "%s / %s t");
        provider.add("gtceu.jade.cleaned_this_second", "Cleaned Hazard: %s/t");
        provider.add("gtceu.jade.fluid_use", "%s mB/t");
        provider.add("gtceu.jade.amperage_use", "%s A");
        provider.add("gtceu.jade.at", " @ ");
        provider.add("gtceu.jade.remaining_charge_time", "Time until Charged: %s");
        provider.add("gtceu.jade.remaining_discharge_time", "Time until Empty: %s");
        provider.add("gtceu.jade.changes_eu_tick", "%s EU/t");
        provider.add("gtceu.jade.seconds", "%s s");
        provider.add("gtceu.jade.minutes", "%s min");
        provider.add("gtceu.jade.hours", "%s h");
        provider.add("gtceu.jade.days", "%s d");
        provider.add("gtceu.jade.years", "%s y");
        provider.add("gtceu.jade.generator.too_small", "Energy output too small!");

        provider.add("gtceu.top.energy_stored", " / %d EU");
        provider.add("gtceu.top.progress_computation", " / %s CWU");
        provider.add("gtceu.top.progress_sec", " / %s s");
        provider.add("gtceu.top.progress_tick", " / %s t");

        provider.add("gtceu.top.ldp_endpoint.is_formed", "§aPipeline Formed§r");
        provider.add("gtceu.top.ldp_endpoint.not_formed", "§cPipeline Incomplete§r");
        provider.add("gtceu.top.ldp_endpoint.io_type", "I/O Type: %s");
        provider.add("gtceu.top.ldp_endpoint.output_direction", "Output Direction: %s");
    }

    private static void initMinimapLang(RegistrateLangProvider provider) {
        provider.add("gtceu.minimap.ore_vein.depleted", "Depleted Vein");

        provider.add("message.gtceu.new_veins.amount", "Prospected %d new veins!");
        provider.add("message.gtceu.new_veins.name", "Prospected %s!");
        provider.add("button.gtceu.mark_as_depleted.name", "Mark as Depleted");
        provider.add("button.gtceu.toggle_waypoint.name", "Toggle Waypoint");

        provider.add("gtceu.journeymap.options.layers", "Prospection Layers");

        provider.add("gtceu.button.ore_veins", "Show Ore Veins");
        provider.add("gtceu.button.bedrock_fluids", "Show Bedrock Fluid Veins");
        provider.add("gtceu.button.hide_depleted", "Hide Depleted Veins");
        provider.add("gtceu.button.show_depleted", "Show Depleted Veins");
    }

    private static void initOwnershipLang(RegistrateLangProvider provider) {
        provider.add("gtceu.ownership.name.player", "Player");
        provider.add("gtceu.ownership.name.ftb", "FTB Teams");
        provider.add("gtceu.ownership.name.argonauts", "Argonauts Guild");
    }
}
