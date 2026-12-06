package com.gregtechceu.gtceu.api.item.armor;

import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import org.jetbrains.annotations.Nullable;

/**
 * Client extensions that route worn armor textures to {@link BaseArmorItem#getArmorTexture} and, for armor with
 * {@link ArmorComponentItem#getArmorLogic armor logic}, worn armor models to the logic. NeoForge allows one set of
 * client extensions per item.
 */
@OnlyIn(Dist.CLIENT)
public class GTArmorClientExtensions implements IClientItemExtensions {

    public static final GTArmorClientExtensions INSTANCE = new GTArmorClientExtensions();

    @Override
    public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
                                                EquipmentClientInfo.Layer layer, Identifier _default) {
        if (stack.getItem() instanceof BaseArmorItem armor) {
            return armor.getArmorTexture(stack, armor.getEquipmentSlot(), type);
        }
        return null;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public Model getHumanoidArmorModel(ItemStack stack, EquipmentClientInfo.LayerType layerType, Model original) {
        if (stack.getItem() instanceof ArmorComponentItem armor && armor.getArmorLogic() != null) {
            return armor.getArmorLogic().getArmorModel(stack, layerType, original);
        }
        return original;
    }
}
