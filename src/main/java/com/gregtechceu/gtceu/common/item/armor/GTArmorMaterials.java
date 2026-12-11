package com.gregtechceu.gtceu.common.item.armor;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.armor.ArmorStats;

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

    // GTO: Hydraulic, Nano-Fiber and Quark-Matter armour match the GTO edition's armour grades I, II and III
    // (b4d2cb0b6): 30, 45 and 60 armour for a full set, 5, 6 and 7 toughness and 2.5, 5 and 7.5 extra health per
    // piece, and 1/24 and 1/12 knockback resistance per piece for II and III. GTO's sets lose most of this without
    // power; these keep it, as GT's armour always has. The pieces split a set's armour 15/40/30/15%, as in GTO.
    // Vanilla caps armour at 30 and toughness at 20; Apothic Attributes and AttributeFix in the pack lift the caps.
    public static final ArmorMaterial HYDRAULIC = ArmorStats.register(
            create("hydraulic", 4, 9, 12, 4, 50, 5.0F),
            new ArmorStats(4.5, 12, 9, 4.5, 5, 0, 2.5));
    public static final ArmorMaterial NANO_MUSCLE = ArmorStats.register(
            create("nano_muscle", 6, 13, 18, 6, 50, 6.0F),
            new ArmorStats(6.75, 18, 13.5, 6.75, 6, 1.0 / 24, 5));
    public static final ArmorMaterial QUARK_TECH = ArmorStats.register(
            create("quark_tech", 9, 18, 24, 9, 50, 7.0F),
            new ArmorStats(9, 24, 18, 9, 7, 1.0 / 12, 7.5));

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
