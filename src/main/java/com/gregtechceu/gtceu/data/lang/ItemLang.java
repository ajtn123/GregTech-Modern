package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;

import com.tterrag.registrate.providers.RegistrateLangProvider;

import static com.gregtechceu.gtceu.data.lang.LangHandler.multilineLang;
import static com.gregtechceu.gtceu.data.lang.LangHandler.replace;
import static com.gregtechceu.gtceu.utils.FormattingUtil.toEnglishName;

public class ItemLang {

    public static void init(RegistrateLangProvider provider) {
        initGeneratedNames(provider);
        initItemNames(provider);
        initItemTooltips(provider);
    }

    private static void initGeneratedNames(RegistrateLangProvider provider) {
        // GTToolType
        for (GTToolType toolType : GTToolType.getTypes().values()) {
            provider.add(toolType.getUnlocalizedName(), toEnglishName(toolType.name));
        }
        replace(provider, "item.gtceu.tool.lv_buzzsaw", "LV Buzzsaw");

        provider.add("tag_prefix.gtceu.plate.polymer", "%s Sheet");
        provider.add("tag_prefix.gtceu.foil.polymer", "Thin %s Sheet");
        provider.add("tag_prefix.gtceu.nugget.polymer", "%s Chip");
        provider.add("tag_prefix.gtceu.dense_plate.polymer", "Dense %s Sheet");
        provider.add("tag_prefix.gtceu.double_plate.polymer", "Double %s Sheet");
        provider.add("tag_prefix.gtceu.tiny_dust.polymer", "Tiny Pile of %s Pulp");
        provider.add("tag_prefix.gtceu.small_dust.polymer", "Small Pile of %s Pulp");
        provider.add("tag_prefix.gtceu.dust.polymer", "%s Pulp");
        provider.add("tag_prefix.gtceu.ingot.polymer", "%s Ingot");
    }

    private static void initItemNames(RegistrateLangProvider provider) {
        replace(provider, "item.gtceu.tungsten_steel_fluid_cell", "%s Tungsten Steel Cell");
    }

