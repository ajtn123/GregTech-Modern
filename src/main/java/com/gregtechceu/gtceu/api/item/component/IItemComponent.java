package com.gregtechceu.gtceu.api.item.component;

import com.gregtechceu.gtceu.api.item.IComponentItem;

import net.minecraft.world.item.Item;

/**
 * Describes a generic component attachable to a {@link IComponentItem}
 * Multiple components can be attached to one item
 */
public interface IItemComponent {

    default void onAttached(Item item) {}

    /**
     * GTO: when true, a held item whose data changes, such as its charge, keeps its place in the hand instead of
     * playing the re-equip animation. Changing to another item or slot still plays it.
     */
    default boolean suppressReequipOnDataChange() {
        return false;
    }
}
