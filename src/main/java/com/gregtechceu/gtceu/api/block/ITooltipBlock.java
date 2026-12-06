package com.gregtechceu.gtceu.api.block;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * A block that adds lines to the tooltip of its item. Minecraft 26.1 no longer asks blocks for tooltips, so GT's
 * tooltip listener asks blocks that implement this.
 */
public interface ITooltipBlock {

    /**
     * @param tooltip the tooltip so far: the item's name, then the lines blocks add. Lines added after the name go
     *                after it, before the rest of the item's tooltip.
     */
    void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag);
}
