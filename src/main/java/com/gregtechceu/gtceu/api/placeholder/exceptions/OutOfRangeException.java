package com.gregtechceu.gtceu.api.placeholder.exceptions;

import com.gregtechceu.gtceu.utils.FormattingUtil;
import net.minecraft.network.chat.Component;

public class OutOfRangeException extends PlaceholderException {

    /** @param what the end of a language key below {@code gtceu.computer_monitor_cover.argument} */
    public OutOfRangeException(String what, int min, int max, int provided) {
        super(Component.translatable("gtceu.computer_monitor_cover.error.not_in_range",
                Component.translatable("gtceu.computer_monitor_cover.argument." + what),
                FormattingUtil.formatNumbers(min), FormattingUtil.formatNumbers(max),
                FormattingUtil.formatNumbers(provided)));
    }
}
