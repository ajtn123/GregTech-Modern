package com.gregtechceu.gtceu.api.placeholder.exceptions;

import net.minecraft.network.chat.Component;

public class PlaceholderException extends Exception {

    private final Component message;
    private int line = 0, symbol = 0;

    public PlaceholderException(Component message) {
        super(message.getString());
        this.message = message;
    }

    public void setLineInfo(int line, int symbol) {
        this.line = line;
        this.symbol = symbol;
    }

    public Component toComponent() {
        return Component.translatable("gtceu.computer_monitor_cover.error.position", line, symbol, message);
    }
}
