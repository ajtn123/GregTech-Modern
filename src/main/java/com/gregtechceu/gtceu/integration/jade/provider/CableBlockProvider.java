package com.gregtechceu.gtceu.integration.jade.provider;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.block.CableBlock;
import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;


public class CableBlockProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        BlockEntity be = blockAccessor.getBlockEntity();
        if (be != null) {
            CompoundTag data = blockAccessor.getServerData().getCompoundOrEmpty(getUid().toString());
            if (data.get("cableData") instanceof CompoundTag) {
                var tag = data.getCompoundOrEmpty("cableData");
                long voltage = tag.getLongOr("currentVoltage", 0L);
                double amperage = tag.getDoubleOr("currentAmperage", 0D);
                int temperature = tag.getIntOr("temperature", 0);
                iTooltip.add(Component.translatable("gtceu.top.cable_voltage"));
                if (voltage != 0) {
                    iTooltip.append(Component.literal(GTValues.VNF[GTUtil.getTierByVoltage(voltage)]));
                    iTooltip.append(Component.literal(" / "));
                }
                iTooltip.append(Component.literal(GTValues.VNF[GTUtil.getTierByVoltage(tag.getLongOr("maxVoltage", 0L))]));

                iTooltip.add(Component.translatable("gtceu.top.cable_amperage"));
                if (amperage != 0) {
                    iTooltip.append(Component.literal(FormattingUtil.formatNumbers(amperage) + " / "));
                }
                iTooltip.append(Component.translatable("gtceu.jade.amperage_use",
                        FormattingUtil.formatNumbers(tag.getDoubleOr("maxAmperage", 0D))));

                if (temperature != CableBlockEntity.getDefaultTemp()) {
                    iTooltip.add(Component.translatable("gtceu.top.cable_overloaded", progressToFailure(
                            CableBlockEntity.getDefaultTemp(), CableBlockEntity.getMeltTemp(), temperature))
                            .withStyle(ChatFormatting.DARK_RED));
                }
            }
        }
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        CompoundTag data = compoundTag.getCompoundOrEmpty(getUid().toString());
        if (blockAccessor.getBlock() instanceof CableBlock cableBlock) {
            CableBlockEntity cable = (CableBlockEntity) cableBlock.getPipeTile(blockAccessor.getLevel(),
                    blockAccessor.getPosition());
            if (cable != null) {
                var cableData = new CompoundTag();
                cableData.putLong("maxVoltage", cable.getMaxVoltage());
                cableData.putLong("currentVoltage", cable.getCurrentMaxVoltage());
                cableData.putDouble("maxAmperage", cable.getMaxAmperage());
                cableData.putDouble("currentAmperage", cable.getAverageAmperage());
                cableData.putInt("temperature", cable.getTemperature());
                data.put("cableData", cableData);
            }
        }
        compoundTag.put(getUid().toString(), data);
    }

    @Override
    public Identifier getUid() {
        return GTCEu.id("cable_info");
    }

    private int progressToFailure(int base, int melt, int current) {
        return (100 * (current - base)) / (melt - base);
    }
}
