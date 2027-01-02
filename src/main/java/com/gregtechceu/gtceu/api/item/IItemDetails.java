// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.function.Consumer;

/** GT item details displayed before the stack's data component tooltips. */
public interface IItemDetails {

    void appendItemDetails(ItemStack stack, Item.TooltipContext context, Consumer<Component> lines, TooltipFlag flag);
}
