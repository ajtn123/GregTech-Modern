package com.gregtechceu.gtceu.integration.jade.provider;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.machine.electric.TransformerMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class TransformerBlockProvider extends MachineInfoProvider<TransformerMachine, CompoundTag> {

    public TransformerBlockProvider() {
        super(GTCEu.id("transformer"), TransformerMachine.class);
    }

    @Override
    protected CompoundTag write(TransformerMachine transformer) {
        var tag = new CompoundTag();
        tag.putInt("side", transformer.getFrontFacing().get3DDataValue());
        tag.putBoolean("transformUp", transformer.isTransformUp());
        tag.putInt("baseAmp", transformer.getBaseAmp());
        tag.putInt("baseVoltage", transformer.getDefinition().getTier());
        return tag;
    }

    @Override
    protected void addTooltip(CompoundTag data, ITooltip tooltip, Player player, BlockAccessor block,
                              BlockEntity blockEntity, IPluginConfig config) {
        boolean transformUp = data.getBooleanOr("transformUp", false);
        int voltage = data.getIntOr("baseVoltage", 0);
        int amp = data.getIntOr("baseAmp", 0);
        if (transformUp) {
            tooltip.add(Component.translatable("gtceu.top.transform_up",
                    power(voltage, amp * 4), power(voltage + 1, amp)));
        } else {
            tooltip.add(Component.translatable("gtceu.top.transform_down",
                    power(voltage + 1, amp), power(voltage, amp * 4)));
        }

        if (block.getHitResult().getDirection() ==
                Direction.from3DDataValue(data.getIntOr("side", 0))) {
            tooltip.add(
                    Component.translatable(
                            (transformUp ? "gtceu.top.transform_output" : "gtceu.top.transform_input"),
                            power(voltage + 1, amp)));
        } else {
            tooltip.add(
                    Component.translatable(
                            (transformUp ? "gtceu.top.transform_input" : "gtceu.top.transform_output"),
                            power(voltage, amp * 4)));
        }
    }

    /** Writes a voltage and its amperage, such as "LV (4 A)". */
    static Component power(int tier, int amperage) {
        return Component.literal(GTValues.VNF[tier])
                .append(Component.translatable("gtceu.universal.padded_parentheses",
                        Component.translatable("gtceu.jade.amperage_use", FormattingUtil.formatNumbers(amperage)))
                        .withStyle(ChatFormatting.WHITE));
    }
}
