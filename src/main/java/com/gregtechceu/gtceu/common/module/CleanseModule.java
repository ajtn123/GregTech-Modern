package com.gregtechceu.gtceu.common.module;

import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.module.ItemModule;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * Clears harmful effects from the wearer every two seconds, paying energy for each effect level. From the GTO
 * edition's armour (b4d2cb0b6), where every graded helmet does this; GTO's energy cost is rescaled to GT's modules.
 */
public class CleanseModule extends ItemModule {

    public static final int INTERVAL = 40;
    public static final long ENERGY_PER_LEVEL = 8192;

    public CleanseModule(Identifier id) {
        super(id);
    }

    @Override
    public Component getInfo() {
        return Component.translatable(getDescriptionLanguageKey(), FormattingUtil.formatNumbers(ENERGY_PER_LEVEL));
    }

    @Override
    public void onArmorTick(ModuleContext moduleContext, LivingEntity entity) {
        if (!isEnabled(moduleContext) || entity.level().isClientSide() || entity.tickCount % INTERVAL != 0) return;
        cleanse(moduleContext, entity);
    }

    /** Removes each harmful effect the armour can pay for. */
    public static void cleanse(ModuleContext moduleContext, LivingEntity entity) {
        for (MobEffectInstance effect : List.copyOf(entity.getActiveEffects())) {
            if (effect.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) continue;
            long cost = ENERGY_PER_LEVEL * (effect.getAmplifier() + 1);
            if (ArmorUtils.useModuleEnergy(moduleContext.getAppliedTo(), ArmorUtils.toModuleEnergyCredits(cost),
                    false)) {
                entity.removeEffect(effect.getEffect());
            }
        }
    }
}
