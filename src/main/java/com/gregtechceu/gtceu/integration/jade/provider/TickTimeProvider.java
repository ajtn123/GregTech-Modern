package com.gregtechceu.gtceu.integration.jade.provider;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Locale;

/**
 * Shows how long a machine's server ticks take, averaged per game tick, from the GTO edition's tick time display
 * (d9b2f394). Machines are timed only while someone looks at them.
 */
public class TickTimeProvider extends MachineInfoProvider<MetaMachine, CompoundTag> {

    public TickTimeProvider() {
        super(GTCEu.id("tick_time_info"), MetaMachine.class);
    }

    @Override
    protected CompoundTag write(MetaMachine machine) {
        var tag = new CompoundTag();
        var timer = machine.watchTickTime();
        long gameTime = machine.getLevel() == null ? 0 : machine.getLevel().getGameTime();
        tag.putDouble("average", timer.averageNanos(gameTime));
        tag.putLong("max", timer.maxNanos(gameTime));
        tag.putInt("ticks", timer.ticksCovered(gameTime));
        return tag;
    }

    @Override
    protected void addTooltip(CompoundTag data, ITooltip tooltip, Player player, BlockAccessor block,
                              BlockEntity blockEntity, IPluginConfig config) {
        // The first answer covers no finished tick yet
        if (data.getIntOr("ticks", 0) < 2) return;
        double average = data.getDoubleOr("average", 0);
        var line = Component.translatable("gtceu.top.tick_time", format(average));
        if (block.showDetails()) {
            line.append(Component.translatable("gtceu.top.tick_time.max", format(data.getLongOr("max", 0)))
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(line);
    }

    /** Nanoseconds as µs, or ms from 1 ms. */
    static String format(double nanos) {
        if (nanos >= 1_000_000) return String.format(Locale.ROOT, "%.2f ms", nanos / 1_000_000);
        return String.format(Locale.ROOT, "%.1f µs", nanos / 1_000);
    }
}
