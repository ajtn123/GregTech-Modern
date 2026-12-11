package com.gregtechceu.gtceu.data.recipe.misc;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.common.data.GTItemModules;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.EquipmentFoundryRecipeHelper;
import com.gregtechceu.gtceu.utils.TagUtil;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public class EquipmentFoundryRecipes {

    public static void init(RecipeOutput provider) {
        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("speed"),
                TagUtil.ingredient(ItemTags.LEG_ARMOR),
                GTItems.ELECTRIC_MOTORS, GTItemModules.SPEED);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("energy_shield"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.FIELD_GENERATORS, GTItemModules.DAMAGE_BLOCK);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("attack_speed"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.ELECTRIC_MOTORS, GTItemModules.ATTACK_SPEED);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("attack_damage"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.ELECTRIC_PISTONS, GTItemModules.ATTACK_DAMAGE);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("block_reach"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.ROBOT_ARMS, GTItemModules.BLOCK_REACH);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("sneak_speed"),
                TagUtil.ingredient(ItemTags.LEG_ARMOR),
                GTItems.CONVEYOR_MODULES, GTItemModules.SNEAK_SPEED);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("speed_attribute"),
                TagUtil.ingredient(ItemTags.FOOT_ARMOR),
                GTItems.ELECTRIC_MOTORS, GTItemModules.MOVEMENT_SPEED_ATTR);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("respiration"),
                TagUtil.ingredient(ItemTags.HEAD_ARMOR),
                CustomTags.ELECTRIC_PUMPS, GTItemModules.AIR_SUPPLIER);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("autoeat"),
                TagUtil.ingredient(ItemTags.HEAD_ARMOR),
                CustomTags.ROBOT_ARMS, GTItemModules.AUTO_EAT);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("swim_speed"),
                TagUtil.ingredient(ItemTags.FOOT_ARMOR),
                GTItems.ELECTRIC_PUMPS, GTItemModules.SWIM_SPEED);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("step_height"),
                TagUtil.ingredient(ItemTags.FOOT_ARMOR),
                GTItems.ELECTRIC_PISTONS, GTItemModules.STEP_HEIGHT);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("jump_boost"),
                TagUtil.ingredient(ItemTags.LEG_ARMOR),
                GTItems.ELECTRIC_PISTONS, GTItemModules.JUMP_BOOST);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("battery_modifier"),
                CompoundIngredient.of(TagUtil.ingredient(ItemTags.HEAD_ARMOR),
                        TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                        TagUtil.ingredient(ItemTags.LEG_ARMOR),
                        TagUtil.ingredient(ItemTags.FOOT_ARMOR)),
                CustomTags.BATTERIES, GTItemModules.BATTERY);

        // GTO: armour features from the GTO edition's graded suits
        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("cleanse"),
                TagUtil.ingredient(ItemTags.HEAD_ARMOR),
                GTItems.PARACETAMOL_PILL, GTItemModules.CLEANSE);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("regeneration"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.QUANTUM_STAR, GTItemModules.REGENERATION);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("mechanical_assist"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.FLUID_REGULATORS, GTItemModules.MECHANICAL_ASSIST);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("night_vision"),
                TagUtil.ingredient(ItemTags.HEAD_ARMOR),
                GTItems.NIGHTVISION_GOGGLES, GTItemModules.NIGHT_VISION);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("ppe_helmet"),
                TagUtil.ingredient(ItemTags.HEAD_ARMOR),
                GTItems.MASK_FILTER,
                GTItemModules.PPE);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("ppe_chestplate"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                ChemicalHelper.get(plate, PolyvinylChloride),
                GTItemModules.PPE);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("ppe_leggings"),
                TagUtil.ingredient(ItemTags.LEG_ARMOR),
                ChemicalHelper.get(plate, PolyvinylChloride),
                GTItemModules.PPE);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("ppe_boots"),
                TagUtil.ingredient(ItemTags.FOOT_ARMOR),
                ChemicalHelper.get(plate, PolyvinylChloride),
                GTItemModules.PPE);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("sensor"),
                TagUtil.ingredient(ItemTags.HEAD_ARMOR),
                GTItems.SENSORS, GTItemModules.SENSOR);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("wireless_charger"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.SENSORS, GTItemModules.WIRELESS_CHARGER);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("jetpack"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.POWER_THRUSTER, GTItemModules.JETPACK);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("advanced_jetpack"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.POWER_THRUSTER_ADVANCED, GTItemModules.ADVANCED_JETPACK);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("liquid_fuel_jetpack"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.LIQUID_FUEL_THRUSTER, GTItemModules.LIQUID_FUEL_JETPACK);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("creative_flight"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                GTItems.GRAVITATION_ENGINE, GTItemModules.CREATIVE_FLIGHT);

        EquipmentFoundryRecipeHelper.addEquipmentFoundryRecipe(provider, GTCEu.id("fluid_storage"),
                TagUtil.ingredient(ItemTags.CHEST_ARMOR),
                TagUtil.ingredient(CustomTags.FLUID_CELLS), GTItemModules.FLUID_STORAGE);
    }
}
