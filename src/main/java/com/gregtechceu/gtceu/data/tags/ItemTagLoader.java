package com.gregtechceu.gtceu.data.tags;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.utils.TagUtil;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

import com.tterrag.registrate.providers.RegistrateItemTagsProvider;

import java.util.Objects;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

@SuppressWarnings({ "SameParameterValue", "DataFlowIssue" })
public class ItemTagLoader {

    public static void init(RegistrateItemTagsProvider provider) {
        provider.tag(CustomTags.DOUGHS).addTag(CustomTags.WHEAT_DOUGHS);
        provider.tag(CustomTags.WHEAT_GRAINS)
                .add(ChemicalHelper.getItemOrThrow(dust, Wheat));
        provider.tag(CustomTags.GRAINS).addTag(CustomTags.WHEAT_GRAINS);

        provider.tag(TagUtil.createItemTag("foods/dough")).addTag(CustomTags.DOUGHS);

        // spotless:off
        // the coral blocks: alive, dead, both
        provider.tag(CustomTags.ALIVE_CORAL_BLOCK_ITEMS)
                .add(Items.BRAIN_CORAL_BLOCK, Items.BUBBLE_CORAL_BLOCK, Items.FIRE_CORAL_BLOCK, Items.TUBE_CORAL_BLOCK, Items.HORN_CORAL_BLOCK);
        provider.tag(CustomTags.DEAD_CORAL_BLOCK_ITEMS)
                .add(Items.DEAD_BRAIN_CORAL_BLOCK, Items.DEAD_BUBBLE_CORAL_BLOCK, Items.DEAD_FIRE_CORAL_BLOCK, Items.DEAD_TUBE_CORAL_BLOCK, Items.DEAD_HORN_CORAL_BLOCK);
        provider.tag(CustomTags.CORAL_BLOCK_ITEMS)
                .addTag(CustomTags.ALIVE_CORAL_BLOCK_ITEMS)
                .addTag(CustomTags.DEAD_CORAL_BLOCK_ITEMS);

        // the coral plants (the V-shaped pointy ones)
        provider.tag(CustomTags.ALIVE_CORAL_PLANT_ITEMS)
                .add(Items.BRAIN_CORAL, Items.BUBBLE_CORAL, Items.FIRE_CORAL, Items.TUBE_CORAL, Items.HORN_CORAL);
        provider.tag(CustomTags.DEAD_CORAL_PLANT_ITEMS)
                .add(Items.DEAD_BRAIN_CORAL, Items.DEAD_BUBBLE_CORAL, Items.DEAD_FIRE_CORAL, Items.DEAD_TUBE_CORAL, Items.DEAD_HORN_CORAL);
        provider.tag(CustomTags.CORAL_PLANT_ITEMS)
                .addTag(CustomTags.ALIVE_CORAL_PLANT_ITEMS)
                .addTag(CustomTags.DEAD_CORAL_PLANT_ITEMS);

        // the coral fans (the flat circular ones)
        provider.tag(CustomTags.ALIVE_CORAL_FAN_ITEMS)
                .add(Items.BRAIN_CORAL_FAN, Items.BUBBLE_CORAL_FAN, Items.FIRE_CORAL_FAN, Items.TUBE_CORAL_FAN, Items.HORN_CORAL_FAN);
        provider.tag(CustomTags.DEAD_CORAL_FAN_ITEMS)
                .add(Items.DEAD_BRAIN_CORAL_FAN, Items.DEAD_BUBBLE_CORAL_FAN, Items.DEAD_FIRE_CORAL_FAN, Items.DEAD_TUBE_CORAL_FAN, Items.DEAD_HORN_CORAL_FAN);
        provider.tag(CustomTags.CORAL_FAN_ITEMS)
                .addTag(CustomTags.ALIVE_CORAL_FAN_ITEMS)
                .addTag(CustomTags.DEAD_CORAL_FAN_ITEMS);

        // all the coral items (except the blocks)
        provider.tag(CustomTags.ALIVE_CORAL_ITEMS)
                .addTag(CustomTags.ALIVE_CORAL_PLANT_ITEMS)
                .addTag(CustomTags.ALIVE_CORAL_FAN_ITEMS);
        provider.tag(CustomTags.DEAD_CORAL_ITEMS)
                .addTag(CustomTags.DEAD_CORAL_PLANT_ITEMS)
                .addTag(CustomTags.DEAD_CORAL_FAN_ITEMS);
        provider.tag(CustomTags.CORAL_ITEMS)
                .addTag(CustomTags.ALIVE_CORAL_ITEMS)
                .addTag(CustomTags.DEAD_CORAL_ITEMS);
        // spotless:on

        provider.tag(CustomTags.WHITE_LENS)
                .add(ChemicalHelper.getItemOrThrow(lens, Glass))
                .add(ChemicalHelper.getItemOrThrow(lens, NetherStar));
        provider.tag(CustomTags.LIGHT_BLUE_LENS)
                .add(ChemicalHelper.getItemOrThrow(lens, Diamond));
        provider.tag(CustomTags.RED_LENS)
                .add(ChemicalHelper.getItemOrThrow(lens, Ruby));
        provider.tag(CustomTags.GREEN_LENS)
                .add(ChemicalHelper.getItemOrThrow(lens, Emerald));
        provider.tag(CustomTags.BLUE_LENS)
                .add(ChemicalHelper.getItemOrThrow(lens, Sapphire));
        provider.tag(CustomTags.PURPLE_LENS)
                .add(ChemicalHelper.getItemOrThrow(lens, Amethyst));

        provider.tag(CustomTags.PISTONS).add(Items.PISTON, Items.STICKY_PISTON);

        // add treated wood stick to vanilla sticks tag
        provider.tag(Tags.Items.RODS_WOODEN)
                .add(ChemicalHelper.getItemOrThrow(TagPrefix.rod, TreatedWood));

        // add treated and untreated wood plates to vanilla planks tag
        provider.tag(ItemTags.PLANKS)
                .add(ChemicalHelper.getItemOrThrow(plate, TreatedWood))
                .add(ChemicalHelper.getItemOrThrow(plate, Wood));

        // every tier's circuit tag exists, though GT has no circuits past UHV: 26.1 rejects recipes that name a tag
        // that does not exist, and machine recipes up to MAX use them. Addons and packs fill the higher tiers.
        for (var circuits : CustomTags.CIRCUITS_ARRAY) {
            provider.tag(circuits);
        }
        provider.tag(CustomTags.CIRCUITS)
                .addTag(CustomTags.ULV_CIRCUITS)
                .addTag(CustomTags.LV_CIRCUITS)
                .addTag(CustomTags.MV_CIRCUITS)
                .addTag(CustomTags.HV_CIRCUITS)
                .addTag(CustomTags.EV_CIRCUITS)
                .addTag(CustomTags.IV_CIRCUITS)
                .addTag(CustomTags.LuV_CIRCUITS)
                .addTag(CustomTags.ZPM_CIRCUITS)
                .addTag(CustomTags.UV_CIRCUITS)
                .addTag(CustomTags.UHV_CIRCUITS)
                .addOptionalTag(CustomTags.UEV_CIRCUITS)
                .addOptionalTag(CustomTags.UIV_CIRCUITS)
                .addOptionalTag(CustomTags.UXV_CIRCUITS)
                .addOptionalTag(CustomTags.OpV_CIRCUITS)
                .addOptionalTag(CustomTags.MAX_CIRCUITS);

        provider.tag(CustomTags.BATTERIES)
                .addTag(CustomTags.ULV_BATTERIES)
                .addTag(CustomTags.LV_BATTERIES)
                .addTag(CustomTags.MV_BATTERIES)
                .addTag(CustomTags.HV_BATTERIES)
                .addTag(CustomTags.EV_BATTERIES)
                .addTag(CustomTags.IV_BATTERIES)
                .addTag(CustomTags.LuV_BATTERIES)
                .addTag(CustomTags.ZPM_BATTERIES)
                .addTag(CustomTags.UV_BATTERIES)
                .addTag(CustomTags.UHV_BATTERIES);

        // Add highTierContent items as optional entries so it doesn't error
        provider.tag(CustomTags.ELECTRIC_MOTORS)
                .addOptional(GTItems.ELECTRIC_MOTOR_UHV.get())
                .addOptional(GTItems.ELECTRIC_MOTOR_UEV.get())
                .addOptional(GTItems.ELECTRIC_MOTOR_UIV.get())
                .addOptional(GTItems.ELECTRIC_MOTOR_UXV.get())
                .addOptional(GTItems.ELECTRIC_MOTOR_OpV.get());

        provider.tag(CustomTags.ELECTRIC_PUMPS)
                .addOptional(GTItems.ELECTRIC_PUMP_UHV.get())
                .addOptional(GTItems.ELECTRIC_PUMP_UEV.get())
                .addOptional(GTItems.ELECTRIC_PUMP_UIV.get())
                .addOptional(GTItems.ELECTRIC_PUMP_UXV.get())
                .addOptional(GTItems.ELECTRIC_PUMP_OpV.get());

        provider.tag(CustomTags.FLUID_REGULATORS)
                .addOptional(GTItems.FLUID_REGULATOR_UHV.get())
                .addOptional(GTItems.FLUID_REGULATOR_UEV.get())
                .addOptional(GTItems.FLUID_REGULATOR_UIV.get())
                .addOptional(GTItems.FLUID_REGULATOR_UXV.get())
                .addOptional(GTItems.FLUID_REGULATOR_OpV.get());

        provider.tag(CustomTags.CONVEYOR_MODULES)
                .addOptional(GTItems.CONVEYOR_MODULE_UHV.get())
                .addOptional(GTItems.CONVEYOR_MODULE_UEV.get())
                .addOptional(GTItems.CONVEYOR_MODULE_UIV.get())
                .addOptional(GTItems.CONVEYOR_MODULE_UXV.get())
                .addOptional(GTItems.CONVEYOR_MODULE_OpV.get());

        provider.tag(CustomTags.ELECTRIC_PISTONS)
                .addOptional(GTItems.ELECTRIC_PISTON_UHV.get())
                .addOptional(GTItems.ELECTRIC_PISTON_UEV.get())
                .addOptional(GTItems.ELECTRIC_PISTON_UIV.get())
                .addOptional(GTItems.ELECTRIC_PISTON_UXV.get())
                .addOptional(GTItems.ELECTRIC_PISTON_OpV.get());

        provider.tag(CustomTags.ROBOT_ARMS)
                .addOptional(GTItems.ROBOT_ARM_UHV.get())
                .addOptional(GTItems.ROBOT_ARM_UEV.get())
                .addOptional(GTItems.ROBOT_ARM_UIV.get())
                .addOptional(GTItems.ROBOT_ARM_UXV.get())
                .addOptional(GTItems.ROBOT_ARM_OpV.get());

        provider.tag(CustomTags.FIELD_GENERATORS)
                .addOptional(GTItems.FIELD_GENERATOR_UHV.get())
                .addOptional(GTItems.FIELD_GENERATOR_UEV.get())
                .addOptional(GTItems.FIELD_GENERATOR_UIV.get())
                .addOptional(GTItems.FIELD_GENERATOR_UXV.get())
                .addOptional(GTItems.FIELD_GENERATOR_OpV.get());

        provider.tag(CustomTags.EMITTERS)
                .addOptional(GTItems.EMITTER_UHV.get())
                .addOptional(GTItems.EMITTER_UEV.get())
                .addOptional(GTItems.EMITTER_UIV.get())
                .addOptional(GTItems.EMITTER_UXV.get())
                .addOptional(GTItems.EMITTER_OpV.get());

        provider.tag(CustomTags.SENSORS)
                .addOptional(GTItems.SENSOR_UHV.get())
                .addOptional(GTItems.SENSOR_UEV.get())
                .addOptional(GTItems.SENSOR_UIV.get())
                .addOptional(GTItems.SENSOR_UXV.get())
                .addOptional(GTItems.SENSOR_OpV.get());

        provider.tag(CustomTags.TOOLS_IGNITER)
                .addTag(ItemTags.CREEPER_IGNITERS);

        // Add sodalite and lazurite as enchanting fuels
        provider.tag(Tags.Items.ENCHANTING_FUELS)
                .add(ChemicalHelper.getItemOrThrow(gem, Lazurite))
                .add(ChemicalHelper.getItemOrThrow(gem, Sodalite));

        // Curios
        provider.tag(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("curios", "gtceu_magnet")))
                .add(GTItems.ITEM_MAGNET_LV.get())
                .add(GTItems.ITEM_MAGNET_HV.get());
        provider.tag(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("curios", "hands")))
                .add(GTItems.RUBBER_GLOVES.get());
        provider.tag(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("curios", "head")))
                .add(GTItems.FACE_MASK.get());

        provider.tag(CustomTags.HIDDEN_FROM_RECIPE_VIEWERS)
                .addOptional(GTItems.SPOILABLE_1.get())
                .addOptional(GTItems.SPOILABLE_2.get())
                .addOptional(GTItems.SPOILABLE_3.get())
                .addOptional(GTItems.SPOILABLE_4.get())
                .addOptional(GTItems.SPOILABLE_5.get())
                .addOptional(GTItems.ENTITY_SPOILABLE.get());
    }

    private static TagAppender<Item, Item> addTag(RegistrateItemTagsProvider provider,
                                                                                 TagPrefix prefix, Material material) {
        return provider.tag(Objects.requireNonNull(ChemicalHelper.getTag(prefix, material),
                "%s/%s doesn't have any tags!".formatted(prefix, material)));
    }
}
