package com.gregtechceu.gtceu.common.module;

import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.api.item.module.TieredAttributeItemModule;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class MovementSpeedItemModule extends TieredAttributeItemModule {

    public MovementSpeedItemModule(Identifier id, int tier) {
        super(id, tier);
    }

    @Override
    public double getEnergyCost() {
        return Math.max(0.25, ArmorUtils.getModuleEnergyCost(getTier()) * 0.5);
    }

    @Override
    protected boolean consumesEnergyThisTick(ModuleContext context, LivingEntity entity) {
        return ArmorUtils.isMovingOnGround(entity);
    }

    @Override
    public Component getInfo() {
        return Component.translatable("module.gtceu.movement_speed.description",
                FormattingUtil.formatNumbers(getMaxAttributeAmount() * 100),
                FormattingUtil.formatNumbers(getEnergyCost()));
    }

    @Override
    public Holder<Attribute> getAttribute(ModuleContext moduleContext) {
        return Attributes.MOVEMENT_SPEED;
    }

    @Override
    public double getMaxAttributeAmount() {
        return getTier() / 8d;
    }

    @Override
    public AttributeModifier.Operation getModifierOperation() {
        return AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
    }
}
