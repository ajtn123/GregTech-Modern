package com.gregtechceu.gtceu.common.module;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.api.item.module.TieredItemModule;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

/**
 * Adds damage to the wearer's bare-handed melee hits, paying energy for each hit. From the GTO edition's armour
 * (b4d2cb0b6), where grade II, III and IV chestplates add 10, 15 and 20. Here the bonus is 2.5 per tier, which gives
 * the same values at EV, LuV and UV; GTO's energy cost is rescaled to GT's modules.
 */
public class MechanicalAssistModule extends TieredItemModule {

    public MechanicalAssistModule(Identifier id, int tier) {
        super(id, tier);
    }

    public float getBonusDamage() {
        return 2.5F * getTier();
    }

    /** One second of a full-strength module of this tier per hit. */
    public double getEnergyCost() {
        return ArmorUtils.getModuleEnergyCost(getTier()) * 20;
    }

    @Override
    public Component getInfo() {
        return Component.translatable(getDescriptionLanguageKey(), formatNumbers(getBonusDamage()),
                formatNumbers(getEnergyCost()));
    }

    /**
     * The damage a bare-handed melee hit gains from the attacker's mechanical assist modules, paying for it.
     *
     * @return the hit's new damage
     */
    public static float applyToHit(LivingEntity target, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof Player attacker) || source.getDirectEntity() != attacker ||
                target == attacker || !attacker.getMainHandItem().isEmpty()) {
            return damage;
        }
        for (var stack : ArmorUtils.getArmorStacks(attacker)) {
            var modular = GTCapabilityHelper.getModularItem(stack);
            if (modular == null) continue;
            for (ModuleContext context : modular.getAllModuleInstances()) {
                if (context.getModule() instanceof MechanicalAssistModule assist && assist.isEnabled(context) &&
                        ArmorUtils.useModuleEnergy(stack, ArmorUtils.toModuleEnergyCredits(assist.getEnergyCost()),
                                false)) {
                    damage += assist.getBonusDamage();
                }
            }
        }
        return damage;
    }
}
