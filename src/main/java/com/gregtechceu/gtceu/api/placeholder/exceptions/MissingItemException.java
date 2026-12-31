package com.gregtechceu.gtceu.api.placeholder.exceptions;

import net.minecraft.network.chat.Component;

public class MissingItemException extends PlaceholderException {

    /** @param item the end of a language key below {@code gtceu.computer_monitor_cover.item} */
    public MissingItemException(String item, int slot) {
        super(Component.translatable("gtceu.computer_monitor_cover.error.missing_item",
                Component.translatable("gtceu.computer_monitor_cover.item." + item), slot));
    }
}
