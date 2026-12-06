package com.gregtechceu.gtceu.common.item.armor;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ArmorProperty;
import com.gregtechceu.gtceu.api.item.armor.BaseArmorItem;
import com.gregtechceu.gtceu.client.model.runtimegen.ArmorItemModelGenerator;

import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;

import org.jetbrains.annotations.Nullable;

/**
 * Armor made of a GT {@link Material} with an {@link ArmorProperty}.
 */
public class GTArmorItem extends BaseArmorItem {

    public final Material material;
    public final ArmorProperty armorProperty;

    public GTArmorItem(ArmorType type, Properties properties, Material material, ArmorProperty armorProperty) {
        super(armorProperty.getArmorMaterial(), type, properties);
        this.material = material;
        this.armorProperty = armorProperty;
        if (GTCEu.isClientSide()) {
            ArmorItemModelGenerator.add(this, type);
        }
    }

    /**
     * @return the translation key: a material specific one if it exists, the generic one for the armor type otherwise
     */
    public String getArmorDescriptionId() {
        String matSpecificKey = String.format("item.%s.%s_%s",
                material.getModid(), material.getName(), type.getName());
        if (Language.getInstance().has(matSpecificKey)) {
            return matSpecificKey;
        }
        return "item.gtceu.armor." + type.getName();
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getArmorDescriptionId(), material.getLocalizedName());
    }

    @Override
    public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentSlot slot,
                                                EquipmentClientInfo.LayerType layerType) {
        return armorProperty.getCustomTextureGetter().getCustomTexture(stack, slot, layerType);
    }

    @Override
    public boolean useDefaultClientExtensions() {
        // GTMaterialItems registers extensions that also tint the layers
        return false;
    }
}
