package com.gregtechceu.gtceu.common.module;

import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.module.ItemModule;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/**
 * Heals the wearer 1 health every 4/3 seconds while hurt, paying energy for each point. From the GTO edition's
 * armour (b4d2cb0b6), where grade III and IV chestplates do this; GTO's energy cost is rescaled to GT's modules.
 */
public class RegenerationModule extends ItemModule {

    public static final long ENERGY_PER_HEALTH = 4096;

    public RegenerationModule(Identifier id) {
        super(id);
    }

    @Override
    public Component getInfo() {
        return Component.translatable(getDescriptionLanguageKey(), FormattingUtil.formatNumbers(ENERGY_PER_HEALTH));
    }

    /** Three heals every 80 ticks, 26 or 27 ticks apart. */
    public static boolean isHealTick(int tickCount) {
        int phase = tickCount % 80;
        return phase == 0 || phase == 27 || phase == 53;
    }

    @Override
    public void onArmorTick(ModuleContext moduleContext, LivingEntity entity) {
        if (!isEnabled(moduleContext) || entity.level().isClientSide() || !entity.isAlive() ||
                entity.getHealth() >= entity.getMaxHealth() || !isHealTick(entity.tickCount)) {
            return;
        }
        if (ArmorUtils.useModuleEnergy(moduleContext.getAppliedTo(),
                ArmorUtils.toModuleEnergyCredits(ENERGY_PER_HEALTH), false)) {
            entity.heal(1.0F);
        }
    }
}
