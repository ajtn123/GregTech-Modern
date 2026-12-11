package com.gregtechceu.gtceu.api.machine.feature;

import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;

import java.util.List;

/**
 * A machine with GTO's anti-clog switch: while on, an item may only occupy one of its input slots, so a single
 * ingredient cannot fill them all. Off by default. Multi-tank fluid inputs already hold one tank per fluid.
 */
public interface IAntiClogMachine extends IMachineFeature {

    /** The item inputs the switch covers; those with a single slot are left out. */
    List<NotifiableItemStackHandler> getAntiClogInventories();

    private List<NotifiableItemStackHandler> multiSlotInventories() {
        return getAntiClogInventories().stream().filter(inventory -> inventory.getSlots() > 1).toList();
    }

    default boolean hasAntiClog() {
        return !multiSlotInventories().isEmpty();
    }

    default boolean isAntiClog() {
        for (var inventory : multiSlotInventories()) {
            if (inventory.storage.isUniqueItems()) return true;
        }
        return false;
    }

    default void setAntiClog(boolean antiClog) {
        for (var inventory : multiSlotInventories()) inventory.setUniqueItems(antiClog);
    }
}
