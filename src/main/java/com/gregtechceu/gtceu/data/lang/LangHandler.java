package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.common.data.LanguageProvider;

import com.tterrag.registrate.providers.RegistrateLangProvider;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LangHandler {

    public static void init(RegistrateLangProvider provider) {
        AdvancementLang.init(provider);
        BlockLang.init(provider);
        IntegrationLang.init(provider);
        ItemLang.init(provider);
        MachineLang.init(provider);
        MultiblockLang.init(provider);
        ToolLang.init(provider);
        ConfigurationLang.init(provider);
        RecipeLogicLang.init(provider);
        ModularArmorLang.init(provider);

        provider.add("gtceu.gui.editor.tips.citation", "Number of citations");
        provider.add("gtceu.gui.editor.group.recipe_type", "cap");
        provider.add("ldlib.gui.editor.register.editor.gtceu.rtui", "RecipeType UI Project");
        provider.add("ldlib.gui.editor.register.editor.gtceu.mui", "Machine UI Project");
        provider.add("ldlib.gui.editor.register.editor.gtceu.template_tab", "templates");
        provider.add("ldlib.gui.editor.group.widget.gtm_container", "GTM Container Widgets");
        provider.add("ldlib.gui.editor.register.widget.container.gtm_item_slot", "GTM Item Slot");
        provider.add("ldlib.gui.editor.register.widget.container.gtm_fluid_slot", "GTM Fluid Slot");
        provider.add("ldlib.gui.editor.register.widget.container.gtm_phantom_item_slot", "GTM Phantom Item Slot");
        provider.add("ldlib.gui.editor.register.widget.container.gtm_phantom_fluid_slot", "GTM Phantom Fluid Slot");

        provider.add("curios.identifier.gtceu_magnet", "GTCEu Magnet");
        multiLang(provider, "gtceu.oc.tooltip", "Min: %s", "Left-click to increase the overclock",
                "Right-click to decrease the overclock", "Middle-click to reset the overclock",
                "Hold Shift to calculate with perfect overclocks");

        provider.add("recipe.condition.thunder.tooltip", "Thunder Level: %d");
        provider.add("recipe.condition.rain.tooltip", "Rain Level: %d");
        provider.add("recipe.condition.dimension.tooltip", "Dimension: %s");
        provider.add("recipe.condition.dimension_marker.tooltip", "Dimension:");
        provider.add("recipe.condition.biome.tooltip", "Biome: %s");
        provider.add("recipe.condition.pos_y.tooltip", "Y Level: %d to %d");
        provider.add("recipe.condition.steam_vent.tooltip", "Requires a clear steam vent");
        provider.add("recipe.condition.adjacent_fluid.tooltip", "Adjacent Fluids:");
        provider.add("recipe.condition.adjacent_block.tooltip", "Adjacent Blocks:");
        provider.add("recipe.condition.eu_to_start.tooltip", "EU to Start: %s EU");
        provider.add("recipe.condition.daytime.day.tooltip", "Only works during the day");
        provider.add("recipe.condition.daytime.night.tooltip", "Only works during the night");
        provider.add("recipe.condition.gamestage.unlocked_stage", "Unlocked at stage: %s");
        provider.add("recipe.condition.gamestage.locked_stage", "Locked at stage: %s");
        provider.add("recipe.condition.quest.completed.tooltip", "Requires completed quest: %s");
        provider.add("recipe.condition.quest.not_completed.tooltip", "Requires uncompleted quest: %s");

        provider.add("gtceu.io.title", "I/O Mode");
        provider.add("gtceu.io.import", "Import");
        provider.add("gtceu.io.export", "Export");
        provider.add("gtceu.io.both", "Both");
        provider.add("gtceu.io.none", "None");

        provider.add("gtceu.multiblock.page_switcher.io.import", "§2Inputs");
        provider.add("gtceu.multiblock.page_switcher.io.export", "§4Outputs");
        provider.add("gtceu.multiblock.page_switcher.io.both", "§5Combined Inputs + Outputs");

        provider.add("gtceu.autobuild.ae_blocks", "The following blocks are in AE:");
        provider.add("gtceu.autobuild.placed_blocks", "The following blocks were placed:");
        provider.add("gtceu.autobuild.missing_blocks", "The following blocks are missing:");
        provider.add("gtceu.autobuild.unplaced_blocks",
                "Could not place some blocks. Obstructions are highlighted in-world.");

        provider.add("enchantment.disjunction", "Disjunction");

        provider.add("item.invalid.name", "Invalid item");
        provider.add("fluid.empty", "Empty");
        provider.add("gtceu.tooltip.hold_shift", "§7Hold Shift for more info");
        provider.add("gtceu.tooltip.hold_ctrl", "§7Hold Ctrl for more info");
        provider.add("gtceu.tooltip.fluid_pipe_hold_shift", "§7Hold Shift to show fluid containment info");
        provider.add("gtceu.tooltip.tool_fluid_hold_shift",
                "§7Hold Shift to show fluid containment and tool info");
        provider.add("metaitem.generic.fluid_container.tooltip", "%d / %d mB %s");
        provider.add("metaitem.generic.electric_item.tooltip", "%d / %d EU · Tier: %s");
        provider.add("metaitem.generic.electric_item.stored", "%d / %d EU (%s)");
        provider.add("metaitem.electric.discharge_mode.enabled", "§eDischarge Mode Enabled");
        provider.add("metaitem.electric.discharge_mode.disabled", "§eDischarge Mode Disabled");
        provider.add("metaitem.electric.discharge_mode.tooltip", "§7Sneak-right-click to toggle discharge mode");
        provider.add("metaitem.dust.tooltip.purify", "§7Right-click a water cauldron to get clean dust");
        provider.add("metaitem.crushed.tooltip.purify", "§7Right-click a water cauldron to get Purified Ore");
        provider.add("metaitem.int_circuit.configuration", "§7Configuration: %d");

        provider.add("metaitem.machine_configuration.mode", "§aConfiguration Mode:§r %s");
        provider.add("gtceu.mode.fluid", "§9Fluid§r");
        provider.add("gtceu.mode.item", "§6Item§r");
        provider.add("gtceu.mode.both", "§dBoth (Fluid and Item)§r");

        provider.add("gtceu.tool.class.sword", "Sword");
        provider.add("gtceu.tool.class.pickaxe", "Pickaxe");
        provider.add("gtceu.tool.class.shovel", "Shovel");
        provider.add("gtceu.tool.class.axe", "Axe");
        provider.add("gtceu.tool.class.hoe", "Hoe");
        provider.add("gtceu.tool.class.mining_hammer", "Mining Hammer");
        provider.add("gtceu.tool.class.spade", "Spade");
        provider.add("gtceu.tool.class.saw", "Saw");
        provider.add("gtceu.tool.class.hammer", "Hammer");
        provider.add("gtceu.tool.class.mallet", "Soft Mallet");
        provider.add("gtceu.tool.class.wrench", "Wrench");
        provider.add("gtceu.tool.class.file", "File");
        provider.add("gtceu.tool.class.crowbar", "Crowbar");
        provider.add("gtceu.tool.class.screwdriver", "Screwdriver");
        provider.add("gtceu.tool.class.mortar", "Mortar");
        provider.add("gtceu.tool.class.wire_cutter", "Wire Cutter");
        provider.add("gtceu.tool.class.knife", "Knife");
        provider.add("gtceu.tool.class.butchery_knife", "Butchery Knife");
        provider.add("gtceu.tool.class.scythe", "Scythe");
        provider.add("gtceu.tool.class.rolling_pin", "Rolling Pin");
        provider.add("gtceu.tool.class.plunger", "Plunger");
        provider.add("gtceu.tool.class.shears", "Shears");
        provider.add("gtceu.tool.class.drill", "Drill");

        provider.add("argument.medical_condition.id.invalid", "Unknown medical condition %s");
        provider.add("command.gtceu.medical_condition.clear.everything.failed", "Target has no conditions to remove");
        provider.add("command.gtceu.medical_condition.clear.everything.success.multiple",
                "Removed all conditions from %s targets");
        provider.add("command.gtceu.medical_condition.clear.everything.success.single",
                "Removed all conditions from %s");
        provider.add("command.gtceu.medical_condition.clear.specific.failed",
                "Target doesn't have the requested condition");
        provider.add("command.gtceu.medical_condition.clear.specific.success.multiple", "Removed %s from %s targets");
        provider.add("command.gtceu.medical_condition.clear.specific.success.single", "Removed %s from %s");

        provider.add("command.gtceu.medical_condition.give.failed", "Unable to apply this condition (invalid target)");
        provider.add("command.gtceu.medical_condition.give.success.multiple", "Applied %s to %s targets");
        provider.add("command.gtceu.medical_condition.give.success.single", "Applied %s to %s");

        provider.add("command.gtceu.medical_condition.get", "%s has:");
        provider.add("command.gtceu.medical_condition.get.empty", "%s is perfectly healthy.");
        provider.add("command.gtceu.medical_condition.get.element", "- %s for %s");
        provider.add("command.gtceu.medical_condition.get.element.permanent",
                "- %s for %s (permanent)");

        provider.add("command.gtceu.medical_condition.get.symptoms.empty", "%s has no symptoms.");
        provider.add("command.gtceu.medical_condition.get.symptoms", "Currently %s has these symptoms:");
        provider.add("command.gtceu.medical_condition.get.symptoms.element", "- %s");

        provider.add("command.gtceu.dump_data.success", "Dumped %s resources from registry %s to %s");
        provider.add("command.gtceu.place_vein.failure", "Failed to place vein %s at %s");
        provider.add("command.gtceu.place_vein.success", "Placed vein %s at %s");
        provider.add("command.gtceu.share_prospection_data.notification", "%s is sharing prospecting data with you!");
        provider.add("command.gtceu.cape.failure.does_not_exist", "Cape %s does not exist");
        provider.add("command.gtceu.cape.give.failed", "No new capes were unlocked");
        provider.add("command.gtceu.cape.give.success.multiple", "Unlocked %s capes for %s players");
        provider.add("command.gtceu.cape.give.success.single", "Unlocked %s capes for %s");
        provider.add("command.gtceu.cape.take.failed", "No capes could be removed");
        provider.add("command.gtceu.cape.take.success.multiple", "Took %s capes from %s players");
        provider.add("command.gtceu.cape.take.success.single", "Took %s capes from %s");
        provider.add("command.gtceu.cape.use.failed",
                "%s can't use cape %s because they don't have it (or it doesn't exist)!");
        provider.add("command.gtceu.cape.use.success", "%s is now using cape %s");
        provider.add("command.gtceu.cape.use.success.none", "%s is no longer using a cape");

        provider.add("tooltip.gtceu.medical_condition.description", "§c§lHAZARDOUS §7Hold Shift to show details");
        provider.add("tooltip.gtceu.medical_condition.description_shift", "§c§lHAZARDOUS:");
        provider.add("symptom.gtceu.death", "Death");
        provider.add("symptom.gtceu.random_damage", "Occasional damage");
        provider.add("symptom.gtceu.health_debuff", "Lowered maximum health");
        provider.add("symptom.gtceu.air_supply_debuff", "Lowered lung capacity");
        provider.add("symptom.gtceu.mining_fatigue", "Fatigue");
        provider.add("symptom.gtceu.weakness", "Weakness");
        provider.add("symptom.gtceu.slowness", "Slowness");
        provider.add("symptom.gtceu.blindness", "Blindness");
        provider.add("symptom.gtceu.darkness", "Darkness");
        provider.add("symptom.gtceu.nausea", "Nausea");
        provider.add("symptom.gtceu.wither", "Necrosis");
        provider.add("symptom.gtceu.weak_poisoning", "Weak poisoning");
        provider.add("symptom.gtceu.poisoning", "Poisoning");
        provider.add("symptom.gtceu.hunger", "Increased appetite");

        provider.add("tooltip.gtceu.hazard_trigger", "§7Caused by:");
        provider.add("tooltip.gtceu.hazard_trigger.protection", "§7Protects from:");
        provider.add("tooltip.gtceu.hazard_trigger.inhalation", "Inhalation");
        provider.add("tooltip.gtceu.hazard_trigger.any", "Any contact");
        provider.add("tooltip.gtceu.hazard_trigger.skin_contact", "Skin contact");
        provider.add("tooltip.gtceu.hazard_trigger.none", "Nothing");

        provider.add("tooltip.gtceu.antidote.description", "§aAntidote §7Hold Shift to show details");
        provider.add("tooltip.gtceu.antidote.description_shift", "§aCures these conditions:");
        provider.add("tooltip.gtceu.antidote.description.effect_removed",
                "§7Removes §f%s%%§7 of current conditions' effects");
        provider.add("tooltip.gtceu.antidote.description.effect_removed.all",
                "§7Removes all of current conditions' effects");

        provider.add("gtceu.multiblock.dimension", "§eDimensions: §r%sx%sx%s");

        provider.add("item.gtceu.tool.replace_tool_head", "§7Craft with a new tool head to replace it");
        provider.add("item.gtceu.tool.usable_as", "§8Usable as: §f%s");
        provider.add("item.gtceu.tool.behavior.silk_ice", "§bIce Cutter: §fHarvests ice intact");
        provider.add("item.gtceu.tool.behavior.torch_place", "§eSpelunker: §fPlaces torches on right-click");
        provider.add("item.gtceu.tool.behavior.tree_felling", "§4Lumberjack: §fFells whole trees");
        provider.add("item.gtceu.tool.behavior.strip_log", "§5Artisan: §fStrips logs");
        provider.add("item.gtceu.tool.behavior.scrape", "§bPolisher: §fRemoves oxidation");
        provider.add("item.gtceu.tool.behavior.remove_wax", "§6Cleaner: §fRemoves wax");
        provider.add("item.gtceu.tool.behavior.shield_disable", "§cBrute: §fDisables shields");
        provider.add("item.gtceu.tool.behavior.relocate_mining", "§2Magnetic: §fPulls in mined blocks and mob drops");
        provider.add("item.gtceu.tool.behavior.aoe_mining", "§5Area of Effect: §f%sx%sx%s");
        provider.add("item.gtceu.tool.behavior.ground_tilling", "§eFarmer: §fTills the ground");
        provider.add("item.gtceu.tool.behavior.grass_path", "§eLandscaper: §fCreates dirt paths");
        provider.add("item.gtceu.tool.behavior.rail_rotation", "§eRailroad Engineer: §fRotates rails");
        provider.add("item.gtceu.tool.behavior.crop_harvesting", "§aHarvester: §fHarvests crops");
        provider.add("item.gtceu.tool.behavior.plunger", "§9Plumber: §fDrains fluids");
        provider.add("item.gtceu.tool.behavior.block_rotation", "§2Mechanic: §fRotates blocks");
        provider.add("item.gtceu.tool.behavior.dowse_campfire", "§6Firefighter: §fDouses campfires");
        provider.add("item.gtceu.tool.behavior.damage_boost", "§4Damage Boost: §fExtra damage against %s");
        provider.add("item.gtceu.tool.behavior.shears", "§aGardener: §fShears blocks and mobs");
        provider.add("item.gtceu.tool.behavior.prospecting.ore", "Found ore: %s");
        provider.add("item.gtceu.tool.behavior.prospecting.air", "Found an air pocket");
        provider.add("item.gtceu.tool.behavior.prospecting.water", "Found water");
        provider.add("item.gtceu.tool.behavior.prospecting.lava", "Found lava");
        provider.add("item.gtceu.tool.behavior.prospecting.changing", "Detected a change in material");
        replace(provider, "item.gtceu.tool.sword", "%s Sword");
        replace(provider, "item.gtceu.tool.pickaxe", "%s Pickaxe");
        replace(provider, "item.gtceu.tool.shovel", "%s Shovel");
        replace(provider, "item.gtceu.tool.axe", "%s Axe");
        replace(provider, "item.gtceu.tool.hoe", "%s Hoe");
        replace(provider, "item.gtceu.tool.saw", "%s Saw");
        replace(provider, "item.gtceu.tool.hammer", "%s Hammer");
        provider.add("item.gtceu.tool.hammer.tooltip", "§8Crushes blocks instead of harvesting them");
        replace(provider, "item.gtceu.tool.mallet", "%s Soft Mallet");
        multilineLang(provider, "gtceu.gui.enchantment_slot.tooltip",
                "§fEnchantment Slot§r\n§7Place an §6enchanted book§7 here\n" +
                        "§7§6Fortune§7 above the miner's own adds drops, §6Efficiency§7 speeds up mining.\n" +
                        "§7§6Unbreaking§7 lowers energy use\n" +
                        "§7The first two use §cextra energy§7 in proportion\n" +
                        "§7§6Silk Touch§7 disables Fortune.\n" +
                        "§cEfficiency weakens when energy runs short");
        multilineLang(provider, "item.gtceu.tool.mallet.tooltip",
                "§8Sneak to pause the machine after the current recipe\n§8Stops or starts machines");
        replace(provider, "item.gtceu.tool.wrench", "%s Wrench");
        provider.add("item.gtceu.tool.wrench.tooltip", "§8Hold left-click to dismantle machines");
        replace(provider, "item.gtceu.tool.file", "%s File");
        replace(provider, "item.gtceu.tool.crowbar", "%s Crowbar");
        provider.add("item.gtceu.tool.crowbar.tooltip", "§8Removes covers");
        replace(provider, "item.gtceu.tool.screwdriver", "%s Screwdriver");
        provider.add("item.gtceu.tool.screwdriver.tooltip", "§8Adjusts covers and machines");
        replace(provider, "item.gtceu.tool.mortar", "%s Mortar");
        replace(provider, "item.gtceu.tool.wire_cutter", "%s Wire Cutter");
        replace(provider, "item.gtceu.tool.knife", "%s Knife");
        replace(provider, "item.gtceu.tool.butchery_knife", "%s Butchery Knife");
        provider.add("item.gtceu.tool.butchery_knife.tooltip", "§8Has a slow attack rate");
        replace(provider, "item.gtceu.tool.scythe", "%s Scythe");
        provider.add("item.gtceu.tool.scythe.tooltip", "§8Because a scythe doesn't make sense");
        replace(provider, "item.gtceu.tool.rolling_pin", "%s Rolling Pin");
        replace(provider, "item.gtceu.tool.lv_drill", "%s Drill (LV)");
        replace(provider, "item.gtceu.tool.mv_drill", "%s Drill (MV)");
        replace(provider, "item.gtceu.tool.hv_drill", "%s Drill (HV)");
        replace(provider, "item.gtceu.tool.ev_drill", "%s Drill (EV)");
        replace(provider, "item.gtceu.tool.iv_drill", "%s Drill (IV)");
        replace(provider, "item.gtceu.tool.lv_wirecutter", "%s Wire Cutter (LV)");
        replace(provider, "item.gtceu.tool.hv_wirecutter", "%s Wire Cutter (HV)");
        replace(provider, "item.gtceu.tool.iv_wirecutter", "%s Wire Cutter (IV)");
        replace(provider, "item.gtceu.tool.mining_hammer", "%s Mining Hammer");
        provider.add("item.gtceu.tool.mining_hammer.tooltip",
                "§8Mines a large area at once (unless you're sneaking)");
        replace(provider, "item.gtceu.tool.spade", "%s Spade");
        provider.add("item.gtceu.tool.spade.tooltip", "§8Mines a large area at once (unless you're sneaking)");
        replace(provider, "item.gtceu.tool.lv_chainsaw", "%s Chainsaw (LV)");
        replace(provider, "item.gtceu.tool.mv_chainsaw", "%s Chainsaw (MV)");
        replace(provider, "item.gtceu.tool.hv_chainsaw", "%s Chainsaw (HV)");
        replace(provider, "item.gtceu.tool.iv_chainsaw", "%s Chainsaw (IV)");
        replace(provider, "item.gtceu.tool.lv_wrench", "%s Wrench (LV)");
        provider.add("item.gtceu.tool.lv_wrench.tooltip", "§8Hold left-click to dismantle machines");
        replace(provider, "item.gtceu.tool.hv_wrench", "%s Wrench (HV)");
        provider.add("item.gtceu.tool.hv_wrench.tooltip", "§8Hold left-click to dismantle machines");
        replace(provider, "item.gtceu.tool.iv_wrench", "%s Wrench (IV)");
        provider.add("item.gtceu.tool.iv_wrench.tooltip", "§8Hold left-click to dismantle machines");
        replace(provider, "item.gtceu.tool.buzzsaw", "%s Buzzsaw (LV)");
        provider.add("item.gtceu.tool.buzzsaw.tooltip", "§8Not suitable for harvesting blocks");
        replace(provider, "item.gtceu.tool.lv_screwdriver", "%s Screwdriver (LV)");
        provider.add("item.gtceu.tool.lv_screwdriver.tooltip", "§8Adjusts covers and machines");
        replace(provider, "item.gtceu.tool.hv_screwdriver", "%s Screwdriver (HV)");
        provider.add("item.gtceu.tool.hv_screwdriver.tooltip", "§8Adjusts covers and machines");
        replace(provider, "item.gtceu.tool.iv_screwdriver", "%s Screwdriver (IV)");
        provider.add("item.gtceu.tool.iv_screwdriver.tooltip", "§8Adjusts covers and machines");
        replace(provider, "item.gtceu.tool.plunger", "%s Plunger");
        provider.add("item.gtceu.tool.plunger.tooltip", "§8Removes fluids from machines");
        replace(provider, "item.gtceu.tool.shears", "%s Shears");
        provider.add("item.gtceu.tool.tooltip.crafting_uses", "%s §aCrafting Uses");
        provider.add("item.gtceu.tool.tooltip.max_uses", "%s §eTotal Durability");
        provider.add("item.gtceu.tool.tooltip.general_uses", "%s §bDurability");
        provider.add("item.gtceu.tool.tooltip.attack_damage", "%s §cAttack Damage");
        provider.add("item.gtceu.tool.tooltip.attack_speed", "%s §9Attack Speed");
        provider.add("item.gtceu.tool.tooltip.mining_speed", "%s §dMining Speed");
        provider.add("item.gtceu.tool.tooltip.harvest_level", "Harvest Level %s");
        provider.add("item.gtceu.tool.tooltip.harvest_level_extra", "Harvest Level %s §f(%s§f)");
        multiLang(provider, "item.gtceu.tool.harvest_level", "§8Wood", "§7Stone", "§aIron", "§bDiamond",
                "§dNetherite",
                "§9Duranium", "§cNeutronium");
        provider.add("item.gtceu.tool.tooltip.repair_info", "§8Hold Shift to show repair info");
        provider.add("item.gtceu.tool.tooltip.repair_material", "§8Repair with: %s");
        provider.add("item.gtceu.tool.tooltip.innate_enchantments", "§5Innate Enchantments:");
        provider.add("item.gtceu.tool.aoe.rows", "Rows");
        provider.add("item.gtceu.tool.aoe.columns", "Columns");
        provider.add("item.gtceu.tool.aoe.layers", "Layers");

        provider.add("item.gtceu.armor.helmet", "%s Helmet");
        provider.add("item.gtceu.armor.chestplate", "%s Chestplate");
        provider.add("item.gtceu.armor.leggings", "%s Leggings");
        provider.add("item.gtceu.armor.boots", "%s Boots");

        provider.add("item.gtceu.turbine_rotor.tooltip", "§7Turbine rotors for your power station");
        provider.add("metaitem.clipboard.tooltip",
                "Can be written on without any writing instrument. Right-click a wall to place it, sneak-right-click to remove it.");
        provider.add("metaitem.behavior.mode_switch.tooltip", "§7Sneak-right-click to switch modes");
        provider.add("metaitem.behavior.mode_switch.mode_switched", "§eMode set to: %s");
        provider.add("metaitem.behavior.mode_switch.current_mode", "Mode: %s");
        provider.add("metaitem.tool.tooltip.primary_material", "§fMaterial: %s");
        provider.add("metaitem.tool.tooltip.durability", "§fDurability: %s / %s");
        provider.add("metaitem.tool.tooltip.rotor.efficiency", "§fTurbine Efficiency: %s%%");
        provider.add("metaitem.tool.tooltip.rotor.power", "§fTurbine Power: %s%%");
        // GTO: infinite spray can
        provider.add("behaviour.infinite_spray_can.solvent", "Solvent");
        // GTO: coated turbine rotors, English from GTOCore
        provider.add("metaitem.tool.tooltip.rotor.coating_durability", "Coating Durability: %s / %s");
        provider.add("metaitem.tool.tooltip.rotor.coating", "§7Coating Material: %s");
        provider.add("metaitem.tool.tooltip.rotor.efficiency_formula", "§7Efficiency: %s");
        provider.add("metaitem.tool.tooltip.rotor.coating.ench.unbreaking",
                "Durability Loss with Unbreaking: 1/%s");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.0", "§6Coating Mechanism:");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.1",
                "§bThe coating is a barrier that absorbs rotor wear. When rotor A has coating B, the durability of coating B is §d4 × max(B / 10, min(B - A, B / 2)).");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.2",
                "§bEach time the rotor is damaged, there is a 95% chance that the coating's durability is used first. Once it is used up, the rotor's own durability is used");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.0.magic",
                "§dMagical§6 Coating Mechanism:");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.1.magic",
                "§bA §dmagical§b coating no longer works as a barrier. Instead, 30% of the magical material's bonus properties are added to rotor efficiency and turbine power");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.2.magic",
                "§bWhen the rotor's own durability is used, the §dmagical§b coating also loses durability. Once the coating's durability is used up, rotor efficiency and turbine power return to their original values");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.3.magic",
                "§bWhen rotor A has coating B, the durability of coating B is §d4 × max(B / 10, min(B - A, B / 2))");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.4.magic",
                "§bA §dmagical§b coating also lets the rotor be enchanted, but the enchantments stop working once the coating's durability is used up");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.5.magic",
                "§bUnbreaking gives the rotor a chance not to use coating durability, up to level 3, with the same formula as in vanilla");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.6.magic",
                "§bEfficiency increases rotor efficiency by 10% per level (multiplied separately), up to level 5");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.7.magic",
                "§bMending lets a running large turbine repair the rotor and its coating with experience fluid, up to 10 durability per level every 20 ticks. Each point of durability takes 100 mB, ten times the usual cost");
        provider.add("metaitem.tool.tooltip.rotor.coating.tooltip.8.magic",
                "§bPower increases turbine power by 5% per level (multiplied separately), up to level 5");
        provider.add("item.gtceu.ulv_voltage_coil.tooltip", "§7Primitive Coil");
        provider.add("item.gtceu.lv_voltage_coil.tooltip", "§7Basic Coil");
        provider.add("item.gtceu.mv_voltage_coil.tooltip", "§7Good Coil");
        provider.add("item.gtceu.hv_voltage_coil.tooltip", "§7Advanced Coil");
        provider.add("item.gtceu.ev_voltage_coil.tooltip", "§7Extreme Coil");
        provider.add("item.gtceu.iv_voltage_coil.tooltip", "§7Elite Coil");
        provider.add("item.gtceu.luv_voltage_coil.tooltip", "§7Master Coil");
        provider.add("item.gtceu.zpm_voltage_coil.tooltip", "§7Super Coil");
        provider.add("item.gtceu.uv_voltage_coil.tooltip", "§7Ultimate Coil");
        provider.add("item.gtceu.uhv_voltage_coil.tooltip", "§7Ultra Coil");
        provider.add("item.gtceu.uev_voltage_coil.tooltip", "§7Unreal Coil");
        provider.add("item.gtceu.uiv_voltage_coil.tooltip", "§7Insane Coil");
        provider.add("item.gtceu.uxv_voltage_coil.tooltip", "§7Epic Coil");
        provider.add("item.gtceu.opv_voltage_coil.tooltip", "§7Legendary Coil");
        provider.add("item.gtceu.max_voltage_coil.tooltip", "§7Maximum Coil");
        provider.add("metaitem.record.sus.tooltip", "§7Leonz - Among Us Drip");
        provider.add("item.gtceu.nan_certificate.tooltip", "§7Challenge Accepted!");
        provider.add("item.gtceu.blacklight.tooltip", "§7Long-wave §dultraviolet§7 light source");
        provider.add("gui.widget.incrementButton.default_tooltip",
                "Hold Shift, Ctrl or both to change the amount");
        provider.add("gtceu.recipe_type.show_recipes", "Show Recipes");
        multilineLang(provider, "gtceu.recipe_memory_widget.tooltip",
                "§7Left-click to automatically put this recipe into the crafting grid\n§7Shift + click to lock or unlock this recipe");
        provider.add("gui.gtceu.cover.direction", "Direction: §r%s");
        provider.add("cover.filter.blacklist.disabled", "Whitelist");
        provider.add("cover.filter.blacklist.enabled", "Blacklist");
        provider.add("cover.tag_filter.title", "Tag Filter");
        multilineLang(provider, "cover.id_filter.info",
                "§bFilter by registry id§r: separate entries with commas / spaces, multiple allowed.\n" +
                        "Mod id only (§6minecraft§r) matches the whole mod; §6minecraft:iron§r matches ids starting with it; without a colon the path prefix works too (§6iron§r).");
        provider.add("cover.nbt_filter.slot.tooltip", "Put an item here to copy its data");
        provider.add("cover.durability_filter.min", "Min Durability (%)");
        provider.add("cover.durability_filter.max", "Max Durability (%)");
        provider.add("cover.durability_filter.reverse", "Outside Range");
        provider.add("cover.durability_filter.info",
                "Matches by remaining durability in percent (0–100). Items without durability never match; turn the switch on to match outside the range.");
        multilineLang(provider, "cover.tag_filter.info",
                """
                        §bAccepts complex expressions
                        §6a & b§r = AND
                        §6a | b§r = OR
                        §6a ^ b§r = XOR
                        §6!a§r = NOT
                        §6(a)§r for grouping
                        §6*§r for wildcard
                        §6$§r for untagged
                        §bTags come in the form "namespace:tag/subtype"
                        The "c:" namespace is assumed if none is given
                        §bExample: §6*dusts/gold | (gtceu:circuits & !*lv)
                        This matches all gold dusts or all circuits except LV ones""");
        provider.add("cover.tag_filter.test_slot.info",
                "Insert an item to test whether it matches the filter expression");
        provider.add("cover.tag_filter.matches", "Item matches");
        provider.add("cover.tag_filter.matches_not", "Item does not match");
        provider.add("cover.fluid_filter.title", "Fluid Filter");
        multilineLang(provider, "cover.fluid_filter.config_amount",
                "Scroll up to increase the amount, scroll down to decrease it\nShift: §610x§r · Ctrl: §e100x§r · Shift + Ctrl: §a1000x\nRight-click to increase the amount, left-click to decrease it\nHold Shift to double or halve it\nMiddle-click to clear");
        provider.add("cover.fluid_filter.mode.filter_fill", "Filter Fill");
        provider.add("cover.fluid_filter.mode.filter_drain", "Filter Drain");
        provider.add("cover.fluid_filter.mode.filter_both", "Filter Fill and Drain");
        provider.add("cover.item_filter.title", "Item Filter");
        provider.add("cover.storage.title", "Storage Cover");
        provider.add("cover.filter.mode.title", "Filter Mode");
        provider.add("cover.filter.mode.filter_insert", "Filter Insert");
        provider.add("cover.filter.mode.filter_extract", "Filter Extract");
        provider.add("cover.filter.mode.filter_both", "Filter Insert and Extract");
        provider.add("cover.manual.mode.title", "Manual I/O");
        provider.add("cover.manual.mode.disabled", "§bDisabled§r");
        provider.add("cover.manual.mode.filtered", "§bFiltered§r");
        provider.add("cover.manual.mode.unfiltered", "§bUnfiltered§r");
        provider.add("cover.item_filter.ignore_damage.enabled", "Ignore Damage");
        provider.add("cover.item_filter.ignore_damage.disabled", "Respect Damage");
        provider.add("cover.item_filter.ignore_nbt.enabled", "Ignore NBT");
        provider.add("cover.item_filter.ignore_nbt.disabled", "Respect NBT");
        provider.add("cover.voiding.voiding_mode.void_any", "Void Matching");
        provider.add("cover.voiding.voiding_mode.void_overflow", "Void Overflow");
        multilineLang(provider, "cover.voiding.voiding_mode.description",
                "§eVoid Matching§r: voids anything that matches the filter\n§eVoid Overflow§r: voids anything that matches the filter beyond the set amount");
        provider.add("cover.fluid.voiding.title", "Fluid Voiding Settings");
        provider.add("cover.fluid.voiding.advanced.title", "Advanced Fluid Voiding Settings");
        provider.add("cover.item.voiding.title", "Item Voiding Settings");
        provider.add("cover.item.voiding.advanced.title", "Advanced Item Voiding Settings");
        provider.add("cover.voiding.label.disabled", "Disabled");
        provider.add("cover.voiding.label.enabled", "Enabled");
        provider.add("cover.voiding.tooltip",
                "§cWARNING!§7 Setting this to \"Enabled\" means that fluids or items WILL be voided");
        provider.add("cover.voiding.message.disabled", "Voiding Cover Disabled");
        provider.add("cover.voiding.message.enabled", "Voiding Cover Enabled");
        provider.add("cover.item_smart_filter.title", "Smart Item Filter");
        provider.add("cover.item_smart_filter.recipe_type", "Recipe Type");
        provider.add("cover.item_smart_filter.filtering_mode.electrolyzer", "Electrolyzer");
        provider.add("cover.item_smart_filter.filtering_mode.centrifuge", "Centrifuge");
        provider.add("cover.item_smart_filter.filtering_mode.sifter", "Sifter");
        multilineLang(provider, "cover.item_smart_filter.filtering_mode.description",
                "Select the machine this smart filter uses for filtering\nIt automatically picks the right portions of items for the Robot Arm");
        provider.add("cover.conveyor.title", "Conveyor Cover Settings (%s)");
        provider.add("cover.conveyor.transfer_rate", "§7items/s");
        provider.add("cover.conveyor.mode", "Mode: %s");
        provider.add("cover.conveyor.mode.export", "Mode: Export");
        provider.add("cover.conveyor.mode.import", "Mode: Import");
        provider.add("cover.distribution.mode.title", "Distribution Mode");
        provider.add("cover.distribution.mode.round_robin_global", "Round Robin");
        provider.add("cover.distribution.mode.round_robin_prio", "Round Robin with Restriction");
        provider.add("cover.distribution.mode.insert_first", "Priority");
        multilineLang(provider, "cover.conveyor.distribution.round_robin_global",
                "Distribution Mode: §bRound Robin\n§7Splits items equally across connected inventories");
        multilineLang(provider, "cover.conveyor.distribution.round_robin_prio",
                "Distribution Mode: §bRound Robin with Restriction\n§7Tries to split items equally across connected inventories.\n§7Will not send items down Restrictive item pipes unless no other paths are available.");
        multilineLang(provider, "cover.conveyor.distribution.insert_first",
                "Distribution Mode: §bPriority\n§7Will insert into the first inventory with the highest priority it can find.\n§7Restrictive item pipes lower the priority of a path.");
        multilineLang(provider, "cover.conveyor.blocks_input.enabled",
                "If enabled, items cannot be inserted while the cover is set to pull items from the inventory into the pipe.\n§aEnabled");
        multilineLang(provider, "cover.conveyor.blocks_input.disabled",
                "If enabled, items cannot be inserted while the cover is set to pull items from the inventory into the pipe.\n§cDisabled");

        // TODO edit to be descriptions
        provider.add("cover.universal.manual_import_export.mode.disabled",
                "Manual I/O: §bDisabled\n§7Items and fluids only move as specified by the cover and its filter");
        provider.add("cover.universal.manual_import_export.mode.filtered",
                "Manual I/O: §bFiltered\n§7Items and fluids that match the filter (if any) can be extracted and inserted independently of the cover mode");
        provider.add("cover.universal.manual_import_export.mode.unfiltered",
                "Manual I/O: §bUnfiltered\n§7Items and fluids can be moved independently of the cover mode. The filter only applies to what this cover itself inserts or extracts.");
        multilineLang(provider, "cover.universal.manual_import_export.mode.description",
                "§eDisabled§r: items and fluids only move as specified by the cover and its filter\n§eAllow Filtered§r: items and fluids that match the filter (if any) can be extracted and inserted independently of the cover mode\n§eAllow Unfiltered§r: items and fluids can be moved independently of the cover mode. The filter only applies to what this cover itself inserts or extracts.");

        provider.add("cover.conveyor.item_filter.title", "Item Filter");
        multiLang(provider, "cover.conveyor.tag.title", "Tag Name",
                "(use * for wildcard)");
        provider.add("cover.robotic_arm.transfer_mode.title", "Transfer Mode");
        provider.add("cover.robotic_arm.transfer_mode.transfer_any", "Transfer Any");
        provider.add("cover.robotic_arm.transfer_mode.transfer_exact", "Supply Exact");
        provider.add("cover.robotic_arm.transfer_mode.keep_exact", "Keep Exact");
        multilineLang(provider, "cover.robotic_arm.transfer_mode.description",
                "§eTransfer Any§r: the cover transfers as many items matching its filter as possible\n§eSupply Exact§r: the cover transfers items in portions of the size set in the item filter's slots, or under this button for a tag filter. If there are fewer items than one portion, nothing is moved.\n§eKeep Exact§r: the cover keeps the set amount of items in the destination and supplies more if needed\n§7Tip: left-click or right-click a filter slot to change the item amount, hold Shift to change it faster");
        provider.add("cover.pump.title", "Pump Cover Settings (%s)");
        provider.add("cover.pump.transfer_rate", "%s");
        provider.add("cover.pump.mode.export", "Mode: Export");
        provider.add("cover.pump.mode.import", "Mode: Import");
        provider.add("cover.pump.fluid_filter.title", "Fluid Filter");
        provider.add("cover.bucket.mode.bucket", "B");
        provider.add("cover.bucket.mode.milli_bucket", "mB");
        provider.add("cover.fluid_regulator.title", "Fluid Regulator Settings (%s)");
        multilineLang(provider, "cover.fluid_regulator.transfer_mode.description",
                "§eTransfer Any§r: the cover transfers as much fluid matching its filter as possible\n§eSupply Exact§r: the cover transfers fluids in portions of the size set in the window under this button. If there is less fluid than one portion, nothing is moved.\n§eKeep Exact§r: the cover keeps the set amount of fluid in the destination and supplies more if needed\n§7Tip: Shift + click changes the amount by 10x, Ctrl + click by 100x");
        provider.add("cover.fluid_regulator.supply_exact", "Supply Exact: %s");
        provider.add("cover.fluid_regulator.keep_exact", "Keep Exact: %s");
        provider.add("cover.machine_controller.title", "Machine Controller Settings");
        provider.add("cover.machine_controller.normal", "Normal");
        provider.add("cover.machine_controller.inverted", "Inverted");
        multilineLang(provider, "cover.machine_controller.invert.enabled",
                "§eInverted§r: the cover requires a signal stronger than the set redstone level to run");
        multilineLang(provider, "cover.machine_controller.invert.disabled",
                "§eNormal§r: the cover requires a signal weaker than the set redstone level to run");
        provider.add("cover.machine_controller.control", "Controller Target");
        provider.add("cover.machine_controller.redstone", "Min Redstone Strength: %d");
        provider.add("cover.machine_controller.suspend_powerfail", "Prevent Power Failing:");
        provider.add("cover.recipe_handler_control.status.on", "Enabled");
        provider.add("cover.recipe_handler_control.status.off", "Disabled");
        provider.add("cover.recipe_handler_control.redstone_blocked", "Cut by Redstone");
        provider.add("cover.recipe_handler_control.enabled", "Recipe Handling");
        provider.add("cover.recipe_handler_control.enabled.tooltip",
                "Same switch as the hatch's own button: off means recipes ignore this hatch; on means it supplies inputs and accepts outputs.");
        provider.add("cover.recipe_handler_control.inverted", "Inverted");
        provider.add("cover.recipe_handler_control.inverted.tooltip",
                "Normal: allows while the signal is at or above the minimum strength. Inverted: allows while it is below.");
        provider.add("cover.recipe_handler_control.min_strength", "Minimum Signal");
        provider.add("cover.recipe_handler_control.min_strength.tooltip",
                "0 ignores redstone, so only the switch decides.");
        provider.add("item.gtceu.recipe_handler_control_cover.tooltip.0",
                "§7Controls whether the item bus or fluid hatch it is attached to takes part in recipes");
        provider.add("item.gtceu.recipe_handler_control_cover.tooltip.1",
                "§7A disabled hatch supplies nothing, consumes nothing and accepts no outputs; automation keeps working");
        provider.add("item.gtceu.recipe_handler_control_cover.tooltip.2",
                "§7Minimum signal 0 ignores redstone; higher values cut recipe handling while the signal forbids it and restore it afterwards");
        provider.add("gtceu.machine.recipe_handling.enabled",
                "Recipe Handling: Enabled. This hatch takes part in recipes; click to disable it.");
        provider.add("gtceu.machine.recipe_handling.disabled",
                "Recipe Handling: Disabled. Recipes ignore this hatch: no matching, no consumption and no output. Automation keeps working; click to enable it.");
        provider.add("gtceu.machine.anti_clog.enabled",
                "Anti-Clog: Enabled. Each item occupies at most one input slot, so one ingredient cannot fill them all.");
        provider.add("gtceu.machine.anti_clog.disabled",
                "Anti-Clog: Disabled. The same item may fill all input slots.");
        provider.add("gtceu.gui.overclock_count.title", "Overclock Count Limit: %s");
        provider.add("gtceu.gui.overclock_count.tooltip",
                "How many times recipes may overclock; 0 disables overclocking. Left-click or scroll up raises it, right-click or scroll down lowers it, middle-click resets it.");
        provider.add("cover.advanced_machine_controller.section", "Auto Restart");
        provider.add("cover.advanced_machine_controller.status", "Restart State: %s");
        provider.add("cover.advanced_machine_controller.status.off", "Off");
        provider.add("cover.advanced_machine_controller.status.standby", "Standby");
        provider.add("cover.advanced_machine_controller.status.waiting", "Restarting in %s s");
        provider.add("cover.advanced_machine_controller.auto", "Restart After Power Failure");
        provider.add("cover.advanced_machine_controller.auto.tooltip",
                "After the multiblock suspends itself for lack of power, it restarts once the delay has passed. It does not restart while the redstone condition forbids running.");
        provider.add("cover.advanced_machine_controller.delay", "Restart Delay (s)");
        provider.add("cover.advanced_machine_controller.delay.tooltip", "0 restarts on the next tick.");
        provider.add("item.gtceu.advanced_machine_controller_cover.tooltip.0",
                "§7Includes every function of the Machine Controller Cover");
        provider.add("item.gtceu.advanced_machine_controller_cover.tooltip.1",
                "§7Restarts a multiblock after it suspends itself for lack of power, after a delay of 0 to 3,600 s");
        provider.add("item.gtceu.advanced_machine_controller_cover.tooltip.2",
                "§7Machines turned off by hand or kept off by redstone are not restarted");
        provider.add("cover.machine_controller.mode.machine", "Control Machine");
        provider.add("cover.machine_controller.mode.cover_up", "Control Cover (Top)");
        provider.add("cover.machine_controller.mode.cover_down", "Control Cover (Bottom)");
        provider.add("cover.machine_controller.mode.cover_south", "Control Cover (South)");
        provider.add("cover.machine_controller.mode.cover_north", "Control Cover (North)");
        provider.add("cover.machine_controller.mode.cover_east", "Control Cover (East)");
        provider.add("cover.machine_controller.mode.cover_west", "Control Cover (West)");
        provider.add("cover.machine_controller.cover_not_controllable", "Cover not controllable");
        provider.add("cover.machine_controller.this_cover", "This cover");
        provider.add("cover.enable_with_redstone", "Enable with Redstone");
        provider.add("cover.disable_with_redstone", "Disable with Redstone");
        provider.add("cover.machine_controller.mode.null", "Control Nothing");

        provider.add("cover.ender_link.tooltip.channel_description", "Channel description");
        provider.add("cover.ender_link.tooltip.channel_name", "Channel ID (32-bit hexadecimal value)");
        provider.add("cover.ender_link.description_empty", "Empty Description");
        provider.add("cover.ender_link.tooltip.list_button", "Show channel list");
        provider.add("cover.ender_link.tooltip.clear_button", "Clear channel description");

        provider.add("cover.ender_link.public.tooltip", "Public mode: accessible to all players");
        provider.add("cover.ender_link.protected.tooltip", "Protected mode: accessible to players on the same team");
        provider.add("cover.ender_link.private.tooltip",
                "Private mode: only accessible to the player who placed this cover");

        provider.add("cover.ender_fluid_link.title", "Ender Fluid Link");
        provider.add("cover.ender_item_link.title", "Ender Item Link");
        provider.add("cover.ender_redstone_link.title", "Ender Redstone Link");
        provider.add("cover.ender_fluid_link.iomode.enabled", "I/O Enabled");
        provider.add("cover.ender_fluid_link.iomode.disabled", "I/O Disabled");
        provider.add("cover.detector_base.message_normal_state", "Monitoring Status: Normal");
        provider.add("cover.detector_base.message_inverted_state", "Monitoring Status: Inverted");

        var detectorLatchDescription = """
                Changes the redstone behavior of this cover
                §eContinuous§7: default; outputs 0 below the minimum, 15 above the maximum, and 0–15 in between
                §eLatched§7: outputs 15 until above the maximum, then 0 until below the minimum""";
        multilineLang(provider, "cover.advanced_detector.latch.enabled",
                "Behavior: Latched\n\n" + detectorLatchDescription);
        multilineLang(provider, "cover.advanced_detector.latch.disabled",
                "Behavior: Continuous\n\n" + detectorLatchDescription);

        provider.add("cover.advanced_energy_detector.label", "Advanced Energy Detector Cover");
        provider.add("cover.advanced_energy_detector.min", "Min");
        provider.add("cover.advanced_energy_detector.max", "Max");

        var advancedEnergyDetectorInvertDescription = "Toggle to invert the redstone logic\nBy default, emits redstone below the minimum EU and stops above the maximum EU";
        multilineLang(provider, "cover.advanced_energy_detector.invert.enabled",
                "Output: Inverted\n\n" + advancedEnergyDetectorInvertDescription);
        multilineLang(provider, "cover.advanced_energy_detector.invert.disabled",
                "Output: Normal\n\n" + advancedEnergyDetectorInvertDescription);
        var advancedEnergyDetectorModeDescription = "Switches between EU values and percentages for the minimum and maximum of the attached energy storage";
        multilineLang(provider, "cover.advanced_energy_detector.use_percent.enabled",
                "Mode: Percentage\n\n" + advancedEnergyDetectorModeDescription);
        multilineLang(provider, "cover.advanced_energy_detector.use_percent.disabled",
                "Mode: EU Values\n\n" + advancedEnergyDetectorModeDescription);

        provider.add("cover.advanced_fluid_detector.label", "Advanced Fluid Detector Cover");
        var advancedFluidDetectorInvertDescription = "Toggle to invert the redstone logic\nBy default, emits redstone while the fluid amount is between the minimum and maximum, and stops below the minimum";
        multilineLang(provider, "cover.advanced_fluid_detector.invert.enabled",
                "Output: Inverted\n\n" + advancedFluidDetectorInvertDescription);
        multilineLang(provider, "cover.advanced_fluid_detector.invert.disabled",
                "Output: Normal\n\n" + advancedFluidDetectorInvertDescription);
        provider.add("cover.advanced_fluid_detector.max", "Max Fluid (mB)");
        provider.add("cover.advanced_fluid_detector.min", "Min Fluid (mB)");

        provider.add("cover.advanced_item_detector.label", "Advanced Item Detector Cover");
        var advancedItemDetectorInvertDescription = "Toggle to invert the redstone logic\nBy default, emits redstone while the item amount is between the minimum and maximum, and stops below the minimum";
        multilineLang(provider, "cover.advanced_item_detector.invert.enabled",
                "Output: Inverted\n\n" + advancedItemDetectorInvertDescription);
        multilineLang(provider, "cover.advanced_item_detector.invert.disabled",
                "Output: Normal\n\n" + advancedItemDetectorInvertDescription);
        provider.add("cover.advanced_item_detector.max", "Max Items");
        provider.add("cover.advanced_item_detector.min", "Min Items");
        provider.add("cover.shutter.message.enabled", "Shutter Closed");
        provider.add("cover.shutter.message.disabled", "Shutter Opened");

        provider.add("item.gtceu.bucket", "%s Bucket");

        replace(provider, GTBlocks.BATTERY_EMPTY_TIER_I.get().getDescriptionId(), "Empty Tier I Capacitor");
        replace(provider, GTBlocks.BATTERY_LAPOTRONIC_EV.get().getDescriptionId(), "EV Lapotronic Capacitor");
        replace(provider, GTBlocks.BATTERY_LAPOTRONIC_IV.get().getDescriptionId(), "IV Lapotronic Capacitor");
        replace(provider, GTBlocks.BATTERY_EMPTY_TIER_II.get().getDescriptionId(), "Empty Tier II Capacitor");
        replace(provider, GTBlocks.BATTERY_LAPOTRONIC_LuV.get().getDescriptionId(), "LuV Lapotronic Capacitor");
        replace(provider, GTBlocks.BATTERY_LAPOTRONIC_ZPM.get().getDescriptionId(), "ZPM Lapotronic Capacitor");
        replace(provider, GTBlocks.BATTERY_EMPTY_TIER_III.get().getDescriptionId(), "Empty Tier III Capacitor");
        replace(provider, GTBlocks.BATTERY_LAPOTRONIC_UV.get().getDescriptionId(), "UV Lapotronic Capacitor");
        replace(provider, GTBlocks.BATTERY_ULTIMATE_UHV.get().getDescriptionId(), "UHV Ultimate Capacitor");

        provider.add("item.netherrack_nether_quartz", "Nether Quartz Ore");
        provider.add("block.gtceu.surface_rock", "%s Surface Rock");

        provider.add("item.gtceu.tiny_gunpowder_dust", "Tiny Pile of Gunpowder");
        provider.add("item.gtceu.small_gunpowder_dust", "Small Pile of Gunpowder");
        provider.add("item.gtceu.tiny_paper_dust", "Tiny Pile of Chad");
        provider.add("item.gtceu.small_paper_dust", "Small Pile of Chad");
        provider.add("item.gtceu.paper_dust", "Chad");
        provider.add("item.gtceu.tiny_rare_earth_dust", "Tiny Pile of Rare Earth");
        provider.add("item.gtceu.small_rare_earth_dust", "Small Pile of Rare Earth");
        provider.add("item.gtceu.rare_earth_dust", "Rare Earth");
        provider.add("item.gtceu.tiny_ash_dust", "Tiny Pile of Ashes");
        provider.add("item.gtceu.small_ash_dust", "Small Pile of Ashes");
        provider.add("item.gtceu.ash_dust", "Ashes");
        provider.add("item.gtceu.tiny_bone_dust", "Tiny Pile of Bone Meal");
        provider.add("item.gtceu.small_bone_dust", "Small Pile of Bone Meal");
        provider.add("item.gtceu.bone_dust", "Bone Meal");
        provider.add("item.gtceu.refined_cassiterite_sand_ore", "Refined Cassiterite Sand");
        provider.add("item.gtceu.purified_cassiterite_sand_ore", "Purified Cassiterite Sand");
        provider.add("item.gtceu.crushed_cassiterite_sand_ore", "Ground Cassiterite Sand");
        provider.add("item.gtceu.tiny_cassiterite_sand_dust", "Tiny Pile of Cassiterite Sand");
        provider.add("item.gtceu.small_cassiterite_sand_dust", "Small Pile of Cassiterite Sand");
        provider.add("item.gtceu.impure_cassiterite_sand_dust", "Impure Pile of Cassiterite Sand");
        provider.add("item.gtceu.pure_cassiterite_sand_dust", "Purified Pile of Cassiterite Sand");
        provider.add("item.gtceu.cassiterite_sand_dust", "Cassiterite Sand");
        provider.add("item.gtceu.tiny_dark_ash_dust", "Tiny Pile of Dark Ashes");
        provider.add("item.gtceu.small_dark_ash_dust", "Small Pile of Dark Ashes");
        provider.add("item.gtceu.dark_ash_dust", "Dark Ashes");
        provider.add("item.gtceu.tiny_ice_dust", "Tiny Pile of Crushed Ice");
        provider.add("item.gtceu.small_ice_dust", "Small Pile of Crushed Ice");
        provider.add("item.gtceu.ice_dust", "Crushed Ice");
        provider.add("item.gtceu.sugar_gem", "Sugar Cube");
        provider.add("item.gtceu.chipped_sugar_gem", "Small Sugar Cubes");
        provider.add("item.gtceu.flawed_sugar_gem", "Tiny Sugar Cube");
        provider.add("item.gtceu.tiny_rock_salt_dust", "Tiny Pile of Rock Salt");
        provider.add("item.gtceu.small_rock_salt_dust", "Small Pile of Rock Salt");
        provider.add("item.gtceu.impure_rock_salt_dust", "Impure Pile of Rock Salt");
        provider.add("item.gtceu.pure_rock_salt_dust", "Purified Pile of Rock Salt");
        provider.add("item.gtceu.rock_salt_dust", "Rock Salt");
        provider.add("item.gtceu.tiny_salt_dust", "Tiny Pile of Salt");
        provider.add("item.gtceu.small_salt_dust", "Small Pile of Salt");
        provider.add("item.gtceu.impure_salt_dust", "Impure Pile of Salt");
        provider.add("item.gtceu.pure_salt_dust", "Purified Pile of Salt");
        provider.add("item.gtceu.salt_dust", "Salt");
        provider.add("item.gtceu.tiny_wood_dust", "Tiny Pile of Wood Pulp");
        provider.add("item.gtceu.small_wood_dust", "Small Pile of Wood Pulp");
        provider.add("item.gtceu.wood_dust", "Wood Pulp");
        provider.add("item.gtceu.wood_plate", "Wood Plank");
        provider.add("item.gtceu.long_wood_rod", "Long Wood Stick");
        provider.add("item.gtceu.wood_bolt", "Short Wood Stick");
        provider.add("item.gtceu.tiny_treated_wood_dust", "Tiny Pile of Treated Wood Pulp");
        provider.add("item.gtceu.small_treated_wood_dust", "Small Pile of Treated Wood Pulp");
        provider.add("item.gtceu.treated_wood_dust", "Treated Wood Pulp");
        provider.add("item.gtceu.treated_wood_plate", "Treated Wood Plank");
        provider.add("item.gtceu.treated_wood_rod", "Treated Wood Stick");
        provider.add("item.gtceu.long_treated_wood_rod", "Long Treated Wood Stick");
        provider.add("item.gtceu.treated_wood_bolt", "Short Treated Wood Stick");
        provider.add("item.gtceu.glass_gem", "Glass Crystal");
        provider.add("item.gtceu.chipped_glass_gem", "Chipped Glass Crystal");
        provider.add("item.gtceu.flawed_glass_gem", "Flawed Glass Crystal");
        provider.add("item.gtceu.flawless_glass_gem", "Flawless Glass Crystal");
        provider.add("item.gtceu.exquisite_glass_gem", "Exquisite Glass Crystal");
        provider.add("item.gtceu.glass_plate", "Glass Pane");
        provider.add("item.gtceu.tiny_blaze_dust", "Tiny Pile of Blaze Powder");
        provider.add("item.gtceu.small_blaze_dust", "Small Pile of Blaze Powder");
        provider.add("item.gtceu.tiny_sugar_dust", "Tiny Pile of Sugar");
        provider.add("item.gtceu.small_sugar_dust", "Small Pile of Sugar");
        provider.add("item.gtceu.tiny_basaltic_mineral_sand_dust", "Tiny Pile of Basaltic Mineral Sand");
        provider.add("item.gtceu.small_basaltic_mineral_sand_dust", "Small Pile of Basaltic Mineral Sand");
        provider.add("item.gtceu.basaltic_mineral_sand_dust", "Basaltic Mineral Sand");
        provider.add("item.gtceu.tiny_granitic_mineral_sand_dust", "Tiny Pile of Granitic Mineral Sand");
        provider.add("item.gtceu.small_granitic_mineral_sand_dust", "Small Pile of Granitic Mineral Sand");
        provider.add("item.gtceu.granitic_mineral_sand_dust", "Granitic Mineral Sand");
        provider.add("item.gtceu.tiny_garnet_sand_dust", "Tiny Pile of Garnet Sand");
        provider.add("item.gtceu.small_garnet_sand_dust", "Small Pile of Garnet Sand");
        provider.add("item.gtceu.garnet_sand_dust", "Garnet Sand");
        provider.add("item.gtceu.tiny_quartz_sand_dust", "Tiny Pile of Quartz Sand");
        provider.add("item.gtceu.small_quartz_sand_dust", "Small Pile of Quartz Sand");
        provider.add("item.gtceu.quartz_sand_dust", "Quartz Sand");
        provider.add("item.gtceu.tiny_glauconite_sand_dust", "Tiny Pile of Glauconite Sand");
        provider.add("item.gtceu.small_glauconite_sand_dust", "Small Pile of Glauconite Sand");
        provider.add("item.gtceu.glauconite_sand_dust", "Glauconite Sand");
        provider.add("item.gtceu.refined_bentonite_ore", "Refined Bentonite");
        provider.add("item.gtceu.purified_bentonite_ore", "Purified Bentonite");
        provider.add("item.gtceu.crushed_bentonite_ore", "Ground Bentonite");
        provider.add("item.gtceu.tiny_bentonite_dust", "Tiny Pile of Bentonite");
        provider.add("item.gtceu.small_bentonite_dust", "Small Pile of Bentonite");
        provider.add("item.gtceu.impure_bentonite_dust", "Impure Pile of Bentonite");
        provider.add("item.gtceu.pure_bentonite_dust", "Purified Pile of Bentonite");
        provider.add("item.gtceu.bentonite_dust", "Bentonite");
        provider.add("item.gtceu.tiny_fullers_earth_dust", "Tiny Pile of Fuller's Earth");
        provider.add("item.gtceu.small_fullers_earth_dust", "Small Pile of Fuller's Earth");
        provider.add("item.gtceu.fullers_earth_dust", "Fuller's Earth");
        provider.add("item.gtceu.refined_pitchblende_ore", "Refined Pitchblende");
        provider.add("item.gtceu.purified_pitchblende_ore", "Purified Pitchblende");
        provider.add("item.gtceu.crushed_pitchblende_ore", "Ground Pitchblende");
        provider.add("item.gtceu.tiny_pitchblende_dust", "Tiny Pile of Pitchblende");
        provider.add("item.gtceu.small_pitchblende_dust", "Small Pile of Pitchblende");
        provider.add("item.gtceu.impure_pitchblende_dust", "Impure Pile of Pitchblende");
        provider.add("item.gtceu.pure_pitchblende_dust", "Purified Pile of Pitchblende");
        provider.add("item.gtceu.pitchblende_dust", "Pitchblende");
        provider.add("item.gtceu.refined_talc_ore", "Refined Talc");
        provider.add("item.gtceu.purified_talc_ore", "Purified Talc");
        provider.add("item.gtceu.crushed_talc_ore_ore", "Ground Talc");
        provider.add("item.gtceu.tiny_talc_dust", "Tiny Pile of Talc");
        provider.add("item.gtceu.small_talc_dust", "Small Pile of Talc");
        provider.add("item.gtceu.impure_talc_dust", "Impure Pile of Talc");
        provider.add("item.gtceu.pure_talc_dust", "Purified Pile of Talc");
        provider.add("item.gtceu.talc_dust", "Talc");
        provider.add("item.gtceu.tiny_wheat_dust", "Tiny Pile of Flour");
        provider.add("item.gtceu.small_wheat_dust", "Small Pile of Flour");
        provider.add("item.gtceu.wheat_dust", "Flour");
        provider.add("item.gtceu.tiny_meat_dust", "Tiny Pile of Mince Meat");
        provider.add("item.gtceu.small_meat_dust", "Small Pile of Mince Meat");
        provider.add("item.gtceu.meat_dust", "Mince Meat");
        provider.add("item.gtceu.borosilicate_glass_ingot", "Borosilicate Glass Bar");
        provider.add("item.gtceu.fine_borosilicate_glass_wire", "Borosilicate Glass Fibers");
        provider.add("item.gtceu.tiny_platinum_group_sludge_dust", "Tiny Pile of Platinum Group Sludge");
        provider.add("item.gtceu.small_platinum_group_sludge_dust", "Small Pile of Platinum Group Sludge");
        provider.add("item.gtceu.platinum_group_sludge_dust", "Platinum Group Sludge");
        provider.add("item.gtceu.tiny_platinum_raw_dust", "Tiny Pile of Raw Platinum Powder");
        provider.add("item.gtceu.small_platinum_raw_dust", "Small Pile of Raw Platinum Powder");
        provider.add("item.gtceu.platinum_raw_dust", "Raw Platinum Powder");
        provider.add("item.gtceu.tiny_palladium_raw_dust", "Tiny Pile of Raw Palladium Powder");
        provider.add("item.gtceu.small_palladium_raw_dust", "Small Pile of Raw Palladium Powder");
        provider.add("item.gtceu.palladium_raw_dust", "Raw Palladium Powder");
        provider.add("item.gtceu.tiny_inert_metal_mixture_dust", "Tiny Pile of Inert Metal Mixture");
        provider.add("item.gtceu.small_inert_metal_mixture_dust", "Small Pile of Inert Metal Mixture");
        provider.add("item.gtceu.inert_metal_mixture_dust", "Inert Metal Mixture");
        provider.add("item.gtceu.tiny_rarest_metal_mixture_dust", "Tiny Pile of Rarest Metal Mixture");
        provider.add("item.gtceu.small_rarest_metal_mixture_dust", "Small Pile of Rarest Metal Mixture");
        provider.add("item.gtceu.rarest_metal_mixture_dust", "Rarest Metal Mixture");
        provider.add("item.gtceu.tiny_platinum_sludge_residue_dust", "Tiny Pile of Platinum Sludge Residue");
        provider.add("item.gtceu.small_platinum_sludge_residue_dust", "Small Pile of Platinum Sludge Residue");
        provider.add("item.gtceu.platinum_sludge_residue_dust", "Platinum Sludge Residue");
        provider.add("item.gtceu.tiny_iridium_metal_residue_dust", "Tiny Pile of Iridium Metal Residue");
        provider.add("item.gtceu.small_iridium_metal_residue_dust", "Small Pile of Iridium Metal Residue");
        provider.add("item.gtceu.iridium_metal_residue_dust", "Iridium Metal Residue");

        provider.add("behaviour.charger_linked", "Linked charger");
        provider.add("behaviour.hoe", "Can till dirt");
        provider.add("behaviour.soft_hammer", "Turns machines on and off");
        provider.add("behaviour.soft_hammer.enabled", "Working Enabled");
        provider.add("behaviour.soft_hammer.disabled", "Working Disabled");
        provider.add("behaviour.soft_hammer.disabled_cycle", "Working Disabled After Current Cycle");
        provider.add("behaviour.soft_hammer.ignored", "Machine Cannot Be Disabled");
        provider.add("behaviour.lighter.tooltip.description", "§7Can light things on fire");
        provider.add("behaviour.lighter.tooltip.usage", "§7Sneak-right-click to open or close");
        provider.add("behaviour.lighter.fluid.tooltip", "§7Can light things on fire with butane or propane");
        provider.add("behaviour.lighter.uses", "§7Remaining Uses: %d");
        provider.add("behavior.toggle_energy_consumer.tooltip", "§7Right-click to switch modes");
        provider.add("behaviour.hammer", "Right-click a machine to turn sound muffling on or off");
        provider.add("behaviour.wrench", "Right-click a block to rotate it");
        provider.add("behaviour.boor.by", "by %s");
        provider.add("behaviour.paintspray.solvent.tooltip", "§7Can remove color from things");
        provider.add("behaviour.paintspray.white.tooltip", "§7Can paint things in white");
        provider.add("behaviour.paintspray.orange.tooltip", "§7Can paint things in orange");
        provider.add("behaviour.paintspray.magenta.tooltip", "§7Can paint things in magenta");
        provider.add("behaviour.paintspray.light_blue.tooltip", "§7Can paint things in light blue");
        provider.add("behaviour.paintspray.yellow.tooltip", "§7Can paint things in yellow");
        provider.add("behaviour.paintspray.lime.tooltip", "§7Can paint things in lime");
        provider.add("behaviour.paintspray.pink.tooltip", "§7Can paint things in pink");
        provider.add("behaviour.paintspray.gray.tooltip", "§7Can paint things in gray");
        provider.add("behaviour.paintspray.light_gray.tooltip", "§7Can paint things in light gray");
        provider.add("behaviour.paintspray.cyan.tooltip", "§7Can paint things in cyan");
        provider.add("behaviour.paintspray.purple.tooltip", "§7Can paint things in purple");
        provider.add("behaviour.paintspray.blue.tooltip", "§7Can paint things in blue");
        provider.add("behaviour.paintspray.brown.tooltip", "§7Can paint things in brown");
        provider.add("behaviour.paintspray.green.tooltip", "§7Can paint things in green");
        provider.add("behaviour.paintspray.red.tooltip", "§7Can paint things in red");
        provider.add("behaviour.paintspray.black.tooltip", "§7Can paint things in black");
        provider.add("behaviour.paintspray.uses", "§7Remaining Uses: %d");
        provider.add("behaviour.prospecting", "Usable for Prospecting");

        provider.add("behaviour.memory_card.tooltip.copy",
                "§7Sneak-right-click a machine or pipe to copy its configuration, or any other block to clear the stored data");
        provider.add("behaviour.memory_card.tooltip.paste", "§7Right-click to paste the machine configuration");
        provider.add("behaviour.memory_card.tooltip.view_stored", "§8<Sneak to view stored configuration>");
        provider.add("behaviour.memory_card.client_msg.cleared", "Stored configuration cleared");
        provider.add("behaviour.memory_card.client_msg.copied", "Copied machine configuration");
        provider.add("behaviour.memory_card.client_msg.pasted", "Applied machine configuration");
        provider.add("behaviour.memory_card.client_msg.missing_items", "Missing items required to paste configuration");
        provider.add("behaviour.memory_card.tooltip.items_to_paste",
                "§7The following items are needed to paste this configuration:");
        provider.add("behaviour.memory_card.enabled", "§aEnabled§r");
        provider.add("behaviour.memory_card.disabled", "§cDisabled§r");
        provider.add("behaviour.memory_card.copy_target", "§7Copied from: %s");

        provider.add("behaviour.setting.tooltip.item_io", "§7Item Output: %s%s");
        provider.add("behaviour.setting.tooltip.fluid_io", "§7Fluid Output: %s%s");
        provider.add("behaviour.setting.tooltip.auto_output", "§2Auto-Output§r");
        provider.add("behaviour.setting.tooltip.allow_input", "§2Allow Input§r");
        provider.add("behaviour.setting.tooltip.auto_output_allow_input", "§2Auto-Output/Allow Input§r");
        provider.add("behaviour.setting.tooltip.pipe_connections", "§7Connected Pipe Sides: %s");
        provider.add("behaviour.setting.tooltip.pipe_blocked_connections", "§7Shuttered Pipe Sides: %s");
        provider.add("behaviour.setting.tooltip.muffled", "§7Muffling: %s");
        provider.add("behaviour.setting.tooltip.circuit_config", "Programmed Circuit: ");
        provider.add("enchantment.damage.disjunction", "Disjunction");
        provider.add("enchantment.gtceu.disjunction.description",
                "Applies Weakness and Slowness to ender-related mobs");
        provider.add("enchantment.hard_hammer", "Hammering");
        provider.add("enchantment.gtceu.hard_hammer.description",
                "Breaks blocks as if they were mined with a GregTech Hammer");
        provider.add("behavior.prospector.mode.ores", "§aOre Prospection Mode");
        provider.add("behavior.prospector.mode.fluid", "§bFluid Prospection Mode");
        provider.add("behavior.prospector.mode.bedrock_ore", "§bBedrock Ore Prospection Mode");
        provider.add("behavior.prospector.tooltip.radius", "§7Scans resources in a %s-chunk radius");
        provider.add("behavior.prospector.tooltip.modes", "§7Available Modes:");
        provider.add("behavior.prospector.not_enough_energy", "Not Enough Energy!");
        provider.add("behavior.prospector.added_waypoint", "Created waypoint named %s!");
        provider.add("metaitem.tricorder_scanner.tooltip", "Tricorder");
        provider.add("metaitem.debug_scanner.tooltip", "Tricorder");
        provider.add("behavior.prospector.display_all", "All resources");

        provider.add("behavior.portable_scanner.bedrock_fluid.amount", "Fluid in Deposit: %s · Yield: %s mB/t · Remaining: %s%%");
        provider.add("behavior.portable_scanner.bedrock_fluid.amount_unknown", "Fluid in Deposit: %s%%");
        provider.add("behavior.portable_scanner.bedrock_fluid.nothing", "Fluid in Deposit: §6Nothing");
        provider.add("behavior.portable_scanner.block_hardness", "Hardness: %s · Blast Resistance: %s");
        provider.add("behavior.portable_scanner.block_name", "Name: %s · Metadata: %s");
        provider.add("behavior.portable_scanner.debug_cpu_load",
                "Average CPU Load: %s ns over %s ticks, worst: %s ns");
        provider.add("behavior.portable_scanner.debug_cpu_load_seconds", "This is %s seconds");
        provider.add("behavior.portable_scanner.debug_lag_count",
                "Caused %s lag spike warnings on the server (anything longer than %s ms)");
        provider.add("behavior.portable_scanner.debug_machine", "Meta-ID: %s");
        provider.add("behavior.portable_scanner.debug_machine_invalid", " invalid!");
        provider.add("behavior.portable_scanner.debug_machine_valid", " valid");
        provider.add("behavior.portable_scanner.divider", "=========================");
        provider.add("behavior.portable_scanner.energy_container_in", "Max Input: %s EU/t (%s) at %s A");
        provider.add("behavior.portable_scanner.energy_container_out", "Max Output: %s EU/t (%s) at %s A");
        provider.add("behavior.portable_scanner.energy_container_storage", "Energy: %s / %s EU");
        provider.add("behavior.portable_scanner.eu_per_sec", "Average (last second): %s EU/t");
        provider.add("behavior.portable_scanner.amp_per_sec", "Average (last second): %s A");
        provider.add("behavior.portable_scanner.machine_disabled", "Disabled");
        provider.add("behavior.portable_scanner.machine_front_facing", "Front Facing: %s");
        provider.add("behavior.portable_scanner.machine_ownership", "Machine Owner Type: %s");
        provider.add("behavior.portable_scanner.guild_name", "Guild Name: %s");
        provider.add("behavior.portable_scanner.team_name", "Team Name: %s");
        provider.add("behavior.portable_scanner.player_name", "Player Name: %s · §7Player Online: %s");
        provider.add("behavior.portable_scanner.machine_power_loss", "Shut down due to power loss.");
        provider.add("behavior.portable_scanner.machine_progress", "Progress/Load: %s / %s");
        provider.add("behavior.portable_scanner.machine_upwards_facing", "Upwards Facing: %s");
        provider.add("behavior.portable_scanner.muffled", "Muffled");
        provider.add("behavior.portable_scanner.multiblock_energy_input",
                "Max Energy Input: %s EU/t · Tier: %s");
        provider.add("behavior.portable_scanner.multiblock_energy_output",
                "Max Energy Output: %s EU/t · Tier: %s");
        provider.add("behavior.portable_scanner.multiblock_maintenance", "Problems: %s");
        provider.add("behavior.portable_scanner.multiblock_parallel", "Parallels: %s");
        provider.add("behavior.portable_scanner.position", "X: %s, Y: %s, Z: %s · Dimension: %s");
        provider.add("behavior.portable_scanner.state", "%s: %s");
        provider.add("behavior.portable_scanner.tank", "Tank %s: %s / %s mB %s");
        provider.add("behavior.portable_scanner.tanks_empty", "All Tanks Empty");
        provider.add("behavior.portable_scanner.workable_consumption", "Probably Uses: %s EU/t at %s A");
        provider.add("behavior.portable_scanner.workable_production", "Probably Produces: %s EU/t at %s A");
        provider.add("behavior.portable_scanner.workable_progress", "Progress: %s / %s s");
        provider.add("behavior.portable_scanner.workable_stored_energy", "Stored Energy: %s / %s EU");
        provider.add("behavior.portable_scanner.mode.caption", "Display Mode: %s");
        provider.add("behavior.portable_scanner.mode.show_all_info", "Show all info (excluding internal info)");
        provider.add("behavior.portable_scanner.mode.show_block_info", "Show block info");
        provider.add("behavior.portable_scanner.mode.show_machine_info", "Show machine info");
        provider.add("behavior.portable_scanner.mode.show_electrical_info", "Show electrical info");
        provider.add("behavior.portable_scanner.mode.show_recipe_info", "Show recipe info");
        provider.add("behavior.portable_scanner.mode.show_environmental_info", "Show environmental info");
        provider.add("behavior.portable_scanner.mode.show_internal_info", "Show internal debugging info");
        provider.add("behavior.item_magnet.enabled", "§aMagnetic Field Enabled");
        provider.add("behavior.item_magnet.disabled", "§cMagnetic Field Disabled");
        provider.add("behavior.data_item.title", "%s Construction Data:");
        provider.add("behavior.data_item.data", "- %s");

        provider.add("metaitem.terminal.tooltip", "Sharp tools make good work");
        provider.add("metaitem.terminal.tooltip.creative", "§bCreative Mode");
        provider.add("metaitem.terminal.tooltip.hardware", "§aHardware: %d");
        provider.add("metaitem.plugin.tooltips.1",
                "Plugins can be added to the screen for more functionality.");
        provider.add("metaitem.plugin.proxy.tooltips.1", "(Please adjust to proxy mode in the screen)");
        provider.add("metaitem.cover.digital.tooltip",
                "§7As a §fcover§7, connects machines to the §fCentral Monitor§7 over §fpower cables§7");

        provider.add("gtceu.machine.drum.enable_output", "Will drain fluid into the tank below");
        provider.add("gtceu.machine.drum.disable_output", "Will not drain fluid");
        provider.add("gtceu.machine.locked_safe.malfunctioning", "§cMalfunctioning!");
        provider.add("gtceu.machine.locked_safe.requirements", "§7Replacements Required:");

        multilineLang(provider, "gtceu.machine.workbench.tooltip",
                "Better than Forestry\nHas item storage and tool storage, pulls from adjacent inventories and saves recipes");
        provider.add("gtceu.machine.workbench.tab.workbench", "Crafting");
        provider.add("gtceu.machine.workbench.tab.item_list", "Storage");
        multilineLang(provider, "gtceu.machine.workbench.storage_note",
                "(Available items from connected\ninventories usable for crafting)");
        provider.add("gtceu.item_list.item_stored", "§7Stored: %d");
        provider.add("gtceu.machine.workbench.tab.crafting", "Crafting");
        provider.add("gtceu.machine.workbench.tab.container", "Container");

        provider.add("gtceu.machine.parallel_hatch.display", "Adjust the parallel limit of the multiblock");
        provider.add("gtceu.machine.parallel_hatch.parallel_ui", "Parallels");
        provider.add("gtceu.machine.basic.input_from_output_side.allow", "Allow Input from Output Side: ");
        provider.add("gtceu.machine.basic.input_from_output_side.disallow",
                "Disallow Input from Output Side: ");
        provider.add("gtceu.machine.muffle.on", "Sound Muffling: Enabled");
        provider.add("gtceu.machine.muffle.off", "Sound Muffling: Disabled");
        provider.add("gtceu.machine.perfect_oc", "Does not lose energy efficiency when overclocked.");
        provider.add("gtceu.machine.parallel_limit", "Can run up to §b%d§7 recipes at once");

        provider.add("gtceu.machine.multiblock.tank.tooltip",
                "§7Fill and drain through the controller or tank valves");
        provider.add("gtceu.machine.tank_valve.tooltip",
                "§7Used to fill and drain multiblock tanks. Auto-outputs when facing down.");

        provider.add("metaitem.cover.digital.mode.proxy.disabled", "Click to enable Proxy Mode");
        provider.add("metaitem.cover.digital.mode.proxy.enabled", "Proxy Mode Enabled");
        provider.add("metaitem.cover.digital.mode.machine.disabled", "Click to enable Machine Mode");
        provider.add("metaitem.cover.digital.mode.machine.enabled", "Machine Mode Enabled");
        provider.add("metaitem.cover.digital.mode.energy.disabled", "Click to enable Energy Mode");
        provider.add("metaitem.cover.digital.mode.energy.enabled", "Energy Mode Enabled");
        provider.add("metaitem.cover.digital.mode.item.disabled", "Click to enable Item Mode");
        provider.add("metaitem.cover.digital.mode.item.enabled", "Item Mode Enabled");
        provider.add("metaitem.cover.digital.mode.fluid.disabled", "Click to enable Fluid Mode");
        provider.add("metaitem.cover.digital.mode.fluid.enabled", "Fluid Mode Enabled");

        provider.add("gtceu.part_sharing.disabled", "§7Multiblock Sharing: §cDisabled");
        provider.add("gtceu.part_sharing.enabled", "§7Multiblock Sharing: §aEnabled");
        provider.add("gtceu.universal.liters", "%s mB");
        provider.add("gtceu.universal.kiloliters", "%s B");
        provider.add("gtceu.universal.parentheses", "(%s)");
        provider.add("gtceu.universal.spaced_parentheses", "( %s )");
        provider.add("gtceu.universal.padded_parentheses", " (%s)");
        provider.add("gtceu.universal.padded_spaced_parentheses", " ( %s ) ");
        provider.add("gtceu.universal.tooltip.voltage_in", "§aInput Voltage: §f%d EU/t (%s§f)");
        provider.add("gtceu.universal.tooltip.max_voltage_in", "§aMax Input Voltage: §f%d EU/t (%s§f)");
        provider.add("gtceu.universal.tooltip.voltage_out", "§aOutput Voltage: §f%d EU/t (%s§f)");
        provider.add("gtceu.universal.tooltip.max_voltage_out", "§aMax Output Voltage: §f%d EU/t (%s§f)");
        provider.add("gtceu.universal.tooltip.voltage_in_out", "§aInput/Output Voltage: §f%d EU/t (%s§f)");
        provider.add("gtceu.universal.tooltip.max_voltage_in_out", "§aMax Input/Output Voltage: §f%d EU/t (%s§f)");
        provider.add("gtceu.universal.tooltip.amperage_in", "§eInput Amperage: §f%d A");
        provider.add("gtceu.universal.tooltip.amperage_in_till", "§eInput Amperage up to: §f%d A");
        provider.add("gtceu.universal.tooltip.amperage_out", "§eOutput Amperage: §f%d A");
        provider.add("gtceu.universal.tooltip.amperage_out_till", "§eOutput Amperage up to: §f%d A");
        provider.add("gtceu.universal.tooltip.amperage_in_out", "§eInput/Output Amperage: §f%d A");
        provider.add("gtceu.universal.tooltip.amperage_in_out_till", "§eInput/Output Amperage up to: §f%d A");
        provider.add("gtceu.universal.tooltip.energy_storage_capacity", "§cEnergy Capacity: §f%d EU");
        provider.add("gtceu.universal.tooltip.energy_tier_range", "§aAllowed Voltage Tiers: §f%s§f–%s");
        provider.add("gtceu.universal.tooltip.item_storage_capacity", "§6Item Slots: §f%d");
        provider.add("gtceu.universal.tooltip.item_storage_total", "§6Item Capacity: §f%d items");
        provider.add("gtceu.universal.tooltip.item_stored", "§dItem Stored: §f%s, %d items");
        provider.add("gtceu.universal.tooltip.item_transfer_rate", "§bTransfer Rate: §f%d items/s");
        provider.add("gtceu.universal.tooltip.item_transfer_rate_stacks", "§bTransfer Rate: §f%d stacks/s");
        provider.add("gtceu.universal.tooltip.fluid_storage_capacity", "§9Fluid Capacity: §f%d mB");
        provider.add("gtceu.universal.tooltip.fluid_storage_capacity_mult",
                "§9Fluid Capacity: §f%d§7 × §f%d mB");
        provider.add("gtceu.universal.tooltip.fluid_stored", "§2Fluid Stored: §f%s, %d mB");
        provider.add("gtceu.universal.tooltip.fluid_transfer_rate", "§bTransfer Rate: §f%d mB/t");
        provider.add("gtceu.universal.tooltip.parallel", "§dParallel Limit: §f%d");
        provider.add("gtceu.universal.tooltip.working_area", "§bWorking Area: §f%dx%d");
        provider.add("gtceu.universal.tooltip.chunk_mode", "Chunk Mode: ");
        provider.add("gtceu.universal.tooltip.silk_touch", "Silk Touch: ");
        provider.add("gtceu.universal.tooltip.working_area_chunks", "§bWorking Area: §f%dx%d chunks");
        provider.add("gtceu.universal.tooltip.working_area_max", "§bMax Working Area: §f%dx%d");
        provider.add("gtceu.universal.tooltip.working_area_chunks_max", "§bMax Working Area: §f%dx%d chunks");
        provider.add("gtceu.universal.tooltip.uses_per_tick", "§7Uses §f%d EU/t§7 while working");
        provider.add("gtceu.universal.tooltip.uses_per_tick_steam", "§7Uses §f%d mB/t§7 of §fsteam§7 while working");
        provider.add("gtceu.universal.tooltip.uses_per_hour_lubricant",
                "§7Uses §f1 mB§7 of §6lubricant§7 every §f%d ticks§7 while working");
        provider.add("gtceu.universal.tooltip.uses_per_second", "§7Uses §f%d EU/t§7 while working");
        provider.add("gtceu.universal.tooltip.uses_per_op", "§7Uses §f%d EU§7 per operation");
        provider.add("gtceu.universal.tooltip.base_production_eut", "§eBase Production: §f%d EU/t");
        provider.add("gtceu.universal.tooltip.base_production_fluid", "§eBase Production: §f%d mB/t");
        provider.add("gtceu.universal.tooltip.produces_fluid", "§eProduces: §f%d mB/t");
        provider.add("gtceu.universal.tooltip.terrain_resist",
                "§7This machine will not explode when exposed to the elements");
        provider.add("gtceu.universal.tooltip.requires_redstone", "§4Requires a redstone signal");
        provider.add("gtceu.universal.tooltip.deprecated",
                "§4§lWARNING:§4 Deprecated, will be removed in a future version");
        provider.add("gtceu.recipe.total", "Total: %s EU");
        provider.add("gtceu.recipe.max_eu", "Max Energy: %s EU");
        provider.add("gtceu.recipe.eu", "Energy Use: %s A @ %s");
        provider.add("gtceu.recipe.eu_inverted", "Energy Production: %s A @ %s");
        provider.add("gtceu.recipe.eu.total", "%s EU/t");
        provider.add("gtceu.recipe.duration", "Duration: %s s");
        provider.add("gtceu.recipe.voltage", "Energy Use: %s A @ %s");
        provider.add("gtceu.recipe.total_eu", "Total Energy Use: %s EU/t");
        provider.add("gtceu.recipe.not_consumed", "Not Consumed");
        provider.add("gtceu.recipe.chance", "Chance: %s + %s/tier");
        provider.add("gtceu.recipe.temperature", "Temperature: %s");
        provider.add("gtceu.recipe.coil.tier", "Coil: %s");
        provider.add("gtceu.recipe.explosive", "Explosive: %s");
        provider.add("gtceu.recipe.eu_to_start", "EU to Start: %s EU (%s)");
        provider.add("gtceu.recipe.dimensions", "Dimensions: %s");
        provider.add("gtceu.recipe.cleanroom", "Requires %s");
        provider.add("gtceu.recipe.cleanroom.display_name", "Cleanroom");
        provider.add("gtceu.recipe.cleanroom_sterile.display_name", "Sterile Cleanroom");
        provider.add("gtceu.recipe.research", "Requires Research");
        provider.add("gtceu.recipe.scan_for_research", "Scan for Assembly Line");
        provider.add("gtceu.recipe.computation_per_tick", "Min Computation: %s CWU/t");
        provider.add("gtceu.recipe.mana_input", "Mana Input: %s");
        provider.add("gtceu.recipe.mana_output", "Mana Output: %s");
        provider.add("gtceu.recipe.total_computation", "Computation: %s CWU");
        provider.add("gtceu.recipe.byproduct_tier", "Byproducts from %s§r+");
        provider.add("gtceu.fluid.click_to_fill",
                "§7Click with a fluid container to §bfill§7 the tank (Shift + click for a full stack)");
        provider.add("gtceu.fluid.click_combined",
                "§7Click with a fluid container to §cempty§7 or §bfill§7 the tank (Shift + click for a full stack)");
        provider.add("gtceu.fluid.click_to_empty",
                "§7Click with a fluid container to §cempty§7 the tank (Shift + click for a full stack)");
        provider.add("gtceu.tool_action.show_tooltips", "§7Hold Shift to show tool info");
        provider.add("gtceu.tool_action.screwdriver.auto_output_covers",
                "§8Use a screwdriver to allow input from the output side or access covers");
        provider.add("gtceu.tool_action.screwdriver.toggle_mode_covers",
                "§8Use a screwdriver to toggle modes or access covers");
        provider.add("gtceu.tool_action.screwdriver.access_covers", "§8Use a screwdriver to access covers");
        provider.add("gtceu.tool_action.screwdriver.auto_collapse",
                "§8Use a screwdriver to toggle item collapsing");
        provider.add("gtceu.tool_action.screwdriver.auto_output", "§8Use a screwdriver to toggle auto-output");
        provider.add("gtceu.tool_action.screwdriver.toggle_mode", "§8Use a screwdriver to toggle modes");
        provider.add("gtceu.tool_action.wrench.set_facing", "§8Use a wrench to set the facing");
        provider.add("gtceu.tool_action.wrench.connect",
                "§8Use a wrench to set connections, sneak to block them");
        provider.add("gtceu.tool_action.wire_cutter.connect", "§8Use a wire cutter to set connections");
        provider.add("gtceu.tool_action.soft_mallet.reset", "§8Use a soft mallet to turn the machine on or off");
        provider.add("gtceu.tool_action.soft_mallet.toggle_mode", "§8Use a soft mallet to toggle modes");
        provider.add("gtceu.tool_action.hammer", "§8Use a hard hammer to muffle sounds");
        provider.add("gtceu.tool_action.crowbar", "§8Use a crowbar to remove covers");
        provider.add("gtceu.tool_action.tape", "§8Use tape to fix maintenance problems");
        provider.add("gtceu.fluid.liquid_generic", "Liquid %s");
        provider.add("gtceu.fluid.generic", "%s");
        provider.add("gtceu.fluid.gas_generic", "%s Gas");
        provider.add("gtceu.fluid.gas_vapor", "%s Vapor");
        provider.add("gtceu.fluid.plasma", "%s Plasma");
        provider.add("gtceu.fluid.molten", "Molten %s");
        provider.add("gtceu.fluid.requires_metal_freezing", "Requires metal freezing");
        provider.add("gtceu.fluid.empty", "Empty");
        provider.add("gtceu.fluid.amount", "§9Amount: %d / %d mB");
        provider.add("gtceu.fluid.temperature", "Temperature: %s");
        provider.add("gtceu.fluid.temperature.cryogenic", "§bCryogenic! Handle with care!");
        provider.add("gtceu.fluid.state_gas", "§aState: Gaseous");
        provider.add("gtceu.fluid.state_liquid", "§aState: Liquid");
        provider.add("gtceu.fluid.state_plasma", "§aState: Plasma");
        provider.add("gtceu.fluid.type_acid.tooltip", "§6Acidic! Handle with care!");
        provider.add("gtceu.gui.title_bar.back", "Back");
        provider.add("gtceu.gui.title_bar.page_switcher", "Pages");
        provider.add("gtceu.gui.fuel_amount", "Fuel Amount:");
        provider.add("gtceu.gui.fluid_amount", "Fluid Amount:");
        provider.add("gtceu.gui.toggle_view.disabled", "Toggle View (Fluids)");
        provider.add("gtceu.gui.toggle_view.enabled", "Toggle View (Items)");
        multilineLang(provider, "gtceu.gui.overclock.enabled", "Overclocking Enabled\nClick to disable");
        multilineLang(provider, "gtceu.gui.overclock.disabled", "Overclocking Disabled\nClick to enable");
        multilineLang(provider, "gtceu.gui.overclock.description",
                "Overclock Button\n§7Recipes can overclock up to the set tier");
        provider.add("gtceu.gui.overclock.off", "X");
        provider.add("gtceu.gui.sort", "Sort");
        provider.add("gtceu.gui.fluid_auto_output.tooltip.enabled", "Fluid Auto-Output Enabled");
        provider.add("gtceu.gui.fluid_auto_output.tooltip.disabled", "Fluid Auto-Output Disabled");
        provider.add("gtceu.gui.fluid_auto_input.tooltip.enabled", "Fluid Auto-Input Enabled");
        provider.add("gtceu.gui.fluid_auto_input.tooltip.disabled", "Fluid Auto-Input Disabled");
        provider.add("gtceu.gui.item_auto_output.tooltip.enabled", "Item Auto-Output Enabled");
        provider.add("gtceu.gui.item_auto_output.tooltip.disabled", "Item Auto-Output Disabled");
        provider.add("gtceu.gui.item_auto_input.tooltip.enabled", "Item Auto-Input Enabled");
        provider.add("gtceu.gui.item_auto_input.tooltip.disabled", "Item Auto-Input Disabled");
        multilineLang(provider, "gtceu.gui.charger_slot.tooltip",
                "§fCharger Slot§r\n§7Draws power from %s§7 batteries\n§7Charges %s§7 tools and batteries");
        provider.add("gtceu.machine.wireless_charger.tooltip",
                "§7Wirelessly charges EU and FE items carried by you and your team, including equipment");
        provider.add("gtceu.machine.wireless_charger.range.standard",
                "§7Standard: %s-block range, 1 A input, charges each item every 20 ticks");
        provider.add("gtceu.machine.wireless_charger.range.turbo",
                "§7Turbo: %s-block range, 4 A input, charges each item every 4 ticks");
        provider.add("gtceu.machine.wireless_charger.toggle",
                "§7Use a screwdriver to switch between standard and turbo mode");
        provider.add("gtceu.machine.wireless_charger.mode.standard", "Standard charging mode: %s-block range");
        provider.add("gtceu.machine.wireless_charger.mode.turbo", "Turbo charging mode: %s-block range");
        provider.add("gtceu.machine.wireless_charger.enter_range",
                "§aYou have entered wireless charging range");
        provider.add("gtceu.machine.wireless_charger.left_range", "§cYou have left wireless charging range");
        multilineLang(provider, "gtceu.gui.configurator_slot.tooltip",
                "§fConfigurator Slot§r\n§7Place a §6Programmed Circuit§7 in this slot to\n§7change its configured value.\n§7Hold Shift while clicking the buttons to change it by §65\n§aA Programmed Circuit in this slot is also valid for recipe inputs.§r");
        provider.add("gtceu.gui.fluid_lock.tooltip.enabled", "Fluid Locking Enabled");
        provider.add("gtceu.gui.fluid_lock.tooltip.disabled", "Fluid Locking Disabled");
        provider.add("gtceu.gui.fluid_voiding_partial.tooltip.enabled", "Fluid Voiding Enabled");
        provider.add("gtceu.gui.fluid_voiding_partial.tooltip.disabled", "Fluid Voiding Disabled");
        provider.add("gtceu.gui.item_lock.tooltip.enabled", "Item Locking Enabled");
        provider.add("gtceu.gui.item_lock.tooltip.disabled", "Item Locking Disabled");
        provider.add("gtceu.gui.item_voiding_partial.tooltip.enabled", "Item Voiding Enabled");
        provider.add("gtceu.gui.item_voiding_partial.tooltip.disabled", "Item Voiding Disabled");
        multilineLang(provider, "gtceu.gui.silktouch.enabled",
                "Silk Touch Enabled: click to disable\n§7Switching requires an idle machine.");
        multilineLang(provider, "gtceu.gui.silktouch.disabled",
                "Silk Touch Disabled: click to enable\n§7Switching requires an idle machine.");
        multilineLang(provider, "gtceu.gui.chunkmode.enabled",
                "Chunk Mode Enabled: click to disable\n§7Switching requires an idle machine.");
        multilineLang(provider, "gtceu.gui.chunkmode.disabled",
                "Chunk Mode Disabled: click to enable\n§7Switching requires an idle machine.");
        provider.add("gtceu.gui.multiblock.voiding_mode", "Voiding Mode:");
        provider.add("gtceu.gui.item_voiding", "§7Voiding §6Items");
        provider.add("gtceu.gui.fluid_voiding", "§7Voiding §9Fluids");
        provider.add("gtceu.gui.all_voiding",
                "§7Voiding §cAll");
        provider.add("gtceu.gui.no_voiding", "§7Voiding Nothing");
        multilineLang(provider, "gtceu.gui.fisher_mode.tooltip",
                "Toggles catching junk items\nOff: costs two string per operation");
        provider.add("ore.spawnlocation.name", "Ore Spawn Information");
        multiLang(provider, "gtceu.jei.ore.surface_rock",
                "Surface rocks with this material mark where a vein spawns",
                "Breaking them drops 3 tiny piles of the dust, Fortune gives a bonus");
        provider.add("gtceu.jei.ore.biome_weighting_title", "§dModified Biome Total Weights:");
        provider.add("gtceu.jei.ore.biome_weighting", "§d%s Weight: §3%d");
        provider.add("gtceu.jei.ore.biome_weighting_no_spawn", "§d%s Weight: §cCannot Spawn");
        provider.add("gtceu.jei.ore.ore_weight", "Weight in Vein: %d%%");
        multiLang(provider, "gtceu.jei.ore.primary", "Top Ore", "Spawns in the top %d layers of the vein");
        multiLang(provider, "gtceu.jei.ore.secondary", "Bottom Ore",
                "Spawns in the bottom %d layers of the vein");
        multiLang(provider, "gtceu.jei.ore.between", "Between Ore",
                "Spawns in the middle %d layers of the vein, with other ores");
        multiLang(provider, "gtceu.jei.ore.sporadic", "Sporadic Ore", "Spawns anywhere in the vein");
        provider.add("fluid.spawnlocation.name", "Fluid Vein Information");
        provider.add("gtceu.jei.fluid.vein_weight", "Vein Weight: %d");
        provider.add("gtceu.jei.fluid.min_yield", "Minimum Yield: %d");
        provider.add("gtceu.jei.fluid.max_yield", "Maximum Yield: %d");
        provider.add("gtceu.jei.fluid.depletion_chance", "Depletion Chance: %d%%");
        provider.add("gtceu.jei.fluid.depletion_amount", "Depletion Amount: %d");
        provider.add("gtceu.jei.fluid.depleted_rate", "Depleted Yield: %d");
        provider.add("gtceu.jei.fluid.dimension", "Dimensions:");
        provider.add("gtceu.jei.fluid.weight_hover",
                "The weight of the vein. Hover over the fluid to see any biome modifications");
        provider.add("gtceu.jei.fluid.min_hover",
                "The minimum yield that any fluid vein of this fluid can have");
        provider.add("gtceu.jei.fluid.max_hover",
                "The maximum yield that any fluid vein of this fluid can have");
        provider.add("gtceu.jei.fluid.dep_chance_hover",
                "The chance that the vein is depleted when harvested");
        provider.add("gtceu.jei.fluid.dep_amount_hover", "The amount by which the vein is depleted");
        provider.add("gtceu.jei.fluid.dep_yield_hover",
                "The maximum yield of the vein when it is fully depleted");
        provider.add("gtceu.jei.materials.average_mass", "Average Mass: %d");
        provider.add("gtceu.jei.materials.average_protons", "Average Protons: %d");
        provider.add("gtceu.jei.materials.average_neutrons", "Average Neutrons: %d");
        provider.add("gtceu.item_filter.empty_item", "Empty (No Item)");
        provider.add("gtceu.item_filter.footer", "§eClick with an item to override it");
        provider.add("gtceu.cable.voltage", "§aMax Voltage: §f%d EU/t (%s§f)");
        provider.add("gtceu.cable.amperage", "§eMax Amperage: §f%d A");
        provider.add("gtceu.cable.loss_per_block", "§cLoss per Block per Ampere: §f%d EU/t");
        provider.add("gtceu.cable.superconductor", "%s §dSuperconductor");
        provider.add("gtceu.fluid_pipe.capacity", "§9Capacity: §f%d mB");
        provider.add("gtceu.fluid_pipe.max_temperature", "§cTemperature Limit: §f%s");
        provider.add("gtceu.fluid_pipe.channels", "§eChannels: §f%d");
        provider.add("gtceu.fluid_pipe.gas_proof", "§6Can handle gases");
        provider.add("gtceu.fluid_pipe.acid_proof", "§6Can handle acids");
        provider.add("gtceu.fluid_pipe.cryo_proof", "§6Can handle cryogenic fluids");
        provider.add("gtceu.fluid_pipe.plasma_proof", "§6Can handle all plasmas");
        provider.add("gtceu.fluid_pipe.not_gas_proof", "§4Gases may leak!");
        provider.add("gtceu.item_pipe.priority", "§9Priority: §f%d");
        provider.add("gtceu.multiblock.work_paused", "Work Paused");
        provider.add("gtceu.multiblock.running", "Running Perfectly");
        provider.add("gtceu.multiblock.idling", "§6Idling");
        provider.add("gtceu.multiblock.research_station.researching", "§6Researching…");
        provider.add("gtceu.multiblock.not_enough_energy", "WARNING: Machine needs more energy");
        provider.add("gtceu.multiblock.not_enough_energy_output", "WARNING: Dynamo hatch tier too low!");
        provider.add("gtceu.multiblock.waiting", "WARNING: Machine is waiting");
        provider.add("gtceu.multiblock.total_runs", "Performing %d recipes at once");
        provider.add("gtceu.multiblock.batch_enabled", "- %dx from Batching");
        provider.add("gtceu.multiblock.subtick_parallels", "- %dx from Overclocking");
        provider.add("gtceu.machine.batching.enabled", "Batching Enabled");
        provider.add("gtceu.machine.batching.disabled", "Batching Disabled");
        provider.add("gtceu.multiblock.progress_percent", "Progress: %s%%");
        provider.add("gtceu.multiblock.progress", "Progress: %s / %s s (%s%%)");
        provider.add("gtceu.multiblock.output_line.0", "%s × %s (%s s each)");
        provider.add("gtceu.multiblock.output_line.1", "%s × %s (%s/s)");
        provider.add("gtceu.multiblock.output_line.2", "%s ≈ %s (%s s each)");
        provider.add("gtceu.multiblock.output_line.3", "%s ≈ %s (%s/s)");
        provider.add("gtceu.multiblock.invalid_structure", "Invalid Structure");
        provider.add("gtceu.multiblock.invalid_structure.tooltip",
                "This block is the controller of a multiblock structure. For building help, see the structure template in JEI.");
        provider.add("gtceu.multiblock.validation_failed", "Invalid number of inputs or outputs");
        provider.add("gtceu.multiblock.max_recipe_tier", "Max Recipe Tier: %s");
        provider.add("gtceu.multiblock.max_recipe_tier_hover", "The maximum tier of recipes that can be run");
        provider.add("gtceu.multiblock.max_energy_per_tick", "Max Power: %s (%s§r)");
        provider.add("gtceu.multiblock.max_energy_per_tick_hover",
                "The maximum EU/t available for running recipes or overclocking");
        provider.add("gtceu.multiblock.max_energy_per_tick_amps", "Max Power: %s EU/t (%s A %s)");
        provider.add("gtceu.multiblock.energy_consumption", "Energy Use: %s EU/t (%s)");
        provider.add("gtceu.multiblock.generation_eu", "Output: §a%s EU/t");
        provider.add("gtceu.multiblock.universal.no_problems", "No Maintenance Problems!");
        provider.add("gtceu.multiblock.universal.has_problems", "Has Maintenance Problems!");
        provider.add("gtceu.multiblock.universal.has_problems_header",
                "Fix the following issues in a Maintenance Hatch:");
        provider.add("gtceu.multiblock.universal.problem.wrench", "§7Pipe is loose (§aWrench§7)");
        provider.add("gtceu.multiblock.universal.problem.screwdriver", "§7Screws are loose (§aScrewdriver§7)");
        provider.add("gtceu.multiblock.universal.problem.soft_mallet", "§7Something is stuck (§aSoft Mallet§7)");
        provider.add("gtceu.multiblock.universal.problem.hard_hammer", "§7Plating is dented (§aHard Hammer§7)");
        provider.add("gtceu.multiblock.universal.problem.wire_cutter", "§7Wires burned out (§aWire Cutter§7)");
        provider.add("gtceu.multiblock.universal.problem.crowbar", "§7That doesn't belong there (§aCrowbar§7)");
        provider.add("gtceu.multiblock.universal.muffler_obstructed", "Muffler hatch is obstructed!");
        provider.add("gtceu.multiblock.universal.muffler_obstructed.tooltip",
                "The muffler hatch must have a block of airspace in front of it");
        provider.add("gtceu.multiblock.universal.rotor_obstructed", "Rotor is Obstructed!");
        provider.add("gtceu.multiblock.universal.distinct", "Distinct Buses:");

        provider.add("gtceu.multiblock.universal.distinct.enabled", "Distinct Buses: §aEnabled");
        provider.add("gtceu.multiblock.universal.distinct.disabled", "Distinct Buses: §cDisabled");

        provider.add("gtceu.multiblock.universal.distinct.info",
                "If enabled, each item input bus is treated as fully distinct from the others for recipe lookup. Useful for things like Programmed Circuits and Extruder Molds.");
        provider.add("gtceu.multiblock.parallel", "Performing up to %d recipes in parallel");
        provider.add("gtceu.multiblock.parallel.exact", "- %dx from Parallels");
        provider.add("gtceu.multiblock.multiple_recipemaps.header", "Machine Mode:");
        provider.add("gtceu.multiblock.multiple_recipemaps.tooltip",
                "Right-click the controller with a screwdriver to change the machine mode");
        provider.add("gtceu.multiblock.multiple_recipemaps_recipes.tooltip", "Machine Modes: §e%s§r");
        provider.add("gtceu.multiblock.multiple_recipemaps.switch_message",
                "The machine must be off to switch modes!");
        provider.add("gtceu.multiblock.preview.zoom", "Scroll or right-click and drag to zoom");
        provider.add("gtceu.multiblock.preview.rotate", "Click and drag to rotate");
        provider.add("gtceu.multiblock.preview.select", "Right-click a block to see its alternatives");
        provider.add("gtceu.multiblock.pattern.exact_count", "Exactly: %d");
        provider.add("gtceu.multiblock.pattern.between_count", "Between %d and %d");
        provider.add("gtceu.multiblock.pattern.min_count", "Minimum: %d");
        provider.add("gtceu.multiblock.pattern.max_count", "Maximum: %d");
        multilineLang(provider, "gtceu.multiblock.pattern.error", "Expected components at:\n  X: %s, Y: %s, Z: %s");
        provider.add("gtceu.multiblock.invalid.message", "Multiblock %s at (%s) in %s is not formed!");
        provider.add("gtceu.multiblock.pattern.error.limited.exact", "§cExactly: %d§r");
        provider.add("gtceu.multiblock.pattern.error.limited.range", "§cBetween %d and %d§r");
        provider.add("gtceu.multiblock.pattern.error.limited.max_count", "§cMaximum:§r %d, §cHas:§r %d");
        provider.add("gtceu.multiblock.pattern.error.limited.min_count", "§cMinimum:§r %d, §cHas:§r %d");
        provider.add("gtceu.multiblock.pattern.error.limited.max_layer_count",
                "§cMaximum:§r %d per layer, §cHas:§r %d");
        provider.add("gtceu.multiblock.pattern.error.limited.min_layer_count",
                "§cMinimum:§r %d per layer, §cHas:§r %d");
        provider.add("gtceu.multiblock.pattern.error.coils", "§cAll heating coils must be the same§r");
        provider.add("gtceu.multiblock.pattern.error.filters", "§cAll filters must be the same§r");
        provider.add("gtceu.multiblock.pattern.error.batteries", "§cAll batteries must be the same§r");
        provider.add("gtceu.multiblock.pattern.clear_amount_1", "§6Must have a clear 1x1x1 space in front§r");
        provider.add("gtceu.multiblock.pattern.clear_amount_3", "§6Must have a clear 3x3x1 space in front§r");
        provider.add("gtceu.multiblock.pattern.single", "§6Only this block can be used§r");
        provider.add("gtceu.multiblock.pattern.location_end", "§cVery End§r");
        provider.add("gtceu.multiblock.pattern.replaceable_air", "Replaceable by Air");

        provider.add("gtceu.multiblock.computation.max", "Max CWU/t: %s");
        provider.add("gtceu.multiblock.computation.usage", "Using: %s");
        provider.add("gtceu.multiblock.computation.non_bridging", "Non-bridging connection found");
        provider.add("gtceu.multiblock.computation.non_bridging.detailed",
                "A Computation Data Reception Hatch is linked to a machine that cannot bridge");
        provider.add("gtceu.multiblock.computation.not_enough_computation", "Machine needs more computation!");

        provider.add("gtceu.chat.cape",
                "§5Congrats: you just unlocked a new cape! See the Cape Selector terminal app to use it.§r");
        provider.add("gtceu.universal.clear_nbt_recipe.tooltip", "§cThis will destroy all contents!");
        provider.add("gtceu.cover.energy_detector.message_electricity_storage_normal",
                "Monitoring Normal Electricity Storage");
        provider.add("gtceu.cover.energy_detector.message_electricity_storage_inverted",
                "Monitoring Inverted Electricity Storage");
        provider.add("gtceu.cover.fluid_detector.message_fluid_storage_normal",
                "Monitoring Normal Fluid Storage");
        provider.add("gtceu.cover.fluid_detector.message_fluid_storage_inverted",
                "Monitoring Inverted Fluid Storage");
        provider.add("gtceu.cover.item_detector.message_item_storage_normal", "Monitoring Normal Item Storage");
        provider.add("gtceu.cover.item_detector.message_item_storage_inverted",
                "Monitoring Inverted Item Storage");
        provider.add("gtceu.cover.activity_detector.message_activity_normal",
                "Monitoring Normal Activity Status");
        provider.add("gtceu.cover.activity_detector.message_activity_inverted",
                "Monitoring Inverted Activity Status");
        provider.add("gtceu.cover.activity_detector_advanced.message_activity_normal",
                "Monitoring Normal Progress Status");
        provider.add("gtceu.cover.activity_detector_advanced.message_activity_inverted",
                "Monitoring Inverted Progress Status");

        multiLang(provider, "metaitem.cover.digital.wireless.tooltip",
                "§7As a §fcover§7, connects machines to the §fCentral Monitor§7 §fwirelessly§7",
                "§fRight-click§7 the §fCentral Monitor§7 to bind to it remotely",
                "§fSneak-right-click§7 to remove the current binding",
                "§aBinding: §f%s");
        provider.add("monitor.gui.title.back", "Back");
        provider.add("monitor.gui.title.scale", "Scale:");
        provider.add("monitor.gui.title.argb", "ARGB:");
        provider.add("monitor.gui.title.slot", "Slot:");
        provider.add("monitor.gui.title.plugin", "Plugin:");
        provider.add("monitor.gui.title.config", "Config");
        provider.add("fluid.tile.lava", "Lava");
        provider.add("fluid.tile.water", "Water");
        provider.add("gtceu.key.enable_night_vision", "Enable Night Vision");
        provider.add("gtceu.key.armor_hover", "Armor Hover Toggle");
        provider.add("gtceu.key.enable_jetpack", "Enable Jetpack");
        provider.add("gtceu.key.tool_setting", "Tool Setting");
        provider.add("item.gtceu.tool.setting.value", "%s: %s");
        provider.add("item.gtceu.tool.setting.adjust", "Press %s to change %s: %s");
        provider.add("item.gtceu.tool.setting.switch", "Press Shift + %s to choose which setting it changes");
        provider.add("item.gtceu.tool.setting.aoe", "Mining Area");
        provider.add("item.gtceu.tool.setting.aoe.value", "%s×%s×%s");
        provider.add("item.gtceu.tool.setting.wrench_mode", "Output Side Mode");
        provider.add("gtceu.debug.f3_h.enabled",
                "GregTech has modified the debug info! For developers: enable the \"misc:debug\" option in the GregTech config file to see more");
        provider.add("gtceu.debug.resource_rebuild.done", "Gradle resource rebuild done in %s");
        provider.add("gtceu.debug.resource_rebuild.start",
                "Invoking gradle resource rebuild (./gradlew :processResources)");
        provider.add("config.jade.plugin_gtceu.controllable_provider", "[GTCEu] Controllable");
        provider.add("config.jade.plugin_gtceu.workable_provider", "[GTCEu] Workable");
        provider.add("config.jade.plugin_gtceu.battery_info", "[GTCEu] Battery Info");
        provider.add("config.jade.plugin_gtceu.electric_container_provider", "[GTCEu] Electric Container");
        provider.add("config.jade.plugin_gtceu.recipe_logic_provider", "[GTCEu] Recipe Logic");
        provider.add("config.jade.plugin_gtceu.recipe_output_info", "[GTCEu] Recipe Output Info");
        provider.add("config.jade.plugin_gtceu.auto_output_info", "[GTCEu] Auto-Output Info");
        provider.add("config.jade.plugin_gtceu.cable_info", "[GTCEu] Cable Info");
        provider.add("config.jade.plugin_gtceu.exhaust_vent_info", "[GTCEu] Exhaust Vent Info");
        provider.add("config.jade.plugin_gtceu.tick_time_info", "[GTCEu] Tick Time");
        provider.add("gtceu.diagnosis.unformed", "The structure is not formed");
        provider.add("gtceu.diagnosis.waiting.reason", "Waiting: %s");
        provider.add("gtceu.flow.inputs", "Inputs");
        provider.add("gtceu.flow.outputs", "Outputs");
        provider.add("gtceu.flow.energy_parts", "Energy");
        provider.add("gtceu.flow.none", "None");
        provider.add("gtceu.flow.more", "and %s more");
        provider.add("gtceu.flow.energy", "%s / %s EU");
        provider.add("gtceu.gui.part_positions.title", "Show Part Positions in World");
        provider.add("gtceu.gui.side_overview.title", "Sides");
        provider.add("gtceu.gui.side_overview.front", "Front");
        provider.add("gtceu.gui.side_overview.back", "Back");
        provider.add("gtceu.gui.side_overview.left", "Left");
        provider.add("gtceu.gui.side_overview.right", "Right");
        provider.add("gtceu.gui.side_overview.mode.none", "No Output");
        provider.add("gtceu.gui.side_overview.mode.output", "Output Side");
        provider.add("gtceu.gui.side_overview.mode.auto", "Auto-Output");
        provider.add("gtceu.gui.side_overview.cover", "Cover: %s");
        provider.add("gtceu.gui.side_overview.open_cover", "Shift + click to open the cover's settings");
        provider.add("gtceu.gui.side_overview.hint.both", "Left-click switches the item output, right-click the fluid output: none → output → auto");
        provider.add("gtceu.gui.side_overview.hint.item", "Click to switch the item output: none → output → auto");
        provider.add("gtceu.gui.side_overview.hint.fluid", "Right-click to switch the fluid output: none → output → auto");
        provider.add("gtceu.gui.side_overview.direction.north", "North");
        provider.add("gtceu.gui.side_overview.direction.south", "South");
        provider.add("gtceu.gui.side_overview.direction.east", "East");
        provider.add("gtceu.gui.side_overview.direction.west", "West");
        provider.add("gtceu.gui.side_overview.direction.up", "Up");
        provider.add("gtceu.gui.side_overview.direction.down", "Down");
        provider.add("config.jade.plugin_gtceu.steam_boiler_info", "[GTCEu] Steam Boiler Info");
        provider.add("config.jade.plugin_gtceu.machine_mode", "[GTCEu] Machine Mode");
        provider.add("config.jade.plugin_gtceu.maintenance_info", "[GTCEu] Maintenance Info");
        provider.add("config.jade.plugin_gtceu.multiblock_structure", "[GTCEu] Multiblock Structure");
        provider.add("config.jade.plugin_gtceu.parallel_info", "[GTCEu] Parallel Info");
        provider.add("config.jade.plugin_gtceu.primitive_pump", "[GTCEu] Primitive Pump Info");
        provider.add("config.jade.plugin_gtceu.data_bank", "[GTCEu] Data Bank Info");
        provider.add("config.jade.plugin_gtceu.transformer", "[GTCEu] Transformer Info");
        provider.add("config.jade.plugin_gtceu.stained_color", "[GTCEu] Stained Block Info");
        provider.add("config.jade.plugin_gtceu.me_grid_connected", "[GTCEu] Grid Connected Machine Info");
        provider.add("config.jade.plugin_gtceu.me_pattern_buffer", "[GTCEu] Pattern Buffer Info");
        provider.add("config.jade.plugin_gtceu.me_pattern_buffer_proxy", "[GTCEu] Pattern Buffer Proxy Info");
        provider.add("config.jade.plugin_gtceu.diode_provider", "[GTCEu] Diode Info");
        provider.add("config.jade.plugin_gtceu.programmed_circuit_info", "[GTCEu] Programmed Circuit Info");

        provider.add("config.jade.plugin_gtceu.ldp_endpoint", "[GTCEu] Long Distance Pipeline Endpoint Info");

        // gui

        provider.add("gtceu.gui.cover_setting.title", "Cover Settings");
        provider.add("gtceu.gui.output_setting.title", "Output Settings");
        provider.add("gtceu.gui.circuit.title", "Circuit Settings");
        multiLang(provider, "gtceu.gui.output_setting.tooltips", "Left-click to set the item auto-output",
                "Right-click to set the fluid auto-output");

        provider.add("gtceu.gui.item_auto_output.enabled", "Item Auto-Output: §aEnabled");
        provider.add("gtceu.gui.item_auto_output.disabled", "Item Auto-Output: §cDisabled");

        provider.add("gtceu.gui.item_input_from_output.enabled", "Allow Item Input from Output Side: §aEnabled");
        provider.add("gtceu.gui.item_input_from_output.disabled", "Allow Item Input from Output Side: §cDisabled");

        provider.add("gtceu.gui.fluid_auto_output.enabled", "Fluid Auto-Output: §aEnabled");
        provider.add("gtceu.gui.fluid_auto_output.disabled", "Fluid Auto-Output: §cDisabled");

        provider.add("gtceu.gui.fluid_input_from_output.enabled", "Allow Fluid Input from Output Side: §aEnabled");
        provider.add("gtceu.gui.fluid_input_from_output.disabled", "Allow Fluid Input from Output Side: §cDisabled");

        multilineLang(provider, "gtceu.gui.item_auto_output.unselected",
                """
                        Item Auto-Output
                        §7Select a side of the machine to configure its output.
                        """);
        multilineLang(provider, "gtceu.gui.item_auto_output.other_direction",
                """
                        Item Auto-Output: §6Other Direction
                        §7The machine's item output is set to another direction.
                        §7Click to move the output to the currently selected side.
                        """);
        multilineLang(provider, "gtceu.gui.fluid_auto_output.unselected",
                """
                        Fluid Auto-Output
                        §7Select a side of the machine to configure its output.
                        """);
        multilineLang(provider, "gtceu.gui.fluid_auto_output.other_direction",
                """
                        Fluid Auto-Output: §6Other Direction
                        §7The machine's fluid output is set to another direction.
                        §7Click to move the output to the currently selected side.
                        """);
        provider.add("gtceu.gui.auto_output.name", "auto");
        provider.add("gtceu.gui.overclock.title", "Overclock Tier");
        provider.add("gtceu.gui.overclock.range", "Available Tiers: %s–%s");

        provider.add("gtceu.gui.directional_setting.title", "Directional Setting");
        provider.add("gtceu.gui.directional_setting.tab_tooltip", "Change Directional Setting");

        provider.add("gtceu.gui.machinemode.title", "Current Machine Mode");
        provider.add("gtceu.gui.machinemode", "Current Machine Mode: %s");
        provider.add("gtceu.gui.machinemode.tab_tooltip", "Change the current machine mode");
        provider.add("gtceu.machine.available_recipe_map_1.tooltip", "§7Available Recipe Types: %s");
        provider.add("gtceu.machine.available_recipe_map_2.tooltip", "§7Available Recipe Types: %s, %s");
        provider.add("gtceu.machine.available_recipe_map_3.tooltip", "§7Available Recipe Types: %s, %s, %s");
        provider.add("gtceu.machine.available_recipe_map_4.tooltip", "§7Available Recipe Types: %s, %s, %s, %s");

        provider.add("gtceu.gui.content.chance_nc", "§cNot Consumed§r");
        provider.add("gtceu.gui.content.chance_nc_short", "§cNC§r");
        provider.add("gtceu.gui.content.chance_base", "Base Chance: %s%%");
        provider.add("gtceu.gui.content.chance_base_logic", "Base Chance: %s%% (%s)");
        provider.add("gtceu.gui.content.chance_no_boost", "Chance: %s");
        provider.add("gtceu.gui.content.chance_no_boost_logic", "Chance: %s (%s)");
        provider.add("gtceu.gui.content.chance_tier_boost_plus", "Bonus Chance: +%s%%/tier");
        provider.add("gtceu.gui.content.chance_tier_boost_minus", "Bonus Chance: -%s%%/tier");
        provider.add("gtceu.gui.content.chance_boosted", "Chance at Tier: %s%%");
        provider.add("gtceu.gui.content.chance_boosted_logic", "Chance at Tier: %s%% (%s)");
        provider.add("gtceu.gui.content.count_range", "%s–%sx");
        provider.add("gtceu.gui.content.fluid_range", "%s–%s mB");
        provider.add("gtceu.gui.content.range", "%s–%s");
        provider.add("gtceu.gui.content.times_item", "× %s");

        provider.add("gtceu.chance_logic.or", "OR");
        provider.add("gtceu.chance_logic.and", "AND");
        provider.add("gtceu.chance_logic.xor", "XOR");
        provider.add("gtceu.chance_logic.first", "FIRST");
        provider.add("gtceu.chance_logic.none", "NONE");

        provider.add("gtceu.gui.content.per_tick", "§aConsumed/Produced per Tick§r");
        provider.add("gtceu.gui.content.tips.per_tick_short", "§a/t§r");
        provider.add("gtceu.gui.content.tips.per_second_short", "§a/s§r");

        provider.add("gtceu.gui.content.units.per_tick", "/t");
        provider.add("gtceu.gui.content.units.per_second", "/s");

        provider.add("gtceu.gui.pattern_buffer.set_custom_name", "Set Custom Name: ");
        provider.add("gtceu.gui.me_network.online", "Network Status: §2Online§r");
        provider.add("gtceu.gui.me_network.offline", "Network Status: §4Offline§r");
        provider.add("gtceu.gui.waiting_list", "Sending Queue:");
        provider.add("gtceu.gui.waiting_list_empty", "Sending Queue: §2Empty");
        provider.add("gtceu.gui.config_slot", "§fConfig Slot§r");
        provider.add("gtceu.gui.config_slot.set", "§7Click to §bset or select§7 the config slot");
        provider.add("gtceu.gui.config_slot.scroll", "§7Scroll to §achange§7 the config amount");
        provider.add("gtceu.gui.config_slot.remove", "§7Right-click to §4clear§7 the config slot");
        provider.add("gtceu.gui.config_slot.set_only", "§7Click to §bset§7 the config slot");
        provider.add("gtceu.gui.config_slot.auto_pull_managed", "§4Disabled:§7 managed by auto-pull");
        provider.add("gtceu.gui.me_bus.auto_pull_button", "Click to toggle automatic item pulling from ME");
        provider.add("gtceu.gui.me_network.auto_pull_toggle", "Toggle Auto-Pull");
        provider.add("gtceu.gui.me_network.empty", "Empty");
        provider.add("gtceu.gui.me_network.stocking_settings", "Stocking Settings");
        provider.add("gtceu.gui.me_network.min_stack_size", "Min Stack Size:");
        provider.add("gtceu.gui.me_network.ticks_per_cycle", "Update Interval (ticks):");

        // Decor Stuff
        replace(provider, "block.gtceu.yellow_stripes_block.a", "Yellow Stripes Block");
        replace(provider, "block.gtceu.yellow_stripes_block.b", "Yellow Stripes Block");
        replace(provider, "block.gtceu.yellow_stripes_block.c", "Yellow Stripes Block");
        replace(provider, "block.gtceu.yellow_stripes_block.d", "Yellow Stripes Block");

        // Subtitles
        provider.add("gtceu.subtitle.boiler", "Boiler heating");
        provider.add("gtceu.subtitle.computation", "Computer beeps");
        provider.add("gtceu.subtitle.assembler", "Assembler constructing");
        provider.add("gtceu.subtitle.chainsaw", "Chainsaw revving");
        provider.add("gtceu.subtitle.compressor", "Compressor squeezing");
        provider.add("gtceu.subtitle.centrifuge", "Centrifuge spinning");
        provider.add("gtceu.subtitle.mortar", "Mortar crushing");
        provider.add("gtceu.subtitle.screwdriver", "Screwing");
        provider.add("gtceu.subtitle.saw", "Sawing");
        provider.add("gtceu.subtitle.miner", "Miner excavating");
        provider.add("gtceu.subtitle.turbine", "Turbine whizzing");
        provider.add("gtceu.subtitle.wrench", "Wrench rattling");
        provider.add("gtceu.subtitle.portal_opening", "Portal opens");
        provider.add("gtceu.subtitle.replicator", "Replicator copying");
        provider.add("gtceu.subtitle.arc", "Arcs buzzing");
        provider.add("gtceu.subtitle.combustion", "Combusting");
        provider.add("gtceu.subtitle.portable_scanner", "Scanning");
        provider.add("gtceu.subtitle.macerator", "Macerator crushing");
        provider.add("gtceu.subtitle.jet_engine", "Jet roaring");
        provider.add("gtceu.subtitle.spray_can", "Spraying");
        provider.add("gtceu.subtitle.mixer", "Mixer sloshing");
        provider.add("gtceu.subtitle.fire", "Fire crackling");
        provider.add("gtceu.subtitle.forge_hammer", "Forge Hammer thumping");
        provider.add("gtceu.subtitle.bath", "Bath fizzing");
        provider.add("gtceu.subtitle.soft_hammer", "Soft tap");
        provider.add("gtceu.subtitle.wirecutter", "Wire snipped");
        provider.add("gtceu.subtitle.chemical", "Chemical bubbling");
        provider.add("gtceu.subtitle.file", "File rasping");
        provider.add("gtceu.subtitle.portal_closing", "Portal closes");
        provider.add("gtceu.subtitle.motor", "Motor humming");
        provider.add("gtceu.subtitle.drill", "Drilling");
        provider.add("gtceu.subtitle.cut", "Cutter whirring");
        provider.add("gtceu.subtitle.furnace", "Furnace heating");
        provider.add("gtceu.subtitle.electrolyzer", "Electrolyzer sparking");
        provider.add("gtceu.subtitle.cooling", "Freezer humming");
        provider.add("gtceu.subtitle.plunger", "Plunger popping");
        provider.add("gtceu.subtitle.sus", "Sus…");
        provider.add("gtceu.subtitle.science", "s c i e n c e");
        provider.add("gtceu.subtitle.metal_pipe", "Destruction_Metal_Pole_L_Wave_2_0_0.wav");

        provider.add("effect.gtceu.weak_poison", "Weak Poison");

        provider.add("gtceu.tooltip.potion.header", "§6Contains effects:");
        provider.add("gtceu.tooltip.potion.each", "%s %s §7for§r %s §7ticks with a§r %s%%§7 chance");

        provider.add("gtceu.direction.tooltip.up", "Up");
        provider.add("gtceu.direction.tooltip.down", "Down");
        provider.add("gtceu.direction.tooltip.left", "Left");
        provider.add("gtceu.direction.tooltip.right", "Right");
        provider.add("gtceu.direction.tooltip.back", "Back");
        provider.add("gtceu.direction.tooltip.front", "Front");

        provider.add("gtceu.tooltip.status.trinary.false", "False");
        provider.add("gtceu.tooltip.status.trinary.true", "True");
        provider.add("gtceu.tooltip.status.trinary.unknown", "Unknown");

        provider.add("gtceu.tooltip.wireless_transmitter_bind",
                "§7Bound to the transmitter cover at %s, %s, %s facing %s in %s");
        provider.add("gtceu.tooltip.computer_monitor_config", "§7Stores the configuration of a Computer Monitor Cover");
        provider.add("gtceu.tooltip.computer_monitor_data", "§7Stored Data: %s");

        provider.add("gtceu.display_source.computer_monitor_cover", "Computer Monitor Cover");
        provider.add("gtceu.display_target.computer_monitor_cover", "Computer Monitor Cover");
        multiLang(provider, "gtceu.placeholder_info.energy",
                "Returns the amount of energy stored",
                "Usage:",
                "  {energy} -> the amount of energy stored");
        multiLang(provider, "gtceu.placeholder_info.energyCapacity",
                "Returns the max amount of energy that can be stored",
                "Usage:",
                "  {energyCapacity} -> the energy capacity");
        multiLang(provider, "gtceu.placeholder_info.itemCount",
                "Returns the amount of items (can be filtered).",
                "Usage:",
                "  {itemCount} -> total item amount",
                "  {itemCount <item_id>} -> amount of items with ids equal to item_id",
                "  {itemCount filter <slot_id>} -> amount of items matching filter in specified slot of this cover");
        multiLang(provider, "gtceu.placeholder_info.calc",
                "Returns the result of a math function or operation.",
                "Usage:",
                "  {calc <any_string>} -> any_string",
                "  {calc <round|floor|ceil|sqrt|~> <arg>} -> the result of the specified operation",
                "  {calc <first_arg> <+|-|*|/|//|>>|<<|%> <second_arg>} -> the result of the specified operation");
        multiLang(provider, "gtceu.placeholder_info.if",
                "Returns one of the arguments depending on the condition. The condition is considered true if it is not an empty string and is not equal to 0.",
                "Usage:",
                "  {if <condition> <returned_if_true> [returned_if_false]}");
        multiLang(provider, "gtceu.placeholder_info.obf",
                "Returns the text from the first argument, obfuscated.",
                "Usage:",
                "  {obf <text>} -> obfuscated text");
        multiLang(provider, "gtceu.placeholder_info.underline",
                "Returns the text from the first argument, underlined",
                "Usage:",
                "  {underline <text>} -> underlined text");
        multiLang(provider, "gtceu.placeholder_info.strike",
                "Returns the text from the first argument, displayed as if it was crossed out",
                "Usage:",
                "  {strike <text>} -> crossed-out text");
        multiLang(provider, "gtceu.placeholder_info.color",
                "Returns the text from the second argument, colored with the color from the first argument. All default Minecraft chat colors can be used.",
                "Usage:",
                "  {color <color> <text>} -> colored text");
        multiLang(provider, "gtceu.placeholder_info.tick",
                "Returns the number of ticks since this cover was placed",
                "Usage:",
                "  {tick} -> the number of ticks");
        multiLang(provider, "gtceu.placeholder_info.block", "Returns the block symbol (█).",
                "Usage:",
                "  {block} -> '█'");
        multiLang(provider, "gtceu.placeholder_info.repeat",
                "Returns the text from the second argument, repeated the number of times specified in the first argument",
                "Usage:",
                "  {repeat <amount> <text>} -> text repeated the specified number of times");
        multiLang(provider, "gtceu.placeholder_info.random",
                "Returns a random number in the specified interval (inclusive).",
                "Usage:",
                "  {random <min> <max>} -> a random number between min and max (inclusive)");
        multiLang(provider, "gtceu.placeholder_info.select",
                "Returns the argument at the specified index (starting from 0)",
                "Usage:",
                "  {select <index> [arg1] [arg2] [arg3] ...} -> argument at the specified index");
        multiLang(provider, "gtceu.placeholder_info.redstone",
                "Returns the redstone signal strength or sets the redstone output strength",
                "Usage:",
                "  {redstone get <up|down|north|south|east|west>} -> redstone signal strength (0-15) at the specified side",
                "  {redstone get link <slot_index> <freq_slot_index>} -> redstone signal strength of a Create redstone link frequency specified by a linked controller in the slot slot_index. freq_slot_index is the index of the frequency inside the controller (from left to right, 0-6).",
                "  {redstone set <power>} -> empty string, sets the redstone output strength from this cover's side",
                "  {redstone set link <slot_index> <freq_slot_index> <power>} -> empty string, broadcasts the specified redstone power on the specified Create redstone link frequency");
        multiLang(provider, "gtceu.placeholder_info.fluidCount",
                "Returns the amount of fluids (can be filtered).",
                "Usage:",
                "  {fluidCount [fluidId]} -> the amount of all fluids, or the fluid with fluidId if specified");
        multiLang(provider, "gtceu.placeholder_info.displayTarget",
                "Returns the specified line that was transmitted to this cover using a display link.",
                "Usage:",
                "  {displayTarget <line_number>} -> the text on the specified line (line number is 1-100)");
        multiLang(provider, "gtceu.placeholder_info.previousText",
                "Returns the text that was previously displayed by this cover at the specified line (before line-wrapping).",
                "Usage:",
                "  {previousText <line>} -> the text previously displayed on the specified line (index starts at 1)");
        multiLang(provider, "gtceu.placeholder_info.ae2ItemCount",
                "Same as itemCount, but counts items in the ME network of the block this cover is attached to.",
                "Note that counting by filter or all items may cause lag!",
                "Usage:",
                "  {ae2ItemCount} -> total item amount",
                "  {ae2ItemCount <item_id>} -> amount of items with ids equal to item_id",
                "  {ae2ItemCount filter <slot_id>} -> amount of items matching filter in specified slot of this cover");
        multiLang(provider, "gtceu.placeholder_info.ae2FluidCount",
                "Same as fluidCount, but counts fluids in the ME network of the block this cover is attached to.",
                "Note that counting all fluids may cause lag!",
                "Usage:",
                "  {ae2FluidCount [fluidId]} -> the amount of all fluids, or the fluid with fluidId if specified");
        multiLang(provider, "gtceu.placeholder_info.progress",
                "Returns the progress of the currently running recipe of the block this cover is attached to.",
                "Note that progress is an integer between 0 and {maxProgress}",
                "Usage:",
                "  {progress} -> the progress of the currently running recipe");
        multiLang(provider, "gtceu.placeholder_info.maxProgress",
                "Returns the maximum progress of the currently running recipe of the block this cover is attached to.",
                "Example: 'Progress: {calc {calc {progress} / {maxProgress}} * 100}%'",
                "Usage:",
                "  {maxProgress} -> the max progress of the currently running recipe");
        multiLang(provider, "gtceu.placeholder_info.maintenance",
                "Returns 1 if there are maintenance problems in the block the cover is attached to, 0 otherwise",
                "Example: 'Maintenance status: {if {maintenance} FIXING\\ REQUIRED OK}'",
                "Usage:",
                "  {maintenance} -> whether there are maintenance problems");
        multiLang(provider, "gtceu.placeholder_info.active",
                "Returns a 1 if the block the cover is attached to is currently running a recipe, 0 otherwise.",
                "Usage:",
                "  {active} -> whether there's a currently running recipe");
        multiLang(provider, "gtceu.placeholder_info.voltage",
                "Returns the voltage in the wire/cable the cover is on.",
                "Usage:",
                "  {voltage} -> the voltage in the wire/cable");
        multiLang(provider, "gtceu.placeholder_info.amperage",
                "Returns the amperage in the wire/cable the cover is on.",
                "Usage:",
                "  {amperage} -> the amperage in the wire/cable");
        multiLang(provider, "gtceu.placeholder_info.ae2Power",
                "Returns the energy currently stored in the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2Power} -> the energy in the ME network (in AE units)");
        multiLang(provider, "gtceu.placeholder_info.ae2MaxPower",
                "Returns the energy capacity of the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2MaxPower} -> the energy capacity of the ME network");
        multiLang(provider, "gtceu.placeholder_info.ae2PowerUsage",
                "Returns the energy consumption of the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2PowerUsage} -> the energy consumption of the ME network");
        multiLang(provider, "gtceu.placeholder_info.ae2Spatial",
                "Returns information about spatial I/O in the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2Spatial power} -> the amount of power required to initiate spatial I/O",
                "  {ae2Spatial efficiency} -> the efficiency of the Spatial Containment Structure (SCS)",
                "  {ae2Spatial size<X|Y|Z>} -> the size of the SCS along the specified axis (example: 'Size: {ae2Spatial sizeX}x{ae2Spatial sizeY}x{ae2Spatial sizeZ}')");
        multiLang(provider, "gtceu.placeholder_info.ae2Crafting",
                "Returns information about auto-crafting in the ME network of the block this cover is on.",
                "Usage:",
                "  {ae2Crafting get amount} -> the amount of crafting CPUs in the ME network",
                "  {ae2Crafting get <index> storage} -> the amount of crafting storage the specified CPU has",
                "  {ae2Crafting get <index> threads} -> the amount of co-processors the specified CPU has",
                "  {ae2Crafting get <index> name} -> the name of the specified crafting CPU",
                "  {ae2Crafting get <index> selectionMode} -> the selection mode of the specified crafting CPU (used for manual, automatic or both requests)",
                "  {ae2Crafting get <index> amount} -> the amount of the item that was requested, or 0 if the CPU is idle",
                "  {ae2Crafting get <index> item} -> the display name of the item that was requested, or 0 if the CPU is idle",
                "  {ae2Crafting get <index> progress} -> the crafting job progress, or 0 if the CPU is idle",
                "  {ae2Crafting get <index> time} -> the amount of time elapsed from the start of the craft (in nanoseconds), or 0 if the CPU is idle");
        multiLang(provider, "gtceu.placeholder_info.count",
                "Returns how many of the provided arguments are equal to the first (compared as strings, so \"0\" != \"0.0\")",
                "Usage:",
                "  {count <arg1> [arg2] [arg3] [arg4] ...} -> the amount of arguments that are equal to the first");
        multiLang(provider, "gtceu.placeholder_info.data",
                "Stores or retrieves some data from a data item (data stick/orb/module) in one of the slots.",
                "If you leave the <index> argument empty, it will be replaced with the value p (p is an integer from 0 to (capacity - 1) that is stored in the data item NBT).",
                "If the slot argument is equal to 0, this placeholder will manipulate the data stick that is currently targeted by this text module inside a data hatch.",
                "Usage:",
                "  {data get <slot> <index>} -> the data stored in the item in the specified slot",
                "  {data set <slot> <index> <value>} -> sets the data stored in the item in the specified slot, returns an empty string",
                "  {data getp <slot>} -> p",
                "  {data setp <slot> <value>} -> sets p, returns an empty string",
                "  {data inc <slot>} -> increments p by 1, if p becomes greater than or equal to the capacity, sets p to 0",
                "  {data dec <slot>} -> decrements p by 1, if p becomes less than 0, sets p to (capacity - 1)");
        multiLang(provider, "gtceu.placeholder_info.combine",
                "Combines all of its arguments into a single string (by escaping all spaces between the arguments)",
                "Example: {combine abc def ghi jkl mno} -> \"abc\\ def\\ ghi\\ jkl\\ mno\"",
                "Usage:",
                "  {combine [arg1] [arg2] [arg3] ...} -> a string that will be treated as a single argument in further placeholders");
        multiLang(provider, "gtceu.placeholder_info.nbt",
                "Returns the NBT data of the item in the specified slot",
                "Usage:",
                "  {nbt <slot> [key1] [key2] [key3] ...} -> item_nbt[key1][key2][key3][...]");
        multiLang(provider, "gtceu.placeholder_info.toChars",
                "Returns the characters of the provided string with spaces between them",
                "Example: {toChars example} -> 'e x a m p l e'",
                "Usage:",
                "  {toChars <arg>} -> characters");
        multiLang(provider, "gtceu.placeholder_info.toAscii",
                "Returns the ASCII code of the provided character",
                "Usage:",
                "  {toAscii <character>} -> ASCII code of the character");
        multiLang(provider, "gtceu.placeholder_info.fromAscii",
                "Returns the character represented by the provided ASCII code",
                "Usage:",
                "  {fromAscii <char_code>} -> a character");
        multiLang(provider, "gtceu.gui.computer_monitor_cover.placeholder_reference",
                "All Placeholders:",
                "(hover for more info)");
        multiLang(provider, "gtceu.placeholder_info.subList",
                "Returns the arguments with indexes from left (inclusive) to right (exclusive), starting from 0",
                "Usage:",
                "  {subList <left> <right> [arg0] [arg1] ...} -> all arguments with indexes from left to right, separated by spaces");
        multiLang(provider, "gtceu.placeholder_info.cmp",
                "Returns 1 or 0 based on the expression in its arguments",
                "Usage:",
                "  {cmp <a> <operator> <b>} -> 1 or 0, operator is one of >, <, >=, <=, ==, !=");
        multiLang(provider, "gtceu.placeholder_info.bf",
                "Usage:",
                "  {bf <data_item_slot_index> <code>} -> empty string");
        multiLang(provider, "gtceu.placeholder_info.cmd",
                "Executes Minecraft commands and returns their output.",
                "Requires a data item bound to a player. Right-click with any data item to bind it to yourself.",
                "Usage:",
                "  {cmd <slot_index> <command>} -> command output");
        multiLang(provider, "gtceu.placeholder_info.tm",
                "Returns the ™ symbol",
                "Usage:",
                "  {tm} -> the ™ symbol");
        multiLang(provider, "gtceu.placeholder_info.formatInt",
                "Returns a string representation of the provided integer",
                "Example: {formatInt 1236457} -> 1.24M",
                "Usage:",
                "  {formatInt <arg>} -> string representation of the int");
        multiLang(provider, "gtceu.placeholder_info.click",
                "Returns whether the targeted Advanced Monitor was clicked before the current tick",
                "Usage:",
                "  {click} -> \"1\" if the targeted Advanced Monitor was clicked, \"0\" otherwise",
                "  {click x} -> the x position of the last click (between 0 and 1)",
                "  {click y} -> the y position of the last click (between 0 and 1)");
        multiLang(provider, "gtceu.placeholder_info.ender",
                "Interacts with ender link covers",
                "Can interact with private channels if provided with a data item bound to a player",
                "Usage:",
                "  {ender item <channel> [player_data_item_slot]} -> item count",
                "  {ender itemPull <channel> [player_data_item_slot]} -> pulls one item from the ender link's buffer",
                "  {ender itemPush <channel> [player_data_item_slot]} -> pushes one item to the ender link's buffer",
                "  {ender itemId <channel> [player_data_item_slot]} -> the ID of the item in the ender link's buffer (for example, \"26 minecraft:dirt\")",
                "  {ender fluid <channel> [player_data_item_slot]} -> fluid amount",
                "  {ender redstone <channel> [player_data_item_slot]} -> redstone signal level",
                "  {ender redstone <channel> <player_data_item_slot> <signal>} -> sets the redstone signal output by the ender redstone link, returns empty string",
                "The player_data_item_slot argument may be left empty (not 0, empty string)");
        multiLang(provider, "gtceu.placeholder_info.eval",
                "Returns the result of evaluating the provided string which may contain placeholders",
                "Usage:",
                "  {eval abcdefg} -> abcdefg",
                "  {eval \"repeating a: {repeat 5 \\\"a \\\"}\"} -> repeating a: a a a a a",
                "  {eval \\\"\"{some random text}\"\\\" -> {some random text}",
                "  {eval \"text \"\\\"\"{something with spaces}\"\\\"\" more text\" -> text {something with spaces} more text");
        multiLang(provider, "gtceu.placeholder_info.module",
                "Renders the module in the specified slot onto the Central Monitor (does not work in a cover)",
                "Usage:",
                "  {module <slot> <x> <y>} -> empty string");
        multiLang(provider, "gtceu.placeholder_info.setImage",
                "Sets the image URL in an image module in the specified slot",
                "Usage:",
                "  {setImage <slot> <url>} -> empty string");
        multiLang(provider, "gtceu.placeholder_info.rect",
                "Draws a rectangle of the specified size at the specified position",
                "Usage:",
                "  {rect <x> <y> <width> <height> <colorARGB>} -> empty string",
                "  {rect 0.5 0.25 2 1 0xFFFFFFFF} -> draws a white rectangle at (0.5, 0.25) with the size (2, 1)");
        multiLang(provider, "gtceu.placeholder_info.quad",
                "Draws a quad (must specify parameters for all 4 vertices)",
                "Usage:",
                "  {quad <x1> <y1> <x2> <y2> <x3> <y3> <x4> <y4> <color1> <color2> <color3> <color4>} -> empty string");
        multiLang(provider, "gtceu.placeholder_info.item",
                "Returns the amount and ID of the item in the specified slot",
                "Usage:",
                "  {item <slot>} -> \"31 minecraft:diamond\" (for example)");
        multiLang(provider, "gtceu.placeholder_info.bufferText",
                "Returns the text from a buffer accessible by ComputerCraft",
                "Usage:",
                "  {bufferText <line>} -> text from the buffer on the specified line (line is 1-100)");
        multiLang(provider, "gtceu.placeholder_info.blockNbt",
                "Returns the NBT of the block entity",
                "Usage:",
                "  {blockNbt} -> full block entity NBT",
                "  {blockNbt [key1] [key2] ...} -> part of the NBT");
        multiLang(provider, "gtceu.placeholder_info.targetSlot",
                "Returns the index of the targeted data hatch slot",
                "Usage:",
                "  {targetSlot} -> <slot> (from 1 to 4/9/16)");
        multiLang(provider, "gtceu.placeholder_info.setTargetSlot",
                "Sets the index of the targeted data hatch slot.",
                "The change will take effect immediately after this placeholder executes.",
                "(Further placeholders will reference the new target)",
                "Usage:",
                "  {setTargetSlot <slot>} -> empty string");
        provider.add("gtceu.ender_item_link_cover.title", "Ender Item Link");
        provider.add("gtceu.ender_item_link_cover.tooltip",
                "§7As a §fcover§7, transfers §fitems§7 through a §fwireless §dender§f connection§7");
        provider.add("gtceu.ender_redstone_link_cover.title", "Ender Redstone Link");
        provider.add("gtceu.ender_redstone_link_cover.label", "Redstone Power: %d");
        provider.add("gtceu.ender_redstone_link_cover.tooltip",
                "§7As a §fcover§7, transmits §fredstone signals§7 through a §fwireless §dender§f connection§7");
        provider.add("gtceu.gui.computer_monitor_cover.update_interval", "Update Interval (ticks)");
        provider.add("gtceu.gui.computer_monitor_cover.edit_blank_placeholders", "Edit Blank Placeholders");
        provider.add("gtceu.gui.computer_monitor_cover.edit_displayed_text", "Edit Displayed Text");
        provider.add("gtceu.gui.central_monitor.text_scale", "Text Scale");
        provider.add("gtceu.gui.central_monitor.group", "Group: %s");
        provider.add("gtceu.gui.central_monitor.group_default_name", "Group #%d");
        provider.add("gtceu.gui.central_monitor.pause",
                "Pauses the execution of placeholders.\nThe text won't be updated and code won't run.");
        provider.add("gtceu.gui.central_monitor.resume", "Resumes the execution of placeholders.");
        provider.add("gtceu.gui.central_monitor.update_once",
                "Updates the text and runs all placeholders in it exactly once.");
        provider.add("gtceu.gui.central_monitor.help",
                """
                        A monitor group is a collection of any number of monitors in the multiblock.
                        For a group to display anything, it needs two things:
                         - selected monitors to display something on
                         - an inserted and configured monitor module
                        Insert the module in the slot to the right of the group name text box.
                        A button then appears to configure the module (for example, to enter the text to display).
                        Then select at least one monitor in the grid below the group name text box. These are the kinds of selections:""");
        provider.add("gtceu.gui.central_monitor.in_group",
                "Monitors selected this way are added to the group and display its content");
        provider.add("gtceu.gui.central_monitor.left_click", "Left-click a monitor to select or unselect it");
        provider.add("gtceu.gui.central_monitor.target",
                "The block selected this way is the target, to be used with placeholders in a text module.");
        provider.add("gtceu.gui.central_monitor.right_click",
                "Right-click a block to select it. Only one block can be the target.");
        provider.add("gtceu.gui.central_monitor.in_group_and_target",
                "A monitor selected this way is used for displaying and as a target at the same time.");
        provider.add("gtceu.gui.central_monitor.data_hatch_target",
                "If you select a data hatch as the target, you will be prompted to enter a slot number. The block that the Data Stick in that slot is linked to (by right-clicking a Wireless Transmitter cover) will then be the target.");
        provider.add("gtceu.gui.central_monitor.text_module_help",
                """
                        This module displays text that can have placeholders.
                        Placeholders are strings like "{energy}" that are replaced with their value when displayed (in this case the amount of energy).
                        They can also do other things, such as setting a redstone output, reading a redstone input or running calculations.
                        Some placeholders, like {energy} must have a target to function. A target is basically any block that can accept covers or is part of the
                        Central Monitor multiblock. For example {energy} displays the amount of energy in its target block, usually a Battery Buffer or a Power Substation.
                        Select a target in the monitor group editing window. See the help page there for more info.
                        This example displays some energy info and sends a redstone signal when the energy is below 50%:
                        """);
        provider.add("gtceu.gui.central_monitor.url", "Image URL:");
        provider.add("gtceu.gui.central_monitor.gui_module_info",
                "To select a block to get the GUI from, select a target in the monitor group editor.");
        provider.add("gtceu.gui.central_monitor.module_editor_disabled",
                "You recently changed the module. Reopen this GUI to edit it.");
        provider.add("gtceu.gui.central_monitor.module_editor_button", "Edit Module");;
        provider.add("gtceu.item.tooltip.image_url", "Image URL: %s");
        provider.add("gtceu.placeholder_editor.unclosed_bracket", "Unclosed bracket (\"}\")");
        provider.add("gtceu.placeholder_editor.unclosed_brackets", "%d brackets (\"}\") are unclosed");
        provider.add("gtceu.placeholder_editor.unclosed_escape", "Unclosed escape (\"']\")");
        provider.add("gtceu.placeholder_editor.unclosed_escapes", "%d escapes (\"']\") are unclosed");
        provider.add("gtceu.placeholder_editor.extra_closing_bracket", "Extra closing bracket");
        provider.add("gtceu.placeholder_editor.no_placeholder", "Placeholder \"%s\" does not exist");
        provider.add("gtceu.placeholder_editor.constant_value",
                "This expression always evaluates to \"%s\".\nConsider replacing it with a constant.");
        provider.add("gtceu.placeholder_editor.write_in_if", """
                Placeholders inside {if} are executed regardless of the condition.
                This means that, for example, "{if 0 {redstone set 15}}" will produce redstone output.
                To avoid this, use "{eval {if <condition> "<code>" "<else_code>"}}".""");
        provider.add("gtceu.central_monitor.size", "Size: (%d + 1 + %d)x(%d + 1 + %d)");
        provider.add("gtceu.computer_monitor_cover.error.invalid_number", "Invalid number \"%s\"!");
        provider.add("gtceu.computer_monitor_cover.error.wrong_number_of_args", "Expected %d arguments, got %d!");
        provider.add("gtceu.computer_monitor_cover.error.not_enough_args", "Expected at least %d arguments, got %d!");
        provider.add("gtceu.computer_monitor_cover.error.no_cover", "No cover!");
        provider.add("gtceu.computer_monitor_cover.error.exception", "Unexpected exception occurred: %s");
        provider.add("gtceu.computer_monitor_cover.error.not_in_range",
                "Expected %s to be between %d and %d (inclusive), got %d");
        provider.add("gtceu.computer_monitor_cover.error.invalid_args", "Invalid arguments!");
        provider.add("gtceu.computer_monitor_cover.error.missing_item", "Missing %s in slot %d!");
        provider.add("gtceu.computer_monitor_cover.error.bf_invalid_num",
                "Invalid number at index %d when processing symbol number %d");
        provider.add("gtceu.computer_monitor_cover.error.bf_invalid", "Invalid character at %d");
        provider.add("gtceu.computer_monitor_cover.error.no_target",
                "No target selected for the monitor group");
        multiLang(provider, "gtceu.gui.computer_monitor_cover.main_textbox_tooltip",
                "Input the text to display on line %d here.",
                "It can have placeholders, for example: \"Energy: {energy} / {energyCapacity} EU\"",
                "Placeholders can also be inside other placeholders.");
        provider.add("gtceu.gui.computer_monitor_cover.slot_tooltip",
                """
                        A slot for items that some placeholders can reference
                        Slot Number: %d
                        """);
        multiLang(provider, "gtceu.gui.computer_monitor_cover.second_page_textbox_tooltip",
                "Input the placeholder that replaces %s \"{}\" here.",
                "For example, you can have the text \"Energy: {} / {} EU\" and \"energy\" and \"energyCapacity\" in these text boxes.");;
        provider.add("gtceu.computer_monitor_cover.error.no_placeholder", "No such placeholder: \"%s\"!");
        provider.add("gtceu.computer_monitor_cover.error.unclosed_bracket", "Unclosed bracket!");
        provider.add("gtceu.computer_monitor_cover.error.unexpected_bracket", "Unexpected closing bracket!");
        provider.add("gtceu.computer_monitor_cover.error.no_ae", "Cover holder does not have an AE2 network!");
        provider.add("gtceu.computer_monitor_cover.error.not_supported",
                "This feature is not supported by this block/cover!");
        provider.add("gtceu.central_monitor.gui.monitor_groups", "Monitor Groups");
        provider.add("gtceu.central_monitor.gui.group_editor", "Editing Monitor Group");
        provider.add("gtceu.central_monitor.gui.group_name", "Name:");
        provider.add("gtceu.central_monitor.gui.data_slot", "Set the slot number of the Data Stick");
        provider.add("gtceu.central_monitor.gui.create_group", "Create Group");
        provider.add("gtceu.central_monitor.gui.remove_from_group", "Remove from Group");
        provider.add("gtceu.central_monitor.gui.set_target", "Set Target");
        provider.add("gtceu.central_monitor.gui.currently_editing", "Currently Editing: %s");
        multiLang(provider, "gtceu.central_monitor.info_tooltip",
                "To use monitors, first split them into groups. Each group can only have one module in it.",
                "Left-click to select them, then click \"Create Group\"",
                "Then you can insert a module in the settings page of the group and configure it in the same page.",
                "To delete a group, select all of its components and click \"Remove from Group\"",
                "You can quickly select all components of a group by clicking its name. Click again to unselect.",
                "Some modules may display things depending on the block they target. To set a target for a group, select any component of that group and right-click the target component.",
                "You may wish to select a target that is not in the multiblock. Use the Wireless Transmitter cover for that.",
                "Place the cover on the target block, right-click it with a Data Stick and put that Data Stick into a Data Access Hatch in the multiblock.",
                "Then select the Data Access Hatch as the target, and set the slot number of your Data Stick in the number field that appears.");

        provider.add("gtceu.tooltip.player_bind", "§7Bound to Player: %s");
        provider.add("gtceu.gui.item_collector.range", "Range: ");
        provider.add("gtceu.tooltip.spoil_time_remaining", "§7Time until Spoiled: %s");
        provider.add("gtceu.tooltip.spoil_time_total", "§7Total Time until Spoiled: %s");
        provider.add("gtceu.tooltip.spoils_into", "§7Spoils into: %s");
        provider.add("gtceu.tooltip.creation_tick", "§7Created on overworld tick %d");
        provider.add("gtceu.tooltip.spoil_imminent", "Imminent");
    }

    /**
     * Returns the sub-key consisting of the given key plus the given index.<br>
     * E.g.,<br>
     *
     * <pre>
     * <code>getSubKey("terminal.fluid_prospector.tier", 0)</code>
     * </pre>
     *
     * returns the <code>String</code>:
     *
     * <pre>
     * <code>
     * "terminal.fluid_prospector.tier.0"</code>
     * </pre>
     *
     * @param key   Base key of the sub-key.
     * @param index Index of the sub-key.
     * @return Sub-key consisting of key and index.
     */
    protected static String getSubKey(String key, int index) {
        return key + "." + index;
    }

    /**
     * Registers multiple values under the same key with a given provider.<br>
     * <br>
     * For example, a cumbersome way to add translations would be the following:<br>
     *
     * <pre>
     * <code>provider.add("terminal.fluid_prospector.tier.0", "radius size 1");
     * provider.add("terminal.fluid_prospector.tier.1", "radius size 2");
     * provider.add("terminal.fluid_prospector.tier.2", "radius size 3");</code>
     * </pre>
     *
     * Instead, <code>multiLang</code> can be used for the same result:
     *
     * <pre>
     * <code>multiLang(provider, "terminal.fluid_prospector.tier", "radius size 1", "radius size 2", "radius size 3");</code>
     * </pre>
     *
     * In situations requiring a large number of generated translations, the
     * following could be used instead, which
     * generates translations for 100 tiers:
     *
     * <pre>
     * <code>multiLang(provider, "terminal.fluid_prospector.tier", IntStream.of(100)
     *                 .map(i -> i + 1)
     *                 .mapToObj(Integer::toString)
     *                 .map(i -> "radius size " + i)
     *                 .toArray(String[]::new));</code>
     * </pre>
     *
     * @param provider The provider to add to.
     * @param key      Base key of the key-value-pairs. The real key for each
     *                 translation will be appended by ".0" for
     *                 the first, ".1" for the second, etc. This ensures that the
     *                 keys are unique.
     * @param values   All translation values.
     */
    protected static void multiLang(RegistrateLangProvider provider, String key, String... values) {
        for (var i = 0; i < values.length; i++) {
            provider.add(getSubKey(key, i), values[i]);
        }
    }

    /**
     * Gets all translation components from a multi lang's sub-keys.<br>
     * E.g., given a multi lang:
     *
     * <pre>
     * <code>multiLang(provider, "terminal.fluid_prospector.tier", "radius size 1", "radius size 2", "radius size 3");</code>
     * </pre>
     *
     * The following code can be used to print out the translations:
     *
     * <pre>
     * <code>for (var component : getMultiLang("terminal.fluid_prospector.tier")) {
     *     System.out.println(component.getString());
     * }</code>
     * </pre>
     *
     * Result:
     *
     * <pre>
     * <code>radius size 1
     * radius size 2
     * radius size 3</code>
     * </pre>
     *
     * @param key Base key of the multi lang. E.g. "terminal.fluid_prospector.tier".
     * @return Returns all translation components from a multi lang's sub-keys
     */
    public static List<MutableComponent> getMultiLang(String key) {
        var outputKeys = new ArrayList<String>();
        var i = 0;
        var next = getSubKey(key, i);
        while (Language.getInstance().has(next)) {
            outputKeys.add(next);
            next = getSubKey(key, ++i);
        }
        return outputKeys.stream().map(Component::translatable).collect(Collectors.toList());
    }

    /**
     * Gets all translation components from a multi lang's sub-keys. Supports
     * additional arguments for the translation
     * components.<br>
     * E.g., given a multi lang:
     *
     * <pre>
     * <code>multiLang(provider, "terminal.fluid_prospector.tier", "radius size 1", "radius size 2", "radius size 3");</code>
     * </pre>
     *
     * The following code can be used to print out the translations:
     *
     * <pre>
     * <code>for (var component : getMultiLang("terminal.fluid_prospector.tier")) {
     *     System.out.println(component.getString());
     * }</code>
     * </pre>
     *
     * Result:
     *
     * <pre>
     * <code>radius size 1
     * radius size 2
     * radius size 3</code>
     * </pre>
     *
     * @param key Base key of the multi lang. E.g. "terminal.fluid_prospector.tier".
     * @return Returns all translation components from a multi lang's sub-keys.
     */
    public static List<MutableComponent> getMultiLang(String key, Object... args) {
        var outputKeys = new ArrayList<String>();
        var i = 0;
        var next = getSubKey(key, i);
        while (Language.getInstance().has(next)) {
            outputKeys.add(next);
            next = getSubKey(key, ++i);
        }
        return outputKeys.stream().map(k -> Component.translatable(k, args)).collect(Collectors.toList());
    }

    /**
     * See {@link #getMultiLang(String)}. If no multiline key is available, get
     * single instead.
     *
     * @param key Base key of the multi lang. E.g. "terminal.fluid_prospector.tier".
     * @return Returns all translation components from a multi lang's sub-keys.
     */
    public static List<MutableComponent> getSingleOrMultiLang(String key) {
        List<MutableComponent> multiLang = getMultiLang(key);

        if (!multiLang.isEmpty()) {
            return multiLang;
        }

        return List.of(Component.translatable(key));
    }

    /**
     * Gets a single translation from a multi lang.
     *
     * @param key   Base key of the multi lang. E.g. "gtceu.gui.overclock.enabled".
     * @param index Index of the single translation. E.g. 3 would return
     *              "gtceu.gui.overclock.enabled.3".
     * @return Returns a single translation from a multi lang.
     */
    public static MutableComponent getFromMultiLang(String key, int index) {
        return Component.translatable(getSubKey(key, index));
    }

    /**
     * Gets a single translation from a multi lang. Supports additional arguments
     * for the translation component.
     *
     * @param key   Base key of the multi lang. E.g. "gtceu.gui.overclock.enabled".
     * @param index Index of the single translation. E.g. 3 would return
     *              "gtceu.gui.overclock.enabled.3".
     * @return Returns a single translation from a multi lang.
     */
    public static MutableComponent getFromMultiLang(String key, int index, Object... args) {
        return Component.translatable(getSubKey(key, index), args);
    }

    /**
     * Adds one key-value-pair to the given lang provider per line in the given
     * multiline (a multiline is a String
     * containing newline characters).<br>
     * Example:
     *
     * <pre>
     * <code>multilineLang(provider, "gtceu.gui.overclock.enabled", "Overclocking Enabled\nClick to disable");</code>
     * </pre>
     *
     * This results in the following translations:<br>
     *
     * <pre>
     * <code>"gtceu.gui.overclock.enabled.0": "Overclocking Enabled",
     * "gtceu.gui.overclock.enabled.1": "Click to disable",</code>
     * </pre>
     *
     * @param provider  The provider to add to.
     * @param key       Base key of the key-value-pair. The real key for each line
     *                  will be appended by ".0" for the
     *                  first line, ".1" for the second, etc. This ensures that the
     *                  keys are unique.
     * @param multiline The multiline string. It is a multiline because it contains
     *                  at least one newline character '\n'.
     */
    protected static void multilineLang(RegistrateLangProvider provider, String key, String multiline) {
        var lines = multiline.split("\n");
        multiLang(provider, key, lines);
    }

    /**
     * Replace a value in a language provider's mappings
     *
     * @param provider the provider whose mappings should be modified
     * @param key      the key for the value
     * @param value    the value to use in place of the old one
     */
    public static void replace(@NotNull RegistrateLangProvider provider, @NotNull String key,
                               @NotNull String value) {
        try {
            // the regular lang mappings; NeoForge 26.1 keeps them as components
            Field field = LanguageProvider.class.getDeclaredField("data");
            field.setAccessible(true);
            // noinspection unchecked
            Map<String, Component> map = (Map<String, Component>) field.get(provider);
            map.put(key, Component.literal(value));

            // upside-down lang mappings
            Field upsideDownField = RegistrateLangProvider.class.getDeclaredField("upsideDown");
            upsideDownField.setAccessible(true);
            // noinspection unchecked
            map = (Map<String, Component>) field.get(upsideDownField.get(provider));

            Method toUpsideDown = RegistrateLangProvider.class.getDeclaredMethod("toUpsideDown",
                    String.class);
            toUpsideDown.setAccessible(true);

            map.put(key, Component.literal((String) toUpsideDown.invoke(provider, value)));
        } catch (NoSuchFieldException | NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Error replacing entry in datagen.", e);
        }
    }
}
