package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;

import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * A super or quantum chest or tank item that stores what it is right-clicked with in an inventory, like a bundle.
 * From the GTO edition (6534928d9).
 * <p>
 * Right-clicking a filled storage item onto another stack, or another stack onto a filled storage item, deposits that
 * stack. Empty storage items keep the vanilla behaviour.
 */
public abstract class SuperStorageMachineItem extends MetaMachineItem {

    protected SuperStorageMachineItem(MetaMachineBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        var result = deposit(stack, slot.getItem(), player);
        if (result == null) return false;
        slot.setByPlayer(result);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        var result = deposit(stack, other, player);
        if (result == null) return false;
        carried.set(result);
        slot.setChanged();
        return true;
    }

    /**
     * Deposits what it can of {@code source} into the storage item {@code stack}.
     *
     * @return what replaces {@code source}, or {@code null} to keep the vanilla click behaviour
     */
    protected abstract @Nullable ItemStack deposit(ItemStack stack, ItemStack source, Player player);
}
