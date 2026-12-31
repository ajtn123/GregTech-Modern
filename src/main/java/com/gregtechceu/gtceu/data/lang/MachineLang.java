package com.gregtechceu.gtceu.data.lang;

import com.tterrag.registrate.providers.RegistrateLangProvider;

import static com.gregtechceu.gtceu.data.lang.LangHandler.*;

public class MachineLang {

    protected static void init(RegistrateLangProvider provider) {
        // Custom machine names
        replace(provider, "block.gtceu.steam_large_turbine", "Large Steam Turbine");
        replace(provider, "block.gtceu.gas_large_turbine", "Large Gas Turbine");
        replace(provider, "block.gtceu.plasma_large_turbine", "Large Plasma Turbine");

        // Steam machines
        replace(provider, "block.gtceu.steam_solid_boiler.bronze", "Small Steam Solid Boiler");
        replace(provider, "block.gtceu.steam_liquid_boiler.bronze", "Small Steam Liquid Boiler");

        provider.add("gtceu.machine.lp_steam_solid_boiler.tooltip", "§7An early way to get steam power");
        provider.add("gtceu.machine.hp_steam_solid_boiler.tooltip",
                "§7Faster than the Small Steam Solid Boiler");
        provider.add("gtceu.machine.lp_steam_solar_boiler.tooltip", "§7Steam power from the sun");
        provider.add("gtceu.machine.hp_steam_solar_boiler.tooltip", "§7Steam power from the sun");
        provider.add("gtceu.machine.lp_steam_liquid_boiler.tooltip", "§7A boiler running on liquids");
        provider.add("gtceu.machine.hp_steam_liquid_boiler.tooltip", "§7Faster than the Small Steam Liquid Boiler");
        provider.add("gtceu.machine.steam_boiler.heat_amount", "Heat Capacity: %s%%");

        provider.add("gtceu.machine.lp_steam_extractor.tooltip", "§7Extracting your first rubber");
        provider.add("gtceu.machine.hp_steam_extractor.tooltip", "§7Extracting your first rubber");
        provider.add("gtceu.machine.lp_steam_macerator.tooltip", "§7Macerating your ores without byproducts");
        provider.add("gtceu.machine.hp_steam_macerator.tooltip", "§7Macerating your ores without byproducts");
        provider.add("gtceu.machine.lp_steam_compressor.tooltip", "§7Compressing items");
        provider.add("gtceu.machine.hp_steam_compressor.tooltip", "§7Compressing items");
        provider.add("gtceu.machine.lp_steam_forge_hammer.tooltip", "§7Forge Hammer");
        provider.add("gtceu.machine.hp_steam_forge_hammer.tooltip", "§7Forge Hammer");
        provider.add("gtceu.machine.lp_steam_furnace.tooltip", "§7Smelting things with compressed steam");
        provider.add("gtceu.machine.hp_steam_furnace.tooltip", "§7Smelting things with compressed steam");
        provider.add("gtceu.machine.lp_steam_alloy_smelter.tooltip", "§7Combination Smelter");
        provider.add("gtceu.machine.hp_steam_alloy_smelter.tooltip", "§7Combination Smelter");
        provider.add("gtceu.machine.lp_steam_rock_crusher.tooltip",
                "§7Place water and lava horizontally adjacent");
        provider.add("gtceu.machine.hp_steam_rock_crusher.tooltip",
                "§7Place water and lava horizontally adjacent");
        provider.add("gtceu.machine.steam_miner.tooltip", "§7Mines ores below the miner!");

        provider.add("gtceu.machine.combustion_generator.tooltip", "§7Requires flammable liquids");
        provider.add("gtceu.machine.steam_turbine.tooltip", "§7Converts steam into EU");
        provider.add("gtceu.machine.gas_turbine.tooltip", "§7Requires flammable gases");

        provider.add("gtceu.machine.block_breaker.tooltip",
                "§7Mines the block in front of it and collects the drops");
        provider.add("gtceu.machine.block_breaker.speed_bonus", "§eSpeed Bonus: §f%d%%");

        provider.add("gtceu.machine.boiler.info.heating.up", "§cHeating§r");
        provider.add("gtceu.machine.boiler.info.cooling.down", "§9Cooling§r");
        provider.add("gtceu.machine.boiler.info.production.data", "Producing %s mB/t");

        ///////////////////////////////////////////////////
        // Standard Machines //
        // Ones done with more unique tooltips are first /
        ///////////////////////////////////////////////////

        provider.add("gtceu.machine.lv_macerator.tooltip", "§7Shredding your ores without byproducts");
        provider.add("gtceu.machine.mv_macerator.tooltip", "§7Shredding your ores without byproducts");
        provider.add("gtceu.machine.hv_macerator.tooltip", "§7Shredding your ores with byproducts");
        provider.add("gtceu.machine.ev_macerator.tooltip", "§7Shredding your ores with byproducts");
        provider.add("gtceu.machine.iv_macerator.tooltip", "§7Blend-O-Matic 9001");
        provider.add("gtceu.machine.luv_macerator.tooltip", "§7Blend-O-Matic 9002");
        provider.add("gtceu.machine.zpm_macerator.tooltip", "§7Blend-O-Matic 9003");
        provider.add("gtceu.machine.uv_macerator.tooltip", "§7Shape Eliminator");

        provider.add("gtceu.machine.lv_centrifuge.tooltip", "§7Separating molecules");
        provider.add("gtceu.machine.mv_centrifuge.tooltip", "§7Separating molecules");
        provider.add("gtceu.machine.hv_centrifuge.tooltip", "§7Separating molecules");
        provider.add("gtceu.machine.ev_centrifuge.tooltip", "§7Molecular Separator");
        provider.add("gtceu.machine.iv_centrifuge.tooltip", "§7Molecular Cyclone");
        provider.add("gtceu.machine.luv_centrifuge.tooltip", "§7Molecular Cyclone");
        provider.add("gtceu.machine.zpm_centrifuge.tooltip", "§7Molecular Cyclone");
        provider.add("gtceu.machine.uv_centrifuge.tooltip", "§7Molecular Tornado");

        provider.add("gtceu.machine.lv_laser_engraver.tooltip", "§7Don't look directly at the laser");
        provider.add("gtceu.machine.mv_laser_engraver.tooltip", "§7Don't look directly at the laser");
        provider.add("gtceu.machine.hv_laser_engraver.tooltip", "§7Don't look directly at the laser");
        provider.add("gtceu.machine.ev_laser_engraver.tooltip", "§7Don't look directly at the laser");
        provider.add("gtceu.machine.iv_laser_engraver.tooltip", "§7With the power of 2.04 MW");
        provider.add("gtceu.machine.luv_laser_engraver.tooltip", "§7With the power of 8.16 MW");
        provider.add("gtceu.machine.zpm_laser_engraver.tooltip", "§7With the power of 32.64 MW");
        provider.add("gtceu.machine.uv_laser_engraver.tooltip", "§7Exact Photon Cannon");

        provider.add("gtceu.machine.lv_thermal_centrifuge.tooltip", "§7Separating ores more precisely");
        provider.add("gtceu.machine.mv_thermal_centrifuge.tooltip", "§7Separating ores more precisely");
        provider.add("gtceu.machine.hv_thermal_centrifuge.tooltip", "§7Separating ores more precisely");
        provider.add("gtceu.machine.ev_thermal_centrifuge.tooltip", "§7Separating ores more precisely");
        provider.add("gtceu.machine.iv_thermal_centrifuge.tooltip", "§7Blaze Sweatshop T-6350");
        provider.add("gtceu.machine.luv_thermal_centrifuge.tooltip", "§7Blaze Sweatshop T-6351");
        provider.add("gtceu.machine.zpm_thermal_centrifuge.tooltip", "§7Blaze Sweatshop T-6352");
        provider.add("gtceu.machine.uv_thermal_centrifuge.tooltip", "§7Fire Cyclone");

        provider.add("gtceu.machine.lv_electrolyzer.tooltip", "§7Electrolyzing molecules");
        provider.add("gtceu.machine.mv_electrolyzer.tooltip", "§7Electrolyzing molecules");
        provider.add("gtceu.machine.hv_electrolyzer.tooltip", "§7Electrolyzing molecules");
        provider.add("gtceu.machine.ev_electrolyzer.tooltip", "§7Electrolyzing molecules");
        provider.add("gtceu.machine.iv_electrolyzer.tooltip", "§7Molecular Disintegrator E-4906");
        provider.add("gtceu.machine.luv_electrolyzer.tooltip", "§7Molecular Disintegrator E-4907");
        provider.add("gtceu.machine.zpm_electrolyzer.tooltip", "§7Molecular Disintegrator E-4908");
        provider.add("gtceu.machine.uv_electrolyzer.tooltip", "§7Atomic Ionizer");

        provider.add("gtceu.machine.lv_lathe.tooltip", "§7Produces rods more efficiently");
        provider.add("gtceu.machine.mv_lathe.tooltip", "§7Produces rods more efficiently");
        provider.add("gtceu.machine.hv_lathe.tooltip", "§7Produces rods more efficiently");
        provider.add("gtceu.machine.ev_lathe.tooltip", "§7Produces rods more efficiently");
        provider.add("gtceu.machine.iv_lathe.tooltip", "§7Turn-O-Matic L-5906");
        provider.add("gtceu.machine.luv_lathe.tooltip", "§7Turn-O-Matic L-5907");
        provider.add("gtceu.machine.zpm_lathe.tooltip", "§7Turn-O-Matic L-5908");
        provider.add("gtceu.machine.uv_lathe.tooltip", "§7Rotation Grinder");

        provider.add("gtceu.machine.lv_ore_washer.tooltip", "§7Getting more byproducts from your ores");
        provider.add("gtceu.machine.mv_ore_washer.tooltip", "§7Getting more byproducts from your ores");
        provider.add("gtceu.machine.hv_ore_washer.tooltip", "§7Getting more byproducts from your ores");
        provider.add("gtceu.machine.ev_ore_washer.tooltip", "§7Getting more byproducts from your ores");
        provider.add("gtceu.machine.iv_ore_washer.tooltip", "§7Repurposed Laundry-Washer I-360");
        provider.add("gtceu.machine.luv_ore_washer.tooltip", "§7Repurposed Laundry-Washer I-361");
        provider.add("gtceu.machine.zpm_ore_washer.tooltip", "§7Repurposed Laundry-Washer I-362");
        provider.add("gtceu.machine.uv_ore_washer.tooltip", "§7Miniature Car Wash");

        standardTooltips(provider, "gtceu.machine",
                "electric_furnace",
                "Not like using a Commodore 64",
                "Electron Excitement Processor",
                "Atom Stimulator");

        standardTooltips(provider, "gtceu.machine",
                "alloy_smelter",
                "High-tech combination smelter",
                "Alloy Integrator",
                "Metal Amalgamator");

        standardTooltips(provider, "gtceu.machine",
                "arc_furnace",
                "Who needs a blast furnace?",
                "Discharge Heater",
                "Short Circuit Heater");

        standardTooltips(provider, "gtceu.machine",
                "assembler",
                "Avengers, Assemble!",
                "NOT a Crafting Table",
                "Assembly Constructor");

        standardTooltips(provider, "gtceu.machine",
                "autoclave",
                "Crystallizing your dusts",
                "Pressure Cooker",
                "Encumbrance Unit");

        standardTooltips(provider, "gtceu.machine",
                "bender",
                "Boo, he's bad! We want BENDER!!!",
                "Shape Distorter",
                "Matter Deformer");

        standardTooltips(provider, "gtceu.machine",
                "brewery",
                "Compact and efficient potion brewing",
                "Brewing your drinks",
                "Brew Rusher");

        standardTooltips(provider, "gtceu.machine",
                "canner",
                "Puts things into and out of containers",
                "Can Operator",
                "Can Actuator");

        standardTooltips(provider, "gtceu.machine",
                "chemical_bath",
                "Bathing ores in chemicals to separate them",
                "Chemical Soaker",
                "Chemical Dunktron");

        standardTooltips(provider, "gtceu.machine",
                "chemical_reactor",
                "Letting chemicals react with each other",
                "Chemical Performer",
                "Reaction Catalyzer");

        standardTooltips(provider, "gtceu.machine",
                "compressor",
                "Compress-O-Matic C77",
                "Singularity Condenser",
                "Matter Constrictor");

        standardTooltips(provider, "gtceu.machine",
                "cutter",
                "Slice and dice",
                "Matter Cleaver",
                "Object Divider");

        standardTooltips(provider, "gtceu.machine",
                "distillery",
                "Extracting the most relevant parts of fluids",
                "Condensation Separator",
                "Fraction Splitter");

        standardTooltips(provider, "gtceu.machine",
                "electromagnetic_separator",
                "Separating the magnetic ores from the rest",
                "EM Categorizer",
                "EMF Dispeller");

        standardTooltips(provider, "gtceu.machine",
                "extractor",
                "Dejuicer-Device of Doom - D123",
                "Vacuum Extractinator",
                "Liquefying Sucker");

        standardTooltips(provider, "gtceu.machine",
                "extruder",
                "Universal machine for metalworking",
                "Material Displacer",
                "Shape Driver");

        standardTooltips(provider, "gtceu.machine",
                "fermenter",
                "Fermenting fluids",
                "Fermentation Hastener",
                "Respiration Controller");

        standardTooltips(provider, "gtceu.machine",
                "fluid_heater",
                "Heating up your fluids",
                "Heat Infuser",
                "Thermal Imbuer");

        standardTooltips(provider, "gtceu.machine",
                "fluid_solidifier",
                "Cools fluids down to form solids",
                "Not an Ice Machine",
                "Fluid Petrificator");

        standardTooltips(provider, "gtceu.machine",
                "forge_hammer",
                "Stop, Hammertime!",
                "Plate Forger",
                "Impact Modulator");

        standardTooltips(provider, "gtceu.machine",
                "forming_press",
                "Imprinting images into things",
                "Object Layerer",
                "Surface Shifter");

        standardTooltips(provider, "gtceu.machine",
                "mixer",
                "Will it blend?",
                "Matter Organizer",
                "Material Homogenizer");

        standardTooltips(provider, "gtceu.machine",
                "packer",
                "Puts things into and grabs things out of boxes",
                "Boxinator",
                "Amazon Warehouse");

        standardTooltips(provider, "gtceu.machine",
                "polarizer",
                "Bipolarizing your magnets",
                "Magnetism Inducer",
                "Magnetic Field Rearranger");

        standardTooltips(provider, "gtceu.machine",
                "sifter",
                "Stay calm and keep sifting",
                "Sponsored by TFC",
                "Pulsation Filter");

        standardTooltips(provider, "gtceu.machine",
                "wiremill",
                "Produces wires more efficiently",
                "Ingot Elongator",
                "Wire Transfigurator");

        standardTooltips(provider, "gtceu.machine",
                "circuit_assembler",
                "Pick-n-Place all over the place",
                "Electronics Manufacturer",
                "Computation Factory");

        standardTooltips(provider, "gtceu.machine",
                "mass_fabricator",
                "UU Matter × Fabrication Squared",
                "Genesis Factory",
                "Existence Initiator");

        standardTooltips(provider, "gtceu.machine",
                "replicator",
                "Producing the purest of elements",
                "Matter Paster",
                "Elemental Composer");

        standardTooltips(provider, "gtceu.machine",
                "scanner",
                "Scans materials and other things",
                "Anomaly Detector",
                "Electron Microscope");

        provider.add("gtceu.creative_tooltip.1", "§7You just need");
        provider.add("gtceu.creative_tooltip.2", " Creative Mode");
        provider.add("gtceu.creative_tooltip.3", "§7 to use this");
        provider.add("gtceu.machine.hull.tooltip",
                "§7You just need §5I§dm§4a§cg§ei§an§ba§3t§7i§1o§5n§7 to use this");
        provider.add("gtceu.battery_buffer.average_input", "Average Input: %s EU/t");
        provider.add("gtceu.battery_buffer.average_output", "Average Output: %s EU/t");
        provider.add("gtceu.machine.transformer.description", "§7Transforms energy between voltage tiers");
        provider.add("gtceu.machine.transformer.tooltip_tool_usage",
                "Starts as §fTransform Down§7, use a screwdriver to change it");
        provider.add("gtceu.machine.transformer.tooltip_transform_down",
                "§aTransform Down: §f%d A %s EU/t (%s§f) → %d A %s EU/t (%s§f)");
        provider.add("gtceu.machine.transformer.message_transform_down",
                "Transforming Down · In: %s EU/t %d A · Out: %s EU/t %d A");
        provider.add("gtceu.machine.transformer.tooltip_transform_up",
                "§cTransform Up: §f%d A %s EU/t (%s§f) → %d A %s EU/t (%s§f)");
        provider.add("gtceu.machine.transformer.message_transform_up",
                "Transforming Up · In: %s EU/t %d A · Out: %s EU/t %d A");

        provider.add("gtceu.machine.diode.message", "Max Amperage: %s A");
        provider.add("gtceu.machine.diode.tooltip_tool_usage",
                "Right-click with a soft mallet to change the amperage");
        provider.add("gtceu.machine.diode.tooltip_general",
                "§7Allows energy flow in one direction and limits the amperage");
        provider.add("gtceu.machine.diode.tooltip_starts_at", "Starts at §f1 A§7, use a soft mallet to change it");
        provider.add("gtceu.machine.pump.tooltip", "§7The best way to empty oceans!");
        provider.add("gtceu.machine.pump.tooltip_buckets", "§f1000 mB§7 every §f%d ticks");
        provider.add("gtceu.machine.item_collector.gui.collect_range",
                "§7Collect within an area of §f%sx%s§7 blocks");
        provider.add("gtceu.machine.item_collector.tooltip", "§7Collects items around itself");
        provider.add("gtceu.machine.quantum_chest.tooltip", "§7Better than Storage Drawers");
        provider.add("gtceu.machine.quantum_chest.items_stored", "Item Amount:");
        provider.add("gtceu.machine.quantum_tank.tooltip", "§7Compact place to store all your fluids");

        provider.add("gtceu.machine.buffer.tooltip", "§7A small buffer to store items and fluids");
        // Gas Collector
        provider.add("gtceu.machine.lv_gas_collector.tooltip",
                "§7Collects gas from the air depending on the dimension");
        provider.add("gtceu.machine.mv_gas_collector.tooltip",
                "§7Collects gas from the air depending on the dimension");
        provider.add("gtceu.machine.hv_gas_collector.tooltip",
                "§7Collects gas from the air depending on the dimension");
        provider.add("gtceu.machine.ev_gas_collector.tooltip",
                "§7Collects gas from the air depending on the dimension");
        provider.add("gtceu.machine.iv_gas_collector.tooltip",
                "§7Collects gas from the atmosphere depending on the dimension");
        provider.add("gtceu.machine.luv_gas_collector.tooltip",
                "§7Collects gas from the atmosphere depending on the dimension");
        provider.add("gtceu.machine.zpm_gas_collector.tooltip",
                "§7Collects gas from the atmosphere depending on the dimension");
        provider.add("gtceu.machine.uv_gas_collector.tooltip",
                "§7Collects gas from the solar system depending on the dimension");
        provider.add("gtceu.machine.uhv_gas_collector.tooltip",
                "§7Collects gas from the solar system depending on the dimension");
        provider.add("gtceu.machine.uev_gas_collector.tooltip",
                "§7Collects gas from the solar system depending on the dimension");
        provider.add("gtceu.machine.uiv_gas_collector.tooltip",
                "§7Collects gas from the solar system depending on the dimension");
        provider.add("gtceu.machine.uxv_gas_collector.tooltip",
                "§7Collects gas from the solar system depending on the dimension");
        provider.add("gtceu.machine.opv_gas_collector.tooltip",
                "§7Collects gas from the universe depending on the dimension");
        // Rock Breaker
        provider.add("gtceu.machine.lv_rock_crusher.tooltip", "§7Place water and lava horizontally adjacent");
        provider.add("gtceu.machine.mv_rock_crusher.tooltip", "§7Place water and lava horizontally adjacent");
        provider.add("gtceu.machine.hv_rock_crusher.tooltip", "§7Place water and lava horizontally adjacent");
        provider.add("gtceu.machine.ev_rock_crusher.tooltip", "§7Place water and lava horizontally adjacent");
        provider.add("gtceu.machine.iv_rock_crusher.tooltip", "§7Cryogenic Magma Solidifier R-8200");
        provider.add("gtceu.machine.luv_rock_crusher.tooltip", "§7Cryogenic Magma Solidifier R-9200");
        provider.add("gtceu.machine.zpm_rock_crusher.tooltip", "§7Cryogenic Magma Solidifier R-10200");
        provider.add("gtceu.machine.uv_rock_crusher.tooltip", "§7Volcanic Formation Chamber");
        provider.add("gtceu.machine.uhv_rock_crusher.tooltip", "§7Volcanic Formation Chamber");
        provider.add("gtceu.machine.uev_rock_crusher.tooltip", "§7Volcanic Formation Chamber");
        provider.add("gtceu.machine.uiv_rock_crusher.tooltip", "§7Volcanic Formation Chamber");
        provider.add("gtceu.machine.uxv_rock_crusher.tooltip", "§7Volcanic Formation Chamber");
        provider.add("gtceu.machine.opv_rock_crusher.tooltip", "§7Volcanic Formation Chamber");
        // Fisher
        provider.add("gtceu.machine.fisher.tooltip", "§7Costs string to fish, one each time");
        provider.add("gtceu.machine.fisher.speed", "§7Catches something every §f%d ticks");
        provider.add("gtceu.machine.fisher.requirement",
                "§7Requires a §f%dx%d§7 centered square of water directly below");
        // World Accelerator
        provider.add("gtceu.machine.world_accelerator.description",
                "Accelerates nearby blocks in one of two modes: §fBlock Entity§7 or §fRandom Tick§7. Use a screwdriver to change the mode.");
        provider.add("gtceu.machine.world_accelerator.working_area", "§bWorking Area:");
        provider.add("gtceu.machine.world_accelerator.working_area_tile",
                "§7  Block Entity Mode: §fAdjacent Blocks");
        provider.add("gtceu.machine.world_accelerator.working_area_random", "§7  Random Tick Mode: §f%dx%d");
        provider.add("gtceu.machine.world_accelerator.mode_tile", "Block Entity Mode");
        provider.add("gtceu.machine.world_accelerator.mode_entity", "Random Tick Mode");

        // Forming Press
        provider.add("gtceu.forming_press.naming.press", "§oNamed Press");
        provider.add("gtceu.forming_press.naming.to_name", "§oItem to Name");
        provider.add("gtceu.forming_press.naming.named", "§oNamed Item");

        // Scanner
        provider.add("gtceu.scanner.copy_stick_from", "§oStick to Copy");
        provider.add("gtceu.scanner.copy_stick_empty", "§oEmpty Stick");
        provider.add("gtceu.scanner.copy_stick_to", "§oCopy of Stick");

        // rotor/tool recipes
        provider.add("gtceu.auto_decomp.rotor", "Turbine Rotor");
        provider.add("gtceu.auto_decomp.tool", "Non-electric tool");

        // HPCA Components
        provider.add("gtceu.machine.hpca.empty_component.tooltip", "Just for filling space");
        provider.add("gtceu.machine.hpca.heat_sink_component.tooltip", "Free cooling! Is anything free?");
        provider.add("gtceu.machine.hpca.active_cooler_component.tooltip", "Less free, more effective cooling");
        provider.add("gtceu.machine.hpca.computation_component.tooltip", "Baby's first computation");
        provider.add("gtceu.machine.hpca.advanced_computation_component.tooltip", "Computation big leagues");
        provider.add("gtceu.machine.hpca.bridge_component.tooltip",
                "So that's where the \"Array\" in HPCA comes from");

        provider.add("gtceu.machine.hpca.computation_component.damaged.name",
                "Damaged HPCA Computation Component");
        provider.add("gtceu.machine.hpca.computation_component.damaged.tooltip", "Free recyclable materials");
        provider.add("gtceu.machine.hpca.advanced_computation_component.damaged.name",
                "Damaged HPCA Advanced Computation Component");
        provider.add("gtceu.machine.hpca.advanced_computation_component.damaged.tooltip",
                "It only cost an arm and a leg");

        provider.add("gtceu.machine.hpca.component_general.upkeep_eut", "§eUpkeep Energy: §f%d EU/t");
        provider.add("gtceu.machine.hpca.component_general.max_eut", "§6Max Energy: §f%d EU/t");
        provider.add("gtceu.machine.hpca.component_type.cooler_passive", "§bCooler Type: §fPassive");
        provider.add("gtceu.machine.hpca.component_type.cooler_active", "§bCooler Type: §fActive");
        provider.add("gtceu.machine.hpca.component_type.cooler_cooling", "§aProvides: §f%d cooling");
        provider.add("gtceu.machine.hpca.component_type.cooler_active_coolant",
                "§cRequires up to: §f%d mB/t %s");
        provider.add("gtceu.machine.hpca.component_type.computation_cwut", "§9Computation: §f%d CWU/t");
        provider.add("gtceu.machine.hpca.component_type.computation_cooling", "§cRequires up to: §f%d cooling");
        provider.add("gtceu.machine.hpca.component_type.bridge",
                "Allows the §fHPCA§7 to connect to §fNetwork Switches");
        provider.add("gtceu.machine.hpca.component_type.damaged", "Can be damaged by HPCA overheating!");

        multiLang(provider, "gtceu.machine.electric_blast_furnace.tooltip",
                "For every §f900 K§7 above the recipe temperature, the energy use is multiplied by §f95%%§7 before overclocking",
                "For every §f1800 K§7 above the recipe temperature, one overclock becomes §f100%% efficient§7 (perfect overclock)",
                "§7Each voltage tier above §bMV§7 raises the temperature by §f100 K");

        provider.add("gtceu.machine.coke_oven_hatch.tooltip", "§7Allows automation access for the Coke Oven.");

        provider.add("gtceu.machine.canner.jei_description",
                "You can fill and empty any fluid containers with the Fluid Canner (for example, buckets or fluid cells)");

        provider.add("gtceu.machine.large_combustion_engine.tooltip.boost_regular",
                "Supply §f1 mB/t§7 of §boxygen§7 to produce up to §f%s EU/t§7 at §f2x§7 fuel consumption");
        provider.add("gtceu.machine.large_combustion_engine.tooltip.boost_extreme",
                "Supply §f4 mB/t§7 of §9liquid oxygen§7 to produce up to §f%s EU/t§7 at §f2x§7 fuel consumption");

        provider.add("gtceu.machine.fusion_reactor.capacity", "§cEnergy Capacity: §f%s EU");
        provider.add("gtceu.machine.fusion_reactor.overclocking",
                "§7Overclocks double the energy use and halve the duration");
        // Miner
        provider.add("gtceu.machine.miner.tooltip", "§7Mines ores below the miner! Starts with a §f%sx%s§7 area");
        provider.add("gtceu.machine.miner.per_block", "§7Takes §f%d s§7 per block");
        provider.add("gtceu.machine.miner.multi.modes", "Has Silk Touch and chunk-aligned modes");
        provider.add("gtceu.machine.miner.multi.production",
                "Produces §f3x§7 as much crushed ore as a §fMacerator");
        provider.add("gtceu.machine.miner.fluid_usage", "Uses §f%d mB/t§7 of §f%s§7, doubled per overclock");
        provider.add("gtceu.machine.miner.multi.description",
                "A multiblock mining machine that covers a large area and produces huge quantities of ore");
        provider.add("gtceu.machine.miner.radius", "Radius: %d");
        provider.add("gtceu.machine.miner.chunkradius", "Chunk Radius: %d");
        provider.add("gtceu.machine.miner.progress", "Progress: %d / %d");

        provider.add("gtceu.machine.fluid_drilling_rig.description",
                "§7Drills fluids from veins under bedrock.");
        provider.add("gtceu.machine.fluid_drilling_rig.production",
                "§eProduction Multiplier: §f%dx, %fx overclocked");
        provider.add("gtceu.machine.fluid_drilling_rig.depletion", "§bDepletion Rate: §f%s%%");

        provider.add("gtceu.machine.bedrock_ore_miner.description", "§7Drills ores from veins under bedrock.");
        provider.add("gtceu.machine.bedrock_ore_miner.production",
                "§eProduction Multiplier: §f%dx, %fx overclocked");
        provider.add("gtceu.machine.bedrock_ore_miner.depletion", "§bDepletion Rate: §f%s%%");

        // Cleanroom
        multiLang(provider, "gtceu.machine.cleanroom.tooltip",
                "§7Place machines inside to run cleanroom recipes",
                "Uses §f15/16 A§7 at its voltage tier when dirty and §f3/16 A§7 when clean, but at least §f8 EU/t",
                "§7Overclocking increases cleaning per cycle",
                "§bSize: §f5x5x5 to 15x15x15",
                "Requires §fFilter Casings§7 in the ceiling, excluding the edges",
                "Accepts up to §ffour doors§7! Remains clean when a door is open.",
                "§7Generators, mufflers, drills and primitive machines are too dirty for the cleanroom!",
                "Send power through §fhulls§7 or §fdiodes§7 in the walls");
        provider.add("gtceu.machine.cleanroom.tooltip.hold_ctrl",
                "§7Hold Ctrl to show more structure info");
        provider.add("gtceu.machine.cleanroom.tooltip.ae2.channels",
                "Send up to §f8 AE2 channels§7 through §fhulls§7 in the walls");
        provider.add("gtceu.machine.cleanroom.tooltip.ae2.no_channels",
                "Send §aAE2 networks§7 through §fhulls§7 in the walls");
        provider.add("gtceu.multiblock.cleanroom.clean_state", "Status: §aCLEAN");
        provider.add("gtceu.multiblock.cleanroom.dirty_state", "Status: §4CONTAMINATED");
        provider.add("gtceu.multiblock.cleanroom.clean_amount", "§fCleanliness: %s%%");
        multilineLang(provider, "gtceu.multiblock.dimensions", "Dimensions: \n" +
                "  §c§lWidth§r: %s, §a§lHeight§r: %s, §9§lDepth§r: %s");

        multiLang(provider, "gtceu.machine.charcoal_pile.tooltip",
                "Turns logs into §acharcoal§7 when §cignited§7",
                "§7Right-click with a fire-starting item to start",
                "Pyrolysis occurs in a space of up to §b9x6x9§7 beneath",
                "Logs must not be exposed to §eair§7!");
        multilineLang(provider, "gtceu.multiblock.charcoal_pile.description",
                "Converts logs into Brittle Charcoal in a 9x6x9 area beneath it.\n\nThe floor of the pit must be made from bricks, and any ground-related block can be used for the walls and roof. No air can be inside the pit.\n\nLarger pits take longer to process logs, but are more efficient");

        provider.add("gtceu.multiblock.central_monitor.low_power", "Low Power");
        provider.add("gtceu.multiblock.central_monitor.height", "Screen Height:");
        provider.add("gtceu.multiblock.central_monitor.width", "Screen Width: %d");
        provider.add("gtceu.multiblock.central_monitor.height_modify", "Modify Height: %d");
        multiLang(provider, "gtceu.multiblock.central_monitor.tooltip",
                "Monitors machines proxied by the Digital Interface Cover. You can easily monitor the fluids, items, energy and states of machines proxied in the energy network.",
                "The screen of the Central Monitor can be built from 3x2 to %dx%d (width x height).",
                "The default height is 3. You can adjust the screen height in the GUI before the structure is formed.",
                "Energy Use: %d EU/t for each screen");
        multiLang(provider, "gtceu.multiblock.monitor_screen.tooltip",
                "Right-click with a screwdriver to open the GUI",
                "The proxy mode of the Digital Interface Cover can delegate a machine's capabilities and GUI. (Yes, you can connect pipes directly to the screen.)",
                "The screen also supports plugins.");

        provider.add("gtceu.multiblock.steam_grinder.description",
                "A multiblock Macerator of the Steam Age. Requires at least 14 Steam Machine Casings to form. Cannot use normal input or output buses, nor fluid hatches other than the Steam Hatch.");
        provider.add("gtceu.multiblock.steam.low_steam", "Not enough steam to run!");
        provider.add("gtceu.multiblock.steam.steam_stored", "Steam: %s / %s mB");
        provider.add("gtceu.multiblock.steam.duration_modifier",
                "Takes §f1.5x§7 the base duration to process, not affected by the number of items");
        provider.add("gtceu.machine.steam.steam_hatch.tooltip", "§eAccepted Fluid: §fSteam");
        provider.add("gtceu.machine.steam_bus.tooltip", "§7Does not work with non-steam multiblocks");
        provider.add("gtceu.multiblock.steam_oven.description",
                "A Multi Smelter of the Steam Age. Requires at least six Steam Machine Casings to form. Cannot use normal input or output buses, nor fluid hatches other than the Steam Hatch. The Steam Hatch must be on the bottom layer, no more than one.");
        provider.add("gtceu.multiblock.require_steam_parts", "Requires Steam Hatches and Buses!");

        provider.add("gtceu.multiblock.title", "Multiblock Pattern");
        // Misc multiblock descriptions
        provider.add("gtceu.multiblock.primitive_blast_furnace.bronze.description",
                "The Primitive Blast Furnace (PBF) is a multiblock structure used for cooking steel in the early game. Although not very fast, it will provide you with steel for your first setups.");
        provider.add("gtceu.multiblock.coke_oven.description",
                "The Coke Oven is a multiblock structure used for getting coke and creosote in the early game. It doesn't require fuel and has an internal tank of 32000 mB for creosote. Its inventory can be accessed via its Coke Oven Hatch.");
        provider.add("gtceu.multiblock.vacuum_freezer.description",
                "The Vacuum Freezer is a multiblock structure mainly used for freezing hot ingots into regular ingots. However, it can also freeze other substances, such as water.");
        provider.add("gtceu.multiblock.implosion_compressor.description",
                "The Implosion Compressor is a multiblock structure that uses explosives to turn gem dusts into their corresponding gems.");
        provider.add("gtceu.multiblock.pyrolyse_oven.description",
                "The Pyrolyse Oven is a multiblock structure used for turning logs into charcoal and creosote oil, or ash and heavy oil.");
        provider.add("gtceu.multiblock.cracker.description",
                "The Cracker is a multiblock structure used for turning light and heavy fuel into their cracked variants.");
        provider.add("gtceu.multiblock.large_combustion_engine.description",
                "The Large Combustion Engine is a multiblock structure that acts as a Combustion Generator for EV power.");
        provider.add("gtceu.multiblock.extreme_combustion_engine.description",
                "The Extreme Combustion Engine is a multiblock structure that acts as a Combustion Generator for IV power.");
        provider.add("gtceu.multiblock.distillation_tower.description",
                "The Distillation Tower is a multiblock structure used for distilling the various types of oil and some of their byproducts. Each layer must have exactly one output hatch, starting from the second one. The bottom layer can output items and insert fluids in any position.");
        provider.add("gtceu.multiblock.electric_blast_furnace.description",
                "The Electric Blast Furnace (EBF) is a multiblock structure used for smelting alloys, cooking metals and refining ores. It is required for obtaining high-tier alloys and metals, such as aluminium, stainless steel, titanium, and naquadah alloy.");
        provider.add("gtceu.multiblock.multi_furnace.description",
                "The Multi Smelter is a multiblock structure used for smelting massive amounts of items at once. Different tiers of coils provide a speed boost and energy efficiency gain. 32 is the base value of items smelted per operation, and can be multiplied by using higher-tier coils.");
        provider.add("gtceu.multiblock.large_boiler.description",
                "Large Boilers are multiblocks that generate steam from an energy source and water. The energy source is either any solid fuel with a burn time, or a diesel or semi-fluid fuel. Can be throttled back in increments of 5%% to reduce steam output and fuel consumption.");
        provider.add("gtceu.multiblock.large_turbine.description",
                "Large Turbines are multiblocks that generate power from steam, gases and plasma by having them spin the turbine's rotor. Energy output is based on the rotor's efficiency and the current speed of the turbine. Gearbox casings are used in the center of the structure.");
        provider.add("gtceu.multiblock.assembly_line.description",
                "The Assembly Line is a large multiblock structure consisting of 5 to 16 \"slices\". In theory, it's a large Assembling Machine, used for creating advanced crafting components.");
        provider.add("gtceu.multiblock.luv_fusion_reactor.description",
                "§7The Fusion Reactor MK I is a large multiblock structure used for fusing elements into heavier ones. It can only use LuV, ZPM and UV energy hatches. Each hatch increases its buffer by 10,000,000 EU, up to a maximum of 160,000,000 EU.");
        provider.add("gtceu.multiblock.zpm_fusion_reactor.description",
                "§7The Fusion Reactor MK II is a large multiblock structure used for fusing elements into heavier ones. It can only use ZPM and UV energy hatches. Each hatch increases its buffer by 20,000,000 EU, up to a maximum of 320,000,000 EU.");
        provider.add("gtceu.multiblock.uv_fusion_reactor.description",
                "§7The Fusion Reactor MK III is a large multiblock structure used for fusing elements into heavier ones. It can only use UV energy hatches. Each hatch increases its buffer by 40,000,000 EU, up to a maximum of 640,000,000 EU.");
        provider.add("gtceu.multiblock.fusion_reactor.heat", "Heat: %s EU");
        provider.add("gtceu.multiblock.fusion_reactor.stored", "Stored: %s EU");
        provider.add("gtceu.multiblock.fusion_reactor.capacity", "Capacity: %s EU");
        provider.add("gtceu.multiblock.large_chemical_reactor.description",
                "The Large Chemical Reactor performs chemical reactions at 100%% energy efficiency. Overclocks multiply both speed and energy use by 4. The multiblock requires exactly one Cupronickel Coil Block, which must be placed adjacent to the PTFE Pipe Casing located in the center.");
        // Primitive pump
        provider.add("gtceu.multiblock.primitive_water_pump.description",
                "The Primitive Water Pump is a pre-Steam Age multiblock that collects water every 20 ticks, depending on the biome it is in. It can use a Pump Hatch or a ULV or LV Output Hatch, and gives more water per tier of the hatch. The formula is: Biome Coefficient × Hatch Multiplier");
        multilineLang(provider, "gtceu.multiblock.primitive_water_pump.extra1",
                "Biome Coefficient:\n  Ocean, River: 50 mB/t\n  Swamp: 40 mB/t\n  Jungle: 17.5 mB/t\n  Snowy: 15 mB/t\n  Plains, Forest: 12.5 mB/t\n  Taiga: 8.75 mB/t\n  Beach: 8.5 mB/t\n  Other: 5 mB/t");
        multilineLang(provider, "gtceu.multiblock.primitive_water_pump.extra2",
                "Hatch Multipliers:\n  Pump Hatch: 1x\n  ULV Output Hatch: 2x\n  LV Output Hatch: 4x\n\nWhile it rains in the pump's biome, the total water production is increased by 50%%.");

        // Parallel
        provider.add("gtceu.multiblock.parallelizable.tooltip", "§7Can parallelize with Parallel Control Hatches");

        provider.add("gtceu.machine.parallel_hatch_mk5.tooltip", "§7Allows running up to 4 recipes in parallel");
        provider.add("gtceu.machine.parallel_hatch_mk6.tooltip", "§7Allows running up to 16 recipes in parallel");
        provider.add("gtceu.machine.parallel_hatch_mk7.tooltip", "§7Allows running up to 64 recipes in parallel");
        provider.add("gtceu.machine.parallel_hatch_mk8.tooltip",
                "§7Allows running up to 256 recipes in parallel");
        // Hatch Limits - Mostly for GCYM Multiblocks that are Hardcoded into GTCEU
        provider.add("gtceu.multiblock.exact_hatch_1.tooltip", "§fAccepts exactly §6one§f energy hatch");
        // More tooltips
        provider.add("gtceu.machine.primitive_pump.tooltip", "§7Endervoir at Home");
        provider.add("gtceu.machine.primitive_blast_furnace.bronze.tooltip", "Making your first steel");
        provider.add("gtceu.machine.electric_blast_furnace.tooltip", "§7Where's the electric smoker?");
        provider.add("gtceu.machine.vacuum_freezer.tooltip", "§7Aluminium Ice Box");
        provider.add("gtceu.machine.implosion_compressor.tooltip", "§7The only machine you want to go boom");
        provider.add("gtceu.machine.pyrolyse_oven.tooltip", "§7Electric Coke Oven");
        provider.add("gtceu.machine.pyrolyse_oven.tooltip.1",
                "§6Cupronickel§7 coils are §f25%%§7 slower. Every coil after §bkanthal§7 increases speed by §f50%%§7.");
        provider.add("gtceu.machine.distillation_tower.tooltip", "§7Fluid Refinery");
        provider.add("gtceu.machine.multi_smelter.tooltip", "§7Just like the oven at home");
        provider.add("gtceu.machine.large_combustion_engine.tooltip", "§7Fuel Ignition Chamber");
        provider.add("gtceu.machine.extreme_combustion_engine.tooltip", "§7Extreme Chemical Energy Releaser");
        provider.add("gtceu.machine.cracker.tooltip", "§7Makes oil useful");
        provider.add("gtceu.machine.cracker.tooltip.1",
                "Each coil tier above §6cupronickel§7 cuts energy use by §f10%%§7, up to §f80%%§7");
        provider.add("gtceu.machine.large_turbine.steam.tooltip", "Do not put your head in it");
        provider.add("gtceu.machine.large_turbine.gas.tooltip", "Not a jet engine");
        provider.add("gtceu.machine.large_turbine.plasma.tooltip", "Plasma Energy Siphon");
        provider.add("gtceu.machine.large_boiler.bronze.tooltip", "We need more steam!");
        provider.add("gtceu.machine.large_boiler.steel.tooltip", "Charcoal Incinerator");
        provider.add("gtceu.machine.large_boiler.titanium.tooltip", "Where's the magic super fuel?");
        provider.add("gtceu.machine.large_boiler.tungstensteel.tooltip", "How do you even fuel this thing?");
        provider.add("gtceu.machine.coke_oven.tooltip", "§7Making better fuels for steel and power");
        provider.add("gtceu.machine.assembly_line.tooltip", "§7Not a multiblock Assembling Machine!");
        provider.add("gtceu.machine.fusion_reactor.luv.tooltip", "Atomic Alloy Smelter");
        provider.add("gtceu.machine.fusion_reactor.zpm.tooltip", "A SUN DOWN ON EARTH");
        provider.add("gtceu.machine.fusion_reactor.uv.tooltip", "A WHITE DWARF DOWN ON YOUR BASE");
        provider.add("gtceu.machine.large_chemical_reactor.tooltip", "§7Black Box Reactor");
        provider.add("gtceu.machine.steam_oven.tooltip", "§7Not to be confused with the Multi Smelter");
        provider.add("gtceu.machine.steam_grinder.tooltip", "§7A multiblock Macerator without the byproducts");
        provider.add("gtceu.machine.large_miner.ev.tooltip", "§7Digging ore instead of you");
        provider.add("gtceu.machine.large_miner.iv.tooltip", "§7Biome excavator");
        provider.add("gtceu.machine.large_miner.luv.tooltip", "§7Terrestrial harvester");
        provider.add("gtceu.machine.central_monitor.tooltip", "§7But can it run Doom?");
        provider.add("gtceu.machine.processing_array.tooltip", "When a few machines just don't cut it");
        provider.add("gtceu.machine.advanced_processing_array.tooltip", "Parallelize the World");
        provider.add("gtceu.machine.mv_fluid_drilling_rig.tooltip", "§7Oil Extraction Pump");
        provider.add("gtceu.machine.hv_fluid_drilling_rig.tooltip", "§7Does not perform fracking");
        provider.add("gtceu.machine.ev_fluid_drilling_rig.tooltip", "§7Well Drainer");
        provider.add("gtceu.machine.cleanroom.tooltip", "§7Keeping those pesky particles out");
        provider.add("gtceu.machine.charcoal_pile.tooltip", "Underground fuel bakery");

        multiLang(provider, "gtceu.machine.data_bank.tooltip",
                "§7Your Personal NAS",
                "§7Bulk data storage. Transfer with Optical Cables.",
                "§7Data Banks can be chained together",
                "Normally uses §f%s EU/t§7 per data or optical hatch",
                "Uses §f%s EU/t§7 per data or optical hatch when chained");
        provider.add("gtceu.multiblock.data_bank.description",
                "The Data Bank is a multiblock structure used for sharing Assembly Line research data between multiple Assembly Lines. Additionally, it enables Assembly Lines to read more complex research data on Data Modules.");

        multiLang(provider, "gtceu.machine.power_substation.tooltip",
                "§7The heart of a centralized power grid",
                "§fCapacitors§7 do not need to be all the same tier",
                "§7Allows up to §f%d capacitor layers",
                "Loses energy equal to §f1%%§7 of the total capacity every §f24 hours",
                "Capped at §f%s EU/t§7 of passive loss per capacitor block",
                "§7Can use",
                " Laser Hatches");

        multiLang(provider, "gtceu.machine.active_transformer.tooltip",
                "§7Transformers: Lasers in Disguise",
                "§7Can combine any number of energy §finputs§7 into any number of energy §foutputs§7",
                "§7Can transmit power over incredible distances with",
                " lasers");

        provider.add("gtceu.machine.laser_hatch.source.tooltip", "§7Transmitting power at distance");
        provider.add("gtceu.machine.laser_hatch.target.tooltip", "§7Receiving power from distance");
        provider.add("gtceu.machine.laser_hatch.both.tooltip", "§cLaser pipes must be in a straight line!");

        multiLang(provider, "gtceu.machine.research_station.tooltip",
                "§7More than just a multiblock scanner",
                "Used to scan onto §fData Orbs§7 and §fData Modules§7.",
                "Requires §fcomputation§7 to work",
                "§7Providing more computation allows the recipe to run faster");
        provider.add("gtceu.multiblock.research_station.description",
                "The Research Station is a multiblock structure used for researching much more complex Assembly Line research data. Any research requiring a Data Orb or Data Module must be scanned in the Research Station. Requires Compute Work Units (CWU/t) to research recipes, which are supplied by High-Performance Computation Arrays (HPCAs).");
        provider.add("gtceu.machine.research_station.researching", "Researching…");

        multiLang(provider, "gtceu.machine.network_switch.tooltip",
                "§7Ethernet Hub",
                "Used to route and distribute §fcomputation§7",
                "Can combine any number of computation §freceivers§7 into any number of computation §ftransmitters§7",
                "Uses §f%s EU/t§7 per computation data hatch");
        provider.add("gtceu.multiblock.network_switch.description",
                "The Network Switch is a multiblock structure used for distributing computation from many sources to many destinations. It can accept any number of Computation Data Reception or Transmission Hatches. It is necessary for research data that requires much more computation, as the Research Station can only accept one Computation Data Reception Hatch. HPCAs must have a Bridge Component for the Network Switch to be able to access their computation.");

        multiLang(provider, "gtceu.machine.high_performance_computation_array.tooltip",
                "§7Just your average supercomputer",
                "Used to generate §fcomputation§7 (and heat)",
                "Requires HPCA components to generate §fCWU/t§7 (Compute Work Units)");
        provider.add("gtceu.multiblock.hpca.description",
                "The High-Performance Computation Array (HPCA) is a multiblock structure used for creating Compute Work Units (CWU/t) for more complex Assembly Line research data. The structure has a flexible 3x3 area which can be filled in any way with HPCA components. Different components can provide different amounts of computation and cooling, as well as energy cost, coolant cost and heat production. When used with a Bridge Component, the HPCA can connect to Network Switches for combining and routing computation from multiple sources to one or more destinations.");

        multiLang(provider, "gtceu.machine.laser_source_hatch.tooltip",
                "Transmitting power at distance",
                "§cLaser pipes must be in a straight line!");

        multiLang(provider, "gtceu.machine.laser_target_hatch.tooltip",
                "Receiving power from distance",
                "§cLaser pipes must be in a straight line!");

        provider.add("gtceu.bus.collapse_true", "Bus will collapse items");
        provider.add("gtceu.bus.collapse_false", "Bus will not collapse items");
        provider.add("gtceu.bus.collapse.error", "The bus must be part of a formed multiblock first");

        // Hatch tooltips
        provider.add("gtceu.machine.item_bus.import.tooltip", "§7Item Input for Multiblocks");
        provider.add("gtceu.machine.item_bus.export.tooltip", "§7Item Output for Multiblocks");
        provider.add("gtceu.machine.fluid_hatch.import.tooltip", "§7Fluid Input for Multiblocks");
        provider.add("gtceu.machine.fluid_hatch.export.tooltip", "§7Fluid Output for Multiblocks");
        provider.add("block.gtceu.pattern_buffer.desc.0",
                "§fStores §6AE2 patterns§f directly for GregTech multiblocks");
        provider.add("block.gtceu.pattern_buffer.desc.1",
                "§fAE2 patterns can use anything stored in the §6shared inventory§f");
        provider.add("block.gtceu.pattern_buffer.desc.2",
                "§fLink §6ME Pattern Buffer Proxies§f with a §bData Stick§f to connect machines to each other");
        provider.add("block.gtceu.pattern_buffer_proxy.desc.0",
                "§fLinks many machines to a single §6ME Pattern Buffer§f");
        provider.add("block.gtceu.pattern_buffer_proxy.desc.1",
                "§fAll connected proxies share the patterns in the §6original buffer§f");
        provider.add("block.gtceu.pattern_buffer_proxy.desc.2",
                "§fLet the factory grow!");
        provider.add("gtceu.tooltip.proxy_bind",
                "§fBound to the Pattern Buffer at %s, %s, %s");

        provider.add("gui.gtceu.share_inventory.title", "Shared Item Inventory");
        provider.add("gui.gtceu.share_inventory.desc.0", "Shares inserted items with all patterns in the buffer!");
        provider.add("gui.gtceu.share_inventory.desc.1", "Stores catalysts that are not consumed, for more efficient automation");
        provider.add("gui.gtceu.share_tank.title", "Shared Tank Inventory");
        provider.add("gui.gtceu.share_tank.desc.0",
                "Shares inserted fluids with all patterns in the buffer!");
        provider.add("gui.gtceu.rename.desc", "Rename Pattern Buffer");
        provider.add("gui.gtceu.refund_all.desc", "Return Stored Contents to AE2");

        provider.add("gtceu.machine.dual_hatch.import.tooltip", "§7Item and Fluid Input for Multiblocks");
        provider.add("gtceu.machine.dual_hatch.export.tooltip", "§7Item and Fluid Output for Multiblocks");
        provider.add("gtceu.machine.energy_hatch.input.tooltip", "§7Energy Input for Multiblocks");
        provider.add("gtceu.machine.energy_hatch.input_hi_amp.tooltip",
                "§7Multi-Ampere Energy Input for Multiblocks");
        provider.add("gtceu.machine.substation_hatch.input.tooltip", "§7Energy Input for the Power Substation");
        provider.add("gtceu.machine.energy_hatch.output.tooltip", "§7Energy Output for Multiblocks");
        provider.add("gtceu.machine.energy_hatch.output_hi_amp.tooltip",
                "§7Multi-Ampere Energy Output for Multiblocks");
        provider.add("gtceu.machine.substation_hatch.output.tooltip", "§7Energy Output for the Power Substation");

        // ME parts
        provider.add("gtceu.machine.me.item_export.tooltip", "§7Stores items directly into an ME network");
        provider.add("gtceu.machine.me.fluid_export.tooltip", "§7Stores fluids directly into an ME network");
        provider.add("gtceu.machine.me.fluid_import.tooltip",
                "§7Fetches fluids from an ME network automatically");
        provider.add("gtceu.machine.me.item_import.tooltip", "§7Fetches items from an ME network automatically");
        provider.add("gtceu.machine.me.export.tooltip",
                "§7Has infinite capacity before connecting to an ME network");
        multiLang(provider, "gtceu.machine.me.stocking_item.tooltip", "§7Retrieves items directly from the ME network",
                "§7Auto-pull automatically stocks the first 16 items in the ME network, updated every 40 ticks by default");
        multiLang(provider, "gtceu.machine.me.stocking_fluid.tooltip", "§7Retrieves fluids directly from the ME network",
                "§7Auto-pull automatically stocks the first 16 fluids in the ME network, updated every 40 ticks by default");
        provider.add("gtceu.machine.me_import_item_hatch.configs.tooltip",
                "§7Keeps 16 item types in stock");
        provider.add("gtceu.machine.me_import_fluid_hatch.configs.tooltip",
                "§7Keeps 16 fluid types in stock");
        provider.add("gtceu.machine.me.stocking_auto_pull_enabled",
                "Auto-Pull Enabled");
        provider.add("gtceu.machine.me.stocking_auto_pull_disabled",
                "Auto-Pull Disabled");
        provider.add("gtceu.machine.me.copy_paste.tooltip",
                "§7Sneak-right-click with a Data Stick to copy the settings, right-click to apply them");
        provider.add("gtceu.machine.me.import_copy_settings",
                "Saved settings to Data Stick");
        provider.add("gtceu.machine.me.import_paste_settings",
                "Applied settings from Data Stick");
        provider.add("gtceu.machine.me.item_import.data_stick.name",
                "§oME Input Bus Configuration Data");
        provider.add("gtceu.machine.me.fluid_import.data_stick.name",
                "§oME Input Hatch Configuration Data");

        provider.add("gtceu.gui.title.adv_stocking_config.min_item_count",
                "Min Item Count");
        provider.add("gtceu.gui.title.adv_stocking_config.min_fluid_count",
                "Min Fluid Count");
        provider.add("gtceu.gui.adv_stocking_config.min_item_count",
                "Minimum Item Stack Size for Automated Pulling");
        provider.add("gtceu.gui.adv_stocking_config.min_fluid_count",
                "Minimum Fluid Stack Size for Automated Pulling");
        provider.add("gtceu.gui.title.adv_stocking_config.ticks_per_cycle",
                "Update Interval (ticks)");
        provider.add("gtceu.gui.adv_stocking_config.ticks_per_cycle",
                "Delay between item list updates");
        provider.add("gtceu.gui.adv_stocking_config.title",
                "Configure Automatic Stocking");

        multiLang(provider, "gtceu.machine.rotor_holder.tooltip", "§7Holds the rotor of a multiblock",
                "§7in place so it will not fly away");

        // Maintenance tooltips
        provider.add("gtceu.machine.maintenance_hatch.tooltip", "§7For maintaining multiblocks");
        multilineLang(provider, "gtceu.machine.maintenance_hatch_configurable.tooltip",
                "§7For finer control over multiblocks\n§7Starts with no maintenance problems!");
        provider.add("gtceu.machine.maintenance_hatch_full_auto.tooltip",
                "§7For automatically maintaining multiblocks");
        multiLang(provider, "gtceu.machine.maintenance_hatch_cleanroom_auto.tooltip",
                "§7For automatically maintaining multiblocks, with cleaning!", "§7Cleans as:");
        provider.add("gtceu.machine.maintenance_hatch_tool_slot.tooltip",
                "Click the slot with an empty hand while the required tools are in your inventory to solve problems");
        provider.add("gtceu.machine.maintenance_hatch_tape_slot.tooltip", "Insert tape to prevent problems");
        provider.add("gtceu.maintenance.configurable_duration", "Duration: %fx");
        provider.add("gtceu.maintenance.configurable_duration.unchanged_description",
                "Recipes run at normal speed. Change the configuration to update.");
        provider.add("gtceu.maintenance.configurable_duration.changed_description",
                "Recipes run with %sx duration, applied before overclocking.");
        provider.add("gtceu.maintenance.configurable_duration.modify", "Modify Duration:");
        provider.add("gtceu.maintenance.configurable_time", "Problem Rate: %sx");
        provider.add("gtceu.maintenance.configurable_time.unchanged_description",
                "Maintenance problems occur at the normal rate. Change the configuration to update.");
        provider.add("gtceu.maintenance.configurable_time.changed_description",
                "Maintenance problems occur at %sx the normal rate.");

        multiLang(provider, "gtceu.machine.muffler_hatch.tooltip", "§7Recovers waste from machines",
                "§lDO NOT OBSTRUCT THE OUTPUT!");
        provider.add("gtceu.muffler.recovery_tooltip", "§bRecovery Chance: §f%d%%");
        provider.add("gtceu.machine.pump_hatch.tooltip", "§7Primitive fluid output for the water pump");
        provider.add("gtceu.machine.machine_hatch.locked", "Machine Interface Locked");
        provider.add("gtceu.machine.machine_hatch.tooltip",
                "Specialized Access Bus that only holds valid items");
        provider.add("gtceu.machine.machine_hatch.processing_array",
                "When in the §eProcessing Array§7, only holds machines that work in the §eProcessing Array");
        provider.add("gtceu.machine.control_hatch.tooltip",
                "§7Allows controlling multiblock operation via redstone signals input into the front face");
        provider.add("gtceu.machine.control_hatch.min_strength", "Min Redstone Strength");
        provider.add("gtceu.machine.control_hatch.min_strength.tooltip",
                "Signal strength (1–15) required at the front face to trigger control");
        provider.add("gtceu.machine.control_hatch.inverted", "Inverted");
        provider.add("gtceu.machine.control_hatch.inverted.tooltip",
                "Off: the target runs while the input signal is below the minimum strength and pauses once it is reached. On: the target runs only while the input signal is at or above the minimum strength.");
        provider.add("gtceu.machine.control_hatch.redstone_mode", "Redstone Mode");
        provider.add("gtceu.machine.control_hatch.redstone_mode.tooltip",
                "When enabled, machine operation is controlled by redstone signals received at the front face. When disabled, redstone is ignored and the machine runs normally.");
        provider.add("gtceu.machine.fluid_tank.max_multiblock", "Max Multiblock Size: %dx%dx%d");
        provider.add("gtceu.machine.fluid_tank.fluid", "Contains %s mB of %s");

        multiLang(provider, "gtceu.machine.data_access_hatch.tooltip", "§7Data Access for Multiblocks",
                "§7Adds %s slots for data items");
        provider.add("gtceu.machine.data_receiver_hatch.tooltip", "§7Research Data Input for Multiblocks");
        provider.add("gtceu.machine.data_transmitter_hatch.tooltip", "§7Research Data Output for Multiblocks");
        provider.add("gtceu.machine.computation_transmitter_hatch.tooltip",
                "§7Computation Data Output for Multiblocks");
        provider.add("gtceu.machine.computation_receiver_hatch.tooltip",
                "§7Computation Data Input for Multiblocks");
        provider.add("gtceu.machine.object_holder.tooltip", "§7Advanced holding mechanism for the Research Station");
        provider.add("gtceu.machine.data_access_hatch.missing_research", "Missing Research Data!");

        // Multiblock tooltips
        provider.add("gtceu.multiblock.general.max_power", "Max Power: %s");
        provider.add("gtceu.multiblock.general.energy_consumption", "Energy Use: %s");
        provider.add("gtceu.multiblock.general.energy_production", "Energy Production: %s");
        provider.add("gtceu.multiblock.general.energy_consumption_waiting", "Energy Needed: %s");
        provider.add("gtceu.multiblock.general.energy_production_waiting", "Energy to Output: %s");
        provider.add("gtceu.multiblock.general.amp_volt", "%s §cA§a @ %s§r");
        provider.add("gtceu.multiblock.general.amp_volt_eut", "%s §cA§a @ %s§r (%s EU/t)");
        provider.add("gtceu.multiblock.general.eut", "%s EU/t");
        provider.add("gtceu.multiblock.blast_furnace.max_temperature", "Heat Capacity: %s");
        provider.add("gtceu.multiblock.multi_furnace.heating_coil_level", "Heating Coil Level: %s");
        provider.add("gtceu.multiblock.multi_furnace.heating_coil_discount", "Heating Coil EU Boost: %sx");
        provider.add("gtceu.multiblock.distillation_tower.distilling_fluid", "Distilling %s");
        provider.add("gtceu.multiblock.large_combustion_engine.lubricant_amount", "Lubricant Amount: %s mB");
        provider.add("gtceu.multiblock.large_combustion_engine.oxygen_amount", "Oxygen Amount: %s mB");
        provider.add("gtceu.multiblock.large_combustion_engine.liquid_oxygen_amount",
                "Liquid Oxygen Amount: %s mB");
        provider.add("gtceu.multiblock.large_combustion_engine.oxygen_boosted", "§bBoosted with oxygen");
        provider.add("gtceu.multiblock.large_combustion_engine.liquid_oxygen_boosted",
                "§9Boosted with liquid oxygen");
        provider.add("gtceu.multiblock.large_combustion_engine.boost_disallowed",
                "§bUpgrade the Dynamo Hatch to enable Oxygen Boosting.");
        provider.add("gtceu.multiblock.large_combustion_engine.supply_oxygen_to_boost",
                "Supply §boxygen§r to boost");
        provider.add("gtceu.multiblock.large_combustion_engine.supply_liquid_oxygen_to_boost",
                "Supply §9liquid oxygen§r to boost");
        provider.add("gtceu.multiblock.large_combustion_engine.output", "Producing %s EU/t");
        provider.add("gtceu.multiblock.large_combustion_engine.obstructed", "Engine Intakes Obstructed");
        provider.add("gtceu.multiblock.large_combustion_engine.no_lubricant", "Machine needs lubricant to run");
        provider.add("gtceu.multiblock.turbine.fuel_amount", "Fuel Amount: %s mB (%s)");
        provider.add("gtceu.multiblock.turbine.rotor_speed", "Rotor Speed: %s / %s RPM");
        provider.add("gtceu.multiblock.turbine.rotor_durability", "Rotor Durability: %s%%");
        provider.add("gtceu.multiblock.turbine.efficiency", "Turbine Efficiency: %s%%");
        provider.add("gtceu.multiblock.turbine.energy_per_tick", "Energy Output: %s / %s EU/t");
        provider.add("gtceu.multiblock.turbine.energy_per_tick_maxed", "Energy Output: %s EU/t");
        provider.add("gtceu.multiblock.turbine.no_rotor", "Missing Rotor");
        provider.add("gtceu.multiblock.turbine.obstructed", "Turbine Face Obstructed");
        provider.add("gtceu.multiblock.turbine.efficiency_tooltip",
                "§7Each rotor holder tier above %s§7 adds §f10%%§7 efficiency and doubles the EU/t");
        provider.add("gtceu.multiblock.turbine.fuel_needed", "Consumes %s per %s ticks");
        provider.add("gtceu.multiblock.large_boiler.max_temperature",
                "§7Max Temperature: §f%s K§7 · Steam Production: §f%s mB/t");
        provider.add("gtceu.multiblock.large_boiler.efficiency", "Efficiency: %s");
        provider.add("gtceu.multiblock.large_boiler.temperature", "Temperature: %s / %s K");
        provider.add("gtceu.multiblock.large_boiler.steam_output", "Steam Output: %s mB/t");
        provider.add("gtceu.multiblock.large_boiler.throttle", "Throttle: %d");
        provider.add("gtceu.multiblock.large_boiler.throttle.tooltip",
                "Boiler can output less steam and consume less fuel (efficiency is not lost, does not affect heat-up time)");
        provider.add("gtceu.multiblock.large_boiler.throttle_modify", "Modify Throttle:");
        provider.add("gtceu.multiblock.large_boiler.rate_tooltip",
                "§7Produces §f%d mB§7 of steam from §f1 coal");
        provider.add("gtceu.multiblock.large_boiler.heat_time_tooltip", "§7Takes §f%s seconds§7 to heat up");
        provider.add("gtceu.multiblock.large_boiler.explosion_tooltip",
                "Will explode if provided with fuel but no water");
        provider.add("gtceu.multiblock.large_miner.done", "Done!");
        provider.add("gtceu.multiblock.large_miner.working", "Working...");
        provider.add("gtceu.multiblock.large_miner.invfull", "Inventory Full!");
        provider.add("gtceu.multiblock.large_miner.needspower", "Needs Power!");
        provider.add("gtceu.multiblock.large_miner.vent", "Venting Blocked!");
        provider.add("gtceu.multiblock.large_miner.steam", "Needs Steam!");
        provider.add("gtceu.multiblock.large_miner.radius", "Radius: §a%d§r blocks");
        provider.add("gtceu.multiblock.large_miner.errorradius", "§cCannot change radius while working!");
        provider.add("gtceu.multiblock.large_miner.needsfluid", "Needs Drilling Fluid!");
        provider.add("gtceu.multiblock.fluid_rig.drilled_fluid", "Fluid: %s");
        provider.add("gtceu.multiblock.fluid_rig.no_fluid_in_area", "None in Area");
        provider.add("gtceu.multiblock.fluid_rig.fluid_amount", "Pumping Rate: %s");
        provider.add("gtceu.multiblock.fluid_rig.vein_depletion", "Vein Size: %s");
        provider.add("gtceu.multiblock.fluid_rig.vein_depleted", "Vein Depleted");
        provider.add("gtceu.multiblock.ore_rig.drilled_ores_list", "Ores:");
        provider.add("gtceu.multiblock.ore_rig.drilled_ore_entry", " - %s");
        provider.add("gtceu.multiblock.ore_rig.ore_amount", "Drilling Rate: %s");
        provider.add("gtceu.multiblock.pyrolyse_oven.speed", "Processing Speed: %s%%");
        provider.add("gtceu.multiblock.cracking_unit.energy", "Energy Use: %s%%");
        provider.add("gtceu.multiblock.power_substation.stored", "§7Stored: %s §7EU");
        provider.add("gtceu.multiblock.power_substation.capacity", "§7Capacity: %s §7EU");
        provider.add("gtceu.multiblock.power_substation.passive_drain", "§7Passive Drain: %s §7EU/t");
        provider.add("gtceu.multiblock.power_substation.average_in", "§7Average Input: %s §7EU/t");
        provider.add("gtceu.multiblock.power_substation.average_in_hover",
                "The average EU inserted into the Power Substation's internal energy bank");
        provider.add("gtceu.multiblock.power_substation.average_out", "§7Average Output: %s §7EU/t");
        provider.add("gtceu.multiblock.power_substation.average_out_hover",
                "The average EU extracted from the Power Substation's internal energy bank");
        provider.add("gtceu.multiblock.power_substation.time_to_fill", "§7Time to Fill: %s");
        provider.add("gtceu.multiblock.power_substation.time_to_drain", "§7Time to Drain: %s");
        provider.add("gtceu.multiblock.power_substation.time_seconds", "%s s");
        provider.add("gtceu.multiblock.power_substation.time_minutes", "%s min");
        provider.add("gtceu.multiblock.power_substation.time_hours", "%s h");
        provider.add("gtceu.multiblock.power_substation.time_days", "%s d");
        provider.add("gtceu.multiblock.power_substation.time_years", "%s y");
        provider.add("gtceu.multiblock.power_substation.time_forever", "Forever");
        provider.add("gtceu.multiblock.power_substation.under_one_hour_left",
                "Less than 1 hour until fully drained!");
        provider.add("gtceu.multiblock.active_transformer.average_in", "§bAverage Input: §f%s EU/t");
        provider.add("gtceu.multiblock.active_transformer.average_out", "§bAverage Output: §f%s EU/t");
        provider.add("gtceu.multiblock.active_transformer.max_input", "§aMax Input: §f%s EU/t");
        provider.add("gtceu.multiblock.active_transformer.max_output", "§cMax Output: §f%s EU/t");
        provider.add("gtceu.multiblock.active_transformer.danger_enabled", "§cDANGER: Explosive");
        provider.add("gtceu.multiblock.data_bank.providing", "Providing data");
        provider.add("gtceu.multiblock.data_bank.error_power", "Low power, no data provided!");
        provider.add("gtceu.multiblock.hpca.computation", "Providing: %s");
        provider.add("gtceu.multiblock.hpca.energy", "Using: %s / %s EU/t (%s)");
        provider.add("gtceu.multiblock.hpca.temperature", "Temperature: %s");
        provider.add("gtceu.multiblock.hpca.hover_for_info", "Hover for details");
        provider.add("gtceu.multiblock.hpca.error_damaged", "Damaged component in structure!");
        provider.add("gtceu.multiblock.hpca.error_temperature",
                "Temperature above 100 °C, components may be damaged!");
        provider.add("gtceu.multiblock.hpca.error_power",
                "Low power, CWU generation halted!");
        provider.add("gtceu.multiblock.hpca.warning_temperature",
                "Temperature above 50 °C, components may be damaged at 100 °C!");
        provider.add("gtceu.multiblock.hpca.warning_temperature_active_cool", "Fully utilizing active coolers");
        provider.add("gtceu.multiblock.hpca.warning_structure_header", "Structure Warnings:");
        provider.add("gtceu.multiblock.hpca.warning_multiple_bridges",
                "- Multiple bridges in structure (provides no additional benefit)");
        provider.add("gtceu.multiblock.hpca.warning_no_computation", "- No computation providers");
        provider.add("gtceu.multiblock.hpca.warning_low_cooling", "- Not enough cooling");
        provider.add("gtceu.multiblock.hpca.info_max_computation", "Max CWU/t: %s");
        provider.add("gtceu.multiblock.hpca.info_cooling_demand", "Cooling Demand: %s / %d");
        provider.add("gtceu.multiblock.hpca.info_max_coolant_required", "Coolant Needed: %s");
        provider.add("gtceu.multiblock.hpca.info_coolant_name", "PCB Coolant");
        provider.add("gtceu.multiblock.hpca.info_bridging_enabled", "Bridging Enabled");
        provider.add("gtceu.multiblock.hpca.info_bridging_disabled", "Bridging Disabled");
        provider.add("gtceu.multiblock.show_error_pos", "Show Error Position");

        provider.add("gtceu.creative.chest.item", "Item");
        provider.add("gtceu.creative.chest.ipc", "Items per Cycle");
        provider.add("gtceu.creative.chest.tpc", "Ticks per Cycle");
        provider.add("gtceu.creative.tank.fluid", "Fluid");
        provider.add("gtceu.creative.tank.mbpc", "mB per Cycle");
        provider.add("gtceu.creative.tank.tpc", "Ticks per Cycle");
        provider.add("gtceu.creative.energy.amperage", "Amperage");
        provider.add("gtceu.creative.energy.voltage", "Voltage");
        provider.add("gtceu.creative.energy.sink", "Sink");
        provider.add("gtceu.creative.energy.source", "Source");
        provider.add("gtceu.creative.computation.average", "Average CWU/t: %d");
        provider.add("gtceu.creative.computation.max_usage", "Max CWU/t:");
        provider.add("gtceu.creative.activity.on", "Active");
        provider.add("gtceu.creative.activity.off", "Inactive");
    }

    public static void standardTooltips(RegistrateLangProvider provider, String root, String machine,
                                        String lowTier,
                                        String midTier, String highTier) {
        provider.add("%s.%s_%s.tooltip".formatted(root, "lv", machine), "§7%s".formatted(lowTier));
        provider.add("%s.%s_%s.tooltip".formatted(root, "mv", machine), "§7%s".formatted(lowTier));
        provider.add("%s.%s_%s.tooltip".formatted(root, "hv", machine), "§7%s".formatted(lowTier));
        provider.add("%s.%s_%s.tooltip".formatted(root, "ev", machine), "§7%s".formatted(lowTier));
        provider.add("%s.%s_%s.tooltip".formatted(root, "iv", machine), "§7%s".formatted(midTier));
        provider.add("%s.%s_%s.tooltip".formatted(root, "luv", machine), "§7%s".formatted(midTier));
        provider.add("%s.%s_%s.tooltip".formatted(root, "zpm", machine), "§7%s".formatted(midTier));
        provider.add("%s.%s_%s.tooltip".formatted(root, "uv", machine), "§7%s".formatted(highTier));
    }
}
