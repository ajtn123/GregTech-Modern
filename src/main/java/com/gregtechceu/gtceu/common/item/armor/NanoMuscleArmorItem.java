package com.gregtechceu.gtceu.common.item.armor;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.armor.ModularArmorItem;

import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import org.jetbrains.annotations.Nullable;

public class NanoMuscleArmorItem extends ModularArmorItem {

    public NanoMuscleArmorItem(ArmorMaterial material, ArmorType type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public float getHeatResistance() {
        return getType() == ArmorType.CHESTPLATE ? 0.75f : 1.0f;
    }

    @Override
    public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentSlot slot,
                                                EquipmentClientInfo.LayerType layerType) {
        var texture = super.getArmorTexture(stack, slot, layerType);
        if (texture != null) return texture;

        return slot != EquipmentSlot.LEGS ?
                GTCEu.id("textures/armor/nano_muscle_suite_1.png") :
                GTCEu.id("textures/armor/nano_muscle_suite_2.png");
    }
}
