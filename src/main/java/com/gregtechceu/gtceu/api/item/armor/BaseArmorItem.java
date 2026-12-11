package com.gregtechceu.gtceu.api.item.armor;

import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Base class for GT armor. Minecraft 26.1 removed {@code ArmorItem}: armor is a plain item whose properties carry the
 * equippable, attribute and repair components, built here from an {@link ArmorMaterial} and {@link ArmorType}.
 */
public class BaseArmorItem extends Item {

    @Getter
    protected final ArmorMaterial material;
    @Getter
    protected final ArmorType type;

    public BaseArmorItem(ArmorMaterial material, ArmorType type, Properties properties) {
        this(material, type, properties, true);
    }

    /**
     * @param applyDurability false when the caller sets the durability on {@code properties} itself
     */
    protected BaseArmorItem(ArmorMaterial material, ArmorType type, Properties properties, boolean applyDurability) {
        super(armorProperties(properties, material, type, applyDurability));
        this.material = material;
        this.type = type;
    }

    /**
     * Like {@link Properties#humanoidArmor(ArmorMaterial, ArmorType)}, but a material without durability is
     * unbreakable and a material without a repair tag cannot be repaired.
     */
    public static Properties armorProperties(Properties properties, ArmorMaterial material, ArmorType type,
                                             boolean applyDurability) {
        if (!applyDurability) {
            // the caller set the durability
        } else if (material.durability() > 0) {
            properties.durability(type.getDurability(material.durability()));
        } else {
            properties.component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        }
        var stats = ArmorStats.get(material);
        properties.attributes(stats != null ? stats.createAttributes(type) : material.createAttributes(type));
        if (material.enchantmentValue() > 0) {
            properties.enchantable(material.enchantmentValue());
        }
        properties.component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot())
                .setEquipSound(material.equipSound())
                .setAsset(material.assetId())
                .build());
        if (material.repairIngredient() != null) {
            properties.repairable(material.repairIngredient());
        }
        return properties;
    }

    /**
     * The armor types worn by humanoids, in the order of {@link ArmorType#values()} (all but {@code BODY}).
     */
    public static final List<ArmorType> HUMANOID_TYPES = List.of(ArmorType.HELMET, ArmorType.CHESTPLATE,
            ArmorType.LEGGINGS, ArmorType.BOOTS);

    /**
     * @return whether the stack is humanoid armor, which replaces an {@code instanceof ArmorItem} check
     */
    public static boolean isArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    public EquipmentSlot getEquipmentSlot() {
        return type.getSlot();
    }

    public int getDefense() {
        return material.defense().getOrDefault(type, 0);
    }

    public float getToughness() {
        return material.toughness();
    }

    /**
     * Client only. The worn texture for a layer of this armor, or null for the texture from the equipment asset.
     *
     * @param slot      the slot this armor is worn in
     * @param layerType {@code HUMANOID_LEGGINGS} for the inner (leggings) model, {@code HUMANOID} otherwise
     */
    public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentSlot slot,
                                                EquipmentClientInfo.LayerType layerType) {
        return null;
    }

    /**
     * @return whether {@link GTArmorClientExtensions} should be registered for this item; return false when the
     *         item registers its own client extensions
     */
    public boolean useDefaultClientExtensions() {
        return true;
    }
}
