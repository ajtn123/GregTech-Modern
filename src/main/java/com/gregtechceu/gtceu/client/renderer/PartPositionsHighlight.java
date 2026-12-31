package com.gregtechceu.gtceu.client.renderer;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

/**
 * Draws a multiblock's part positions in the world: green boxes where a part can replace a block, blue boxes around
 * parts already placed. From the GTO edition (c3691a08).
 */
public final class PartPositionsHighlight {

    public static final long DURATION_MILLIS = 30_000;
    public static final int OPEN_COLOR = 0xFF40E040;
    public static final int FILLED_COLOR = 0xFF4080FF;

    private static final List<AABBHighlightRenderer.AABBHighlight> SHOWN = new ArrayList<>();

    private PartPositionsHighlight() {}

    public static boolean isShowing() {
        long now = System.currentTimeMillis();
        SHOWN.removeIf(h -> now - h.startMillis() >= h.durationMillis());
        return !SHOWN.isEmpty();
    }

    public static void hide() {
        SHOWN.forEach(AABBHighlightRenderer.AABBHighlight::remove);
        SHOWN.clear();
    }

    public static void show(long[] open, long[] filled, int total) {
        hide();
        add(open, OPEN_COLOR);
        add(filled, FILLED_COLOR);
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        if (open.length + filled.length == 0) {
            player.sendOverlayMessage(Component.translatable("gtceu.gui.part_positions.none"));
            return;
        }
        player.sendSystemMessage(Component.translatable("gtceu.gui.part_positions.legend"));
        if (open.length + filled.length < total) {
            player.sendSystemMessage(Component.translatable("gtceu.gui.part_positions.truncated",
                    formatNumbers(open.length + filled.length), formatNumbers(total)).withStyle(ChatFormatting.YELLOW));
        }
    }

    private static void add(long[] positions, int color) {
        for (long pos : positions) {
            var highlight = AABBHighlightRenderer.builder()
                    .aabb(BlockPos.of(pos))
                    .colorARGB(color)
                    .durationMillis(DURATION_MILLIS)
                    .phaseMillis(DURATION_MILLIS)
                    .build();
            AABBHighlightRenderer.INSTANCE.addHighlight(highlight);
            SHOWN.add(highlight);
        }
    }
}
