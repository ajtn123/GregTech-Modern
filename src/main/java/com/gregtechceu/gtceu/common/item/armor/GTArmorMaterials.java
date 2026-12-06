package com.gregtechceu.gtceu.common.item.armor;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

/**
 * Armor materials of GT's own armor. Minecraft 26.1 dropped the armor material registry: a material is a plain value
 * whose {@link ArmorMaterial#assetId() asset} names the equipment asset in {@code assets/gtceu/equipment}.
 * <p>
 * These materials have no durability and no repair tag: the items manage durability themselves.
 */
public final class GTArmorMaterials {

    private GTArmorMaterials() {}

    public static final ArmorMaterial GOGGLES = create("goggles", 0, 0, 0, 0, 0, 0.0F);
    public static final ArmorMaterial JETPACK = create("jetpack", 0, 0, 0, 0, 0, 0.0F);
    public static final ArmorMaterial BAD_PPE_EQUIPMENT = create("bad_ppe_equipment", 1, 2, 3, 1, 10, 0.0F);
    public static final ArmorMaterial GOOD_PPE_EQUIPMENT = create("good_ppe_equipment", 2, 5, 6, 2, 10, 0.0F);
    public static final ArmorMaterial HYDRAULIC = create("hydraulic", 3, 6, 8, 3, 50, 2.0F);
    public static final ArmorMaterial NANO_MUSCLE = create("nano_muscle", 4, 8, 12, 4, 50, 4.0F);
    // Note: Quark-Matter Armor exceeds Vanilla's Armor and Toughness limits.
    // We may want to consider Apothic Attributes in the future if other modular tool/gear systems demand it and justify
    // it, this is slightly misleading but suffices for vanilla
    public static final ArmorMaterial QUARK_TECH = create("quark_tech", 6, 12, 18, 6, 50, 5.0F);

    public static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, GTCEu.id(name));
    }

    private static ArmorMaterial create(String name, int boots, int leggings, int chestplate, int helmet,
                                        int enchantability, float toughness) {
        Holder<SoundEvent> sound = SoundEvents.ARMOR_EQUIP_GENERIC;
        return new ArmorMaterial(0, Map.of(ArmorType.BOOTS, boots, ArmorType.LEGGINGS, leggings,
                ArmorType.CHESTPLATE, chestplate, ArmorType.HELMET, helmet), enchantability, sound, toughness, 0.0F,
                null, asset(name));
    }
}