    private static void initItemTooltips(RegistrateLangProvider provider) {
        provider.add("item.gtceu.empty_mold.tooltip", "§7Raw plate for casting molds and extruder molds");
        provider.add("item.gtceu.nano_saber.tooltip", "§7Ryujin no ken wo kurae!");
        provider.add("item.gtceu.plate_casting_mold.tooltip", "§7Mold for making plates");
        provider.add("item.gtceu.casing_casting_mold.tooltip", "§7Mold for making item casings");
        provider.add("item.gtceu.gear_casting_mold.tooltip", "§7Mold for making gears");
        provider.add("item.gtceu.bottle_casting_mold.tooltip", "§7Mold for making bottles");
        provider.add("item.gtceu.ingot_casting_mold.tooltip", "§7Mold for making ingots");
        provider.add("item.gtceu.ball_casting_mold.tooltip", "§7Mold for making balls");
        provider.add("item.gtceu.tiny_pipe_casting_mold.tooltip", "§7Mold for making tiny pipes");
        provider.add("item.gtceu.small_pipe_casting_mold.tooltip", "§7Mold for making small pipes");
        provider.add("item.gtceu.normal_pipe_casting_mold.tooltip", "§7Mold for making pipes");
        provider.add("item.gtceu.large_pipe_casting_mold.tooltip", "§7Mold for making large pipes");
        provider.add("item.gtceu.huge_pipe_casting_mold.tooltip", "§7Mold for making full block pipes");
        provider.add("item.gtceu.block_casting_mold.tooltip", "§7Mold for making blocks");
        provider.add("item.gtceu.nugget_casting_mold.tooltip", "§7Mold for making nuggets");
        provider.add("item.gtceu.cylinder_casting_mold.tooltip", "§7Mold for shaping cylinders");
        provider.add("item.gtceu.anvil_casting_mold.tooltip", "§7Mold for shaping anvils");
        provider.add("item.gtceu.name_casting_mold.tooltip",
                "§7Mold for naming items in the Forming Press (rename the mold with an anvil)");
        provider.add("item.gtceu.small_gear_casting_mold.tooltip", "§7Mold for making small gears");
        provider.add("item.gtceu.rotor_casting_mold.tooltip", "§7Mold for making rotors");
        provider.add("item.gtceu.plate_extruder_mold.tooltip", "§7Extruder mold for making plates");
        provider.add("item.gtceu.rod_extruder_mold.tooltip", "§7Extruder mold for making rods");
        provider.add("item.gtceu.bolt_extruder_mold.tooltip", "§7Extruder mold for making bolts");
        provider.add("item.gtceu.ring_extruder_mold.tooltip", "§7Extruder mold for making rings");
        provider.add("item.gtceu.cell_extruder_mold.tooltip", "§7Extruder mold for making cells");
        provider.add("item.gtceu.ingot_extruder_mold.tooltip",
                "§7Extruder Mold for… wait, can't we just use a furnace?");
        provider.add("item.gtceu.wire_extruder_mold.tooltip", "§7Extruder mold for making wires");
        provider.add("item.gtceu.casing_extruder_mold.tooltip", "§7Extruder mold for making item casings");
        provider.add("item.gtceu.tiny_pipe_extruder_mold.tooltip", "§7Extruder mold for making tiny pipes");
        provider.add("item.gtceu.small_pipe_extruder_mold.tooltip", "§7Extruder mold for making small pipes");
        provider.add("item.gtceu.normal_pipe_extruder_mold.tooltip", "§7Extruder mold for making pipes");
        provider.add("item.gtceu.large_pipe_extruder_mold.tooltip", "§7Extruder mold for making large pipes");
        provider.add("item.gtceu.huge_pipe_extruder_mold.tooltip", "§7Extruder mold for making full block pipes");
        provider.add("item.gtceu.block_extruder_mold.tooltip", "§7Extruder mold for making blocks");
        provider.add("item.gtceu.sword_extruder_mold.tooltip", "§7Extruder mold for making swords");
        provider.add("item.gtceu.pickaxe_extruder_mold.tooltip", "§7Extruder mold for making pickaxes");
        provider.add("item.gtceu.shovel_extruder_mold.tooltip", "§7Extruder mold for making shovels");
        provider.add("item.gtceu.axe_extruder_mold.tooltip", "§7Extruder mold for making axes");
        provider.add("item.gtceu.hoe_extruder_mold.tooltip", "§7Extruder mold for making hoes");
        provider.add("item.gtceu.hammer_extruder_mold.tooltip", "§7Extruder mold for making hammers");
        provider.add("item.gtceu.file_extruder_mold.tooltip", "§7Extruder mold for making files");
        provider.add("item.gtceu.saw_extruder_mold.tooltip", "§7Extruder mold for making saws");
        provider.add("item.gtceu.gear_extruder_mold.tooltip", "§7Extruder mold for making gears");
        provider.add("item.gtceu.bottle_extruder_mold.tooltip", "§7Extruder mold for making bottles");
        provider.add("item.gtceu.small_gear_extruder_mold.tooltip", "§7Extruder mold for making small gears");
        provider.add("item.gtceu.foil_extruder_mold.tooltip", "§7Extruder mold for making foils from non-metals");
        provider.add("item.gtceu.long_rod_extruder_mold.tooltip", "§7Extruder mold for making long rods"); // unused
        provider.add("item.gtceu.rotor_extruder_mold.tooltip", "§7Extruder mold for making rotors");
        provider.add("item.gtceu.empty_spray_can.tooltip", "§7Can be filled with sprays of various colors");
        provider.add("fluid_cell.empty", "Empty");
        provider.add("item.gtceu.tool.matchbox.tooltip", "§7This is not a car");
        provider.add("item.gtceu.tool.lighter.platinum.tooltip", "§7A known prank master is engraved on it");
        provider.add("item.gtceu.lv_battery_hull.tooltip", "§7An empty §7LV §7Battery Hull");
        provider.add("item.gtceu.mv_battery_hull.tooltip", "§7An empty §bMV §7Battery Hull");
        provider.add("item.gtceu.hv_battery_hull.tooltip", "§7An empty §6HV §7Battery Hull");
        provider.add("item.gtceu.ev_battery_hull.tooltip", "§7An empty §5EV §7Battery Hull");
        provider.add("item.gtceu.iv_battery_hull.tooltip", "§7An empty §9IV §7Battery Hull");
        provider.add("item.gtceu.luv_battery_hull.tooltip", "§7An empty §dLuV §7Battery Hull");
        provider.add("item.gtceu.zpm_battery_hull.tooltip", "§7An empty §cZPM §7Battery Hull");
        provider.add("item.gtceu.uv_battery_hull.tooltip", "§7An empty §3UV §7Battery Hull");
        provider.add("item.gtceu.battery.charge_time", "§aHolds %s %s of power (%s)");
        provider.add("item.gtceu.battery.charge_detailed", "%s / %s EU§7 · Tier: %s§7 (%s / %s %s remaining)");
        provider.add("item.gtceu.battery.charge_unit.second", "s");
        provider.add("item.gtceu.battery.charge_unit.minute", "min");
        provider.add("item.gtceu.battery.charge_unit.hour", "h");
        provider.add("item.gtceu.ulv_tantalum_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.lv_cadmium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.lv_lithium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.lv_sodium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.mv_cadmium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.mv_lithium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.mv_sodium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.hv_cadmium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.hv_lithium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.hv_sodium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.ev_vanadium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.iv_vanadium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.luv_vanadium_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.zpm_naquadria_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.uv_naquadria_battery.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.energy_crystal.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.lapotron_crystal.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.lapotronic_energy_orb.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.lapotronic_energy_orb_cluster.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.energy_module.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.energy_cluster.tooltip", "§7Reusable Battery");
        provider.add("item.gtceu.max_battery.tooltip", "§7Fill this to win Minecraft");
        provider.add("item.gtceu.electric.pump.tooltip", "§7As a §fcover§7, transfers §ffluids§7 at a specific rate");
        provider.add("item.gtceu.fluid.regulator.tooltip", "§7As a §fcover§7, limits §ffluids§7 to specific quantities");
        provider.add("item.gtceu.conveyor.module.tooltip", "§7As a §fcover§7, transfers §fitems§7 at a specific rate");
        provider.add("item.gtceu.robot.arm.tooltip", "§7As a §fcover§7, limits §fitems§7 to specific quantities");
        provider.add("item.gtceu.data_stick.tooltip", "§7Low-capacity data storage");
        provider.add("item.gtceu.data_orb.tooltip", "§7High-capacity data storage");
        multilineLang(provider, "item.gtceu.programmed_circuit.tooltip",
                "§7Right-click to open its settings\n§7Sneak-right-click a machine\n§7with a circuit slot to set it to\n§7this circuit's value");
        provider.add("item.gtceu.circuit.integrated.gui", "§7Programmed Circuit Configuration");
        // multilineLang(provider, "item.gtceu.circuit.integrated.jei_description", "JEI is only showing recipes for the
        // given configuration.\n\nYou can select a configuration in the Programmed Circuit configuration tab.");
        provider.add("item.glass_lens", "Glass Lens (White)"); // todo move to material overrides
        provider.add("item.gtceu.silicon_boule.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.phosphorus_boule.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.naquadah_boule.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.neutronium_boule.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.silicon_wafer.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.phosphorus_wafer.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.naquadah_wafer.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.neutronium_wafer.tooltip", "§7Raw Circuit");
        provider.add("item.gtceu.resin_circuit_board.tooltip", "§7A Coated Board");
        provider.add("item.gtceu.phenolic_circuit_board.tooltip", "§7A Good Board");
        provider.add("item.gtceu.plastic_circuit_board.tooltip", "§7A Good Board");
        provider.add("item.gtceu.epoxy_circuit_board.tooltip", "§7An Advanced Board");
        provider.add("item.gtceu.fiber_reinforced_circuit_board.tooltip", "§7An Extreme Board");
        provider.add("item.gtceu.multilayer_fiber_reinforced_circuit_board.tooltip", "§7An Elite Board");
        provider.add("item.gtceu.wetware_circuit_board.tooltip", "§7The board that keeps life");
        provider.add("item.gtceu.resin_printed_circuit_board.tooltip", "§7A Basic Circuit Board");
        provider.add("item.gtceu.phenolic_printed_circuit_board.tooltip", "§7A Good Circuit Board");
        provider.add("item.gtceu.plastic_printed_circuit_board.tooltip", "§7A Good Circuit Board");
        provider.add("item.gtceu.epoxy_printed_circuit_board.tooltip", "§7An Advanced Circuit Board");
        provider.add("item.gtceu.fiber_reinforced_printed_circuit_board.tooltip", "§7A More Advanced Circuit Board");
        provider.add("item.gtceu.multilayer_fiber_reinforced_printed_circuit_board.tooltip",
                "§7An Elite Circuit Board");
        provider.add("item.gtceu.wetware_printed_circuit_board.tooltip", "§7The board that keeps life");
        multilineLang(provider, "item.gtceu.vacuum_tube.tooltip", "§7Technically a Diode\n§cULV-Tier Circuit");
        provider.add("item.gtceu.diode.tooltip", "§7Basic Electronic Component");
        provider.add("item.gtceu.resistor.tooltip", "§7Basic Electronic Component");
        provider.add("item.gtceu.transistor.tooltip", "§7Basic Electronic Component");
        provider.add("item.gtceu.capacitor.tooltip", "§7Basic Electronic Component");
        provider.add("item.gtceu.inductor.tooltip", "§7A Small Coil");
        provider.add("item.gtceu.smd_diode.tooltip", "§7Electronic Component");
        provider.add("item.gtceu.smd_capacitor.tooltip", "§7Electronic Component");
        provider.add("item.gtceu.smd_transistor.tooltip", "§7Electronic Component");
        provider.add("item.gtceu.smd_resistor.tooltip", "§7Electronic Component");
        provider.add("item.gtceu.smd_inductor.tooltip", "§7Electronic Component");
        provider.add("item.gtceu.advanced_smd_diode.tooltip", "§7Advanced Electronic Component");
        provider.add("item.gtceu.advanced_smd_capacitor.tooltip", "§7Advanced Electronic Component");
        provider.add("item.gtceu.advanced_smd_transistor.tooltip", "§7Advanced Electronic Component");
        provider.add("item.gtceu.advanced_smd_resistor.tooltip", "§7Advanced Electronic Component");
        provider.add("item.gtceu.advanced_smd_inductor.tooltip", "§7Advanced Electronic Component");
        provider.add("item.gtceu.highly_advanced_soc_wafer.tooltip", "§7Raw Highly Advanced Circuit");
        provider.add("item.gtceu.advanced_soc_wafer.tooltip", "§7Raw Advanced Circuit");
        provider.add("item.gtceu.ilc_wafer.tooltip", "§7Raw Integrated Circuit");
        provider.add("item.gtceu.cpu_wafer.tooltip", "§7Raw Processing Unit");
        provider.add("item.gtceu.hpic_wafer.tooltip", "§7Raw High Power Circuit");
        provider.add("item.gtceu.uhpic_wafer.tooltip", "§7Raw Ultra High Power Circuit");
        provider.add("item.gtceu.nand_memory_wafer.tooltip", "§7Raw Logic Gate");
        provider.add("item.gtceu.ulpic_wafer.tooltip", "§7Raw Ultra Low Power Circuit");
        provider.add("item.gtceu.lpic_wafer.tooltip", "§7Raw Low Power Circuit");
        provider.add("item.gtceu.mpic_wafer.tooltip", "§7Raw Power Circuit");
        provider.add("item.gtceu.nano_cpu_wafer.tooltip", "§7Raw Nano Circuit");
        provider.add("item.gtceu.nor_memory_wafer.tooltip", "§7Raw Logic Gate");
        provider.add("item.gtceu.qbit_cpu_wafer.tooltip", "§7Raw Qubit Circuit");
        provider.add("item.gtceu.ram_wafer.tooltip", "§7Raw Memory");
        provider.add("item.gtceu.soc_wafer.tooltip", "§7Raw Basic Circuit");
        provider.add("item.gtceu.simple_soc_wafer.tooltip", "§7Raw Simple Circuit");
        provider.add("item.gtceu.engraved_crystal_chip.tooltip", "§7Needed for Circuits");
        provider.add("item.gtceu.raw_crystal_chip.tooltip", "§7Raw Crystal Processor");
        provider.add("item.gtceu.raw_crystal_chip_parts.tooltip", "§7Raw Crystal Processor Parts");
        provider.add("item.gtceu.crystal_cpu.tooltip", "§7Crystal Processing Unit");
        provider.add("item.gtceu.crystal_soc.tooltip", "§7Crystal System on Chip");
        provider.add("item.gtceu.advanced_soc.tooltip", "§7Advanced System on Chip");
        provider.add("item.gtceu.highly_advanced_soc.tooltip", "§7Highly Advanced System on Chip");
        provider.add("item.gtceu.ilc_chip.tooltip", "§7Integrated Logic Circuit");
        provider.add("item.gtceu.cpu_chip.tooltip", "§7Central Processing Unit");
        provider.add("item.gtceu.hpic_chip.tooltip", "§7High Power IC");
        provider.add("item.gtceu.uhpic_chip.tooltip", "§7Ultra High Power IC");
        provider.add("item.gtceu.nand_memory_chip.tooltip", "§7NAND Logic Gate");
        provider.add("item.gtceu.nano_cpu_chip.tooltip", "§7Nano Central Processing Unit");
        provider.add("item.gtceu.nor_memory_chip.tooltip", "§7NOR Logic Gate");
        provider.add("item.gtceu.ulpic_chip.tooltip", "§7Ultra Low Power IC");
        provider.add("item.gtceu.lpic_chip.tooltip", "§7Low Power IC");
        provider.add("item.gtceu.mpic_chip.tooltip", "§7Power IC");
        provider.add("item.gtceu.qbit_cpu_chip.tooltip", "§7Qubit Central Processing Unit");
        provider.add("item.gtceu.ram_chip.tooltip", "§7Random Access Memory");
        provider.add("item.gtceu.soc.tooltip", "§7System on Chip");
        provider.add("item.gtceu.simple_soc.tooltip", "§7Simple System on Chip");
        multilineLang(provider, "item.gtceu.basic_electronic_circuit.tooltip",
                "§7Your First Circuit\n§cLV-Tier Circuit");
        multilineLang(provider, "item.gtceu.good_electronic_circuit.tooltip",
                "§7Your Second Circuit\n§cMV-Tier Circuit");
        multilineLang(provider, "item.gtceu.basic_integrated_circuit.tooltip",
                "§7Smaller and more powerful\n§6LV-Tier Circuit");
        multilineLang(provider, "item.gtceu.good_integrated_circuit.tooltip",
                "§7Smaller and more powerful\n§6MV-Tier Circuit");
        multilineLang(provider, "item.gtceu.advanced_integrated_circuit.tooltip",
                "§7Smaller and more powerful\n§6HV-Tier Circuit");
        multilineLang(provider, "item.gtceu.nand_chip.tooltip", "§7A Superior Simple Circuit\n§6ULV-Tier Circuit");
        multilineLang(provider, "item.gtceu.microchip_processor.tooltip",
                "§7A Superior Basic Circuit\n§eLV-Tier Circuit");
        multilineLang(provider, "item.gtceu.micro_processor.tooltip",
                "§7Amazing Computation Speed!\n§eMV-Tier Circuit");
        multilineLang(provider, "item.gtceu.micro_processor_assembly.tooltip",
                "§7Amazing Computation Speed!\n§eHV-Tier Circuit");
        multilineLang(provider, "item.gtceu.micro_processor_computer.tooltip",
                "§7Amazing Computation Speed!\n§eEV-Tier Circuit");
        multilineLang(provider, "item.gtceu.micro_processor_mainframe.tooltip",
                "§7Amazing Computation Speed!\n§eIV-Tier Circuit");
        multilineLang(provider, "item.gtceu.nano_processor.tooltip", "§7Smaller than ever\n§bHV-Tier Circuit");
        multilineLang(provider, "item.gtceu.nano_processor_assembly.tooltip", "§7Smaller than ever\n§bEV-Tier Circuit");
        multilineLang(provider, "item.gtceu.nano_processor_computer.tooltip", "§7Smaller than ever\n§bIV-Tier Circuit");
        multilineLang(provider, "item.gtceu.nano_processor_mainframe.tooltip",
                "§7Smaller than ever\n§bLuV-Tier Circuit");
        multilineLang(provider, "item.gtceu.quantum_processor.tooltip",
                "§7Quantum computing comes to life!\n§aEV-Tier Circuit");
        multilineLang(provider, "item.gtceu.quantum_processor_assembly.tooltip",
                "§7Quantum computing comes to life!\n§aIV-Tier Circuit");
        multilineLang(provider, "item.gtceu.quantum_processor_computer.tooltip",
                "§7Quantum computing comes to life!\n§aLuV-Tier Circuit");
        multilineLang(provider, "item.gtceu.quantum_processor_mainframe.tooltip",
                "§7Quantum computing comes to life!\n§aZPM-Tier Circuit");
        multilineLang(provider, "item.gtceu.crystal_processor.tooltip",
                "§7Taking Advantage of Crystal Engraving\n§9IV-Tier Circuit");
        multilineLang(provider, "item.gtceu.crystal_processor_assembly.tooltip",
                "§7Taking Advantage of Crystal Engraving\n§9LuV-Tier Circuit");
        multilineLang(provider, "item.gtceu.crystal_processor_computer.tooltip",
                "§7Taking Advantage of Crystal Engraving\n§9ZPM-Tier Circuit");
        multilineLang(provider, "item.gtceu.crystal_processor_mainframe.tooltip",
                "§7Taking Advantage of Crystal Engraving\n§9UV-Tier Circuit");
        multilineLang(provider, "item.gtceu.wetware_processor.tooltip",
                "§7You have a feeling like it's watching you\n§4LuV-Tier Circuit");
        multilineLang(provider, "item.gtceu.wetware_processor_assembly.tooltip",
                "§7Can run Minecraft\n§4ZPM-Tier Circuit");
        multilineLang(provider, "item.gtceu.wetware_processor_computer.tooltip",
                "§7Ultimate fusion of flesh and machine\n§4UV-Tier Circuit");
        multilineLang(provider, "item.gtceu.wetware_processor_mainframe.tooltip",
                "§7The best man has ever seen\n§4UHV-Tier Circuit");
        provider.add("item.gtceu.stem_cells.tooltip", "§7Raw Intelligence");
        provider.add("item.gtceu.neuro_processing_unit.tooltip", "§7Neuro CPU");
        provider.add("item.gtceu.petri_dish.tooltip", "§7For cultivating cells");
        provider.add("item.gtceu.neutron_reflector.tooltip", "§7Indestructible");
        provider.add("item.gtceu.duct_tape.tooltip", "§7If you can't fix it with this, use more of it!");
        provider.add("item.gtceu.quantum_eye.tooltip", "§7Improved Ender Eye");
        provider.add("item.gtceu.quantum_star.tooltip", "§7Improved Nether Star");
        provider.add("item.gtceu.gravi_star.tooltip", "§7Ultimate Nether Star");
        multilineLang(provider, "item.gtceu.item_filter.tooltip",
                "§7As a §fcover§7, filters the input and output of §fitems§7\n§7Also works in a §fConveyor Module§7 or a §fRobot Arm§7");
        multilineLang(provider, "item.gtceu.item_tag_filter.tooltip",
                "§7As a §fcover§7, filters the input and output of §fitems§7 by §fitem tag§7\n§7Also works in a §fConveyor Module§7 or a §fRobot Arm§7");
        multilineLang(provider, "item.gtceu.tag_filter.tooltip",
                "§7As a §fcover§7, filters the input and output of §fitems§7 by §ftag§7\n§7Also works in a §fConveyor Module§7 or a §fRobot Arm§7");
        multilineLang(provider, "item.gtceu.fluid_filter.tooltip",
                "§7As a §fcover§7, filters the input and output of §ffluids§7\n§7Also works in an §fElectric Pump§7 or a §fFluid Regulator§7");
        multilineLang(provider, "item.gtceu.fluid_tag_filter.tooltip",
                "§7As a §fcover§7, filters the input and output of §ffluids§7 by §ffluid tag§7\n§7Also works in an §fElectric Pump§7 or a §fFluid Regulator§7");
        multilineLang(provider, "item.gtceu.smart_item_filter.tooltip",
                "§7As a §fcover§7, filters the input and output of §fitems§7 by §fmachine recipe§7\n§7Also works in a §fConveyor Module§7 or a §fRobot Arm§7");
        provider.add("item.gtceu.machine_controller.tooltip", "§7As a §fcover§7, turns the machine §fon or off§7");
        provider.add("item.gtceu.activity_detector_cover.tooltip",
                "§7As a §fcover§7, emits a redstone signal based on the §fmachine's activity§7");
        provider.add("item.gtceu.advanced_activity_detector_cover.tooltip",
                "§7As a §fcover§7, emits a redstone signal based on the §fmachine's progress§7");
        provider.add("item.gtceu.fluid_detector_cover.tooltip",
                "§7As a §fcover§7, emits a redstone signal based on the §fstored fluid§7");
        provider.add("item.gtceu.advanced_fluid_detector_cover.tooltip",
                "§7As a §fcover§7, emits a redstone signal based on the §fstored fluid§7 through an §fRS latch§7");
        provider.add("item.gtceu.item_detector_cover.tooltip", "§7As a §fcover§7, emits a redstone signal based on the §fstored items§7");
        provider.add("item.gtceu.advanced_item_detector_cover.tooltip",
                "§7As a §fcover§7, emits a redstone signal based on the §fstored items§7 through an §fRS latch§7");
        provider.add("item.gtceu.energy_detector_cover.tooltip",
                "§7As a §fcover§7, emits a redstone signal based on the §fstored energy§7");
        provider.add("item.gtceu.advanced_energy_detector_cover.tooltip",
                "§7As a §fcover§7, emits a redstone signal based on the §fstored energy§7 through an §fRS latch§7");
        multilineLang(provider, "item.gtceu.fluid_voiding_cover.tooltip",
                "§7As a §fcover§7, voids §ffluids§7\n§7Activate it with a §fsoft mallet§7 after placing it");
        multilineLang(provider, "item.gtceu.advanced_fluid_voiding_cover.tooltip",
                "§7As a §fcover§7, voids §ffluids§7 with amount control\n§7Activate it with a §fsoft mallet§7 after placing it");
        multilineLang(provider, "item.gtceu.item_voiding_cover.tooltip",
                "§7As a §fcover§7, voids §fitems§7\n§7Activate it with a §fsoft mallet§7 after placing it");
        multilineLang(provider, "item.gtceu.advanced_item_voiding_cover.tooltip",
                "§7As a §fcover§7, voids §fitems§7 with amount control\n§7Activate it with a §fsoft mallet§7 after placing it");
        multilineLang(provider, "item.gtceu.facade_cover.tooltip",
                "§7A decorative §fcover§7\n§7Crafted from an iron plate and any block");
        provider.add("item.gtceu.computer_monitor_cover.tooltip", "§7As a §fcover§7, displays §fdata§7");
        provider.add("item.gtceu.shutter_module_cover.tooltip",
                "§7As a §fcover§7, §fblocks any transfer§7 through its side");
        multilineLang(provider, "item.gtceu.solar_panel.tooltip",
                "§7May the Sun be with you.\n§7As a §fcover§7, produces §fenergy§7 from §esunlight§7");
        provider.add("item.gtceu.infinite_water_cover.tooltip",
                "§7As a §fcover§7, fills the attached container with §9water§7");
        provider.add("item.gtceu.ender_fluid_link_cover.tooltip",
                "§7As a §fcover§7, transfers §ffluids§7 through a §fwireless §dender§f connection§7");
        provider.add("item.gtceu.gelled_toluene.tooltip", "§7Raw Explosive");
        provider.add("item.gtceu.bottle.purple.drink.tooltip",
                "§7How about Lemonade. Or some Ice Tea? I got Purple Drink!");
        multilineLang(provider, "item.gtceu.foam_sprayer.tooltip",
                "§7Sprays construction foam\n§7Use on a frame to foam connected frames\n§7Foam can be colored");
        provider.add("item.gtceu.firebrick.tooltip", "§7Heat-resistant");
        provider.add("item.gtceu.basic_tape.tooltip",
                "§7Not strong enough for mechanical issues\nCan be used to pick up crates without dropping their items");
        provider.add("item.gtceu.terminal.tooltip",
                "§7Sneak-right-click a controller to build the multiblock automatically");

        provider.add("item.gtceu.sus_record.desc", "sussy!");
    }
}
