package com.gregtechceu.gtceu.api.item;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IComponentCapability;
import com.gregtechceu.gtceu.api.item.component.IItemComponent;

import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IItemExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public interface IComponentItem extends ItemLike, IItemExtension, IItemDetails {

    List<IItemComponent> getComponents();

    void attachComponents(IItemComponent... components);

    @Override
    default void appendItemDetails(ItemStack stack, Item.TooltipContext context, Consumer<Component> lines,
                                   TooltipFlag flag) {
        List<Component> tooltip = new ArrayList<>();
        for (var component : getComponents()) {
            if (component instanceof IAddInformation information) {
                information.appendHoverText(stack, context, tooltip, flag);
            }
        }
        tooltip.forEach(lines);
    }

    default void attachCapabilities(RegisterCapabilitiesEvent event) {
        for (IItemComponent component : getComponents()) {
            if (component instanceof IComponentCapability componentCapability) {
                componentCapability.attachCapabilities(event, this.asItem());
            }
        }
    }

    default void fillItemCategory(CreativeModeTab category, NonNullList<ItemStack> items) {}
}
