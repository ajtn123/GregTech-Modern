package com.gregtechceu.gtceu.api.item.armor;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Exact armour attributes for an {@link ArmorMaterial}, which only holds whole armour points and no health. A
 * material with stats gets them instead of its own when {@link BaseArmorItem} builds an item's attributes.
 * <p>
 * Added to give GT's powered armour the protection of the GTO edition's armour grades.
 *
 * @param helmet              armour points of the helmet
 * @param chestplate          armour points of the chestplate
 * @param leggings            armour points of the leggings
 * @param boots               armour points of the boots
 * @param toughness           armour toughness of each piece
 * @param knockbackResistance knockback resistance of each piece, 0 to 1
 * @param maxHealth           extra maximum health of each piece
 */
public record ArmorStats(double helmet, double chestplate, double leggings, double boots, double toughness,
                         double knockbackResistance, double maxHealth) {

    private static final Map<ArmorMaterial, ArmorStats> BY_MATERIAL = new IdentityHashMap<>();

    /** Gives the material these stats; returns the material. */
    public static ArmorMaterial register(ArmorMaterial material, ArmorStats stats) {
        BY_MATERIAL.put(material, stats);
        return material;
    }

    public static @Nullable ArmorStats get(ArmorMaterial material) {
        return BY_MATERIAL.get(material);
    }

    public double armor(ArmorType type) {
        return switch (type) {
            case HELMET -> helmet;
            case CHESTPLATE -> chestplate;
            case LEGGINGS -> leggings;
            case BOOTS -> boots;
            case BODY -> 0;
        };
    }

    public double setArmor() {
        return helmet + chestplate + leggings + boots;
    }

    /** Like {@link ArmorMaterial#createAttributes(ArmorType)}, with the same modifier ids, plus maximum health. */
    public ItemAttributeModifiers createAttributes(ArmorType type) {
        var builder = ItemAttributeModifiers.builder();
        var slotGroup = EquipmentSlotGroup.bySlot(type.getSlot());
        Identifier id = Identifier.withDefaultNamespace("armor." + type.getName());
        builder.add(Attributes.ARMOR, new AttributeModifier(id, armor(type), AttributeModifier.Operation.ADD_VALUE),
                slotGroup);
        builder.add(Attributes.ARMOR_TOUGHNESS,
                new AttributeModifier(id, toughness, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        if (knockbackResistance > 0) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(id, knockbackResistance, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        }
        if (maxHealth > 0) {
            builder.add(Attributes.MAX_HEALTH, new AttributeModifier(GTCEu.id("armor_health." + type.getName()),
                    maxHealth, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        }
        return builder.build();
    }
}
