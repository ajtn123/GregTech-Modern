// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.capability.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableManaContainer;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.content.SerializerLong;

import java.math.BigDecimal;
import java.util.List;

/** Stored mana. External mod capabilities and unit conversion are the responsibility of addons. */
public final class ManaRecipeCapability extends RecipeCapability<Long> {

    public static final ManaRecipeCapability CAP = new ManaRecipeCapability();
    private static final BigDecimal MAX = BigDecimal.valueOf(Long.MAX_VALUE);

    private ManaRecipeCapability() {
        super(GTCEu.id("mana"), 0xFF33C8E8, false, 4, SerializerLong.INSTANCE);
    }

    @Override
    public Long copyInner(Long content) {
        return content;
    }

    @Override
    public Long copyWithModifier(Long content, ContentModifier modifier) {
        if (content < 0 || ContentModifier.IDENTITY.equals(modifier)) return content;
        // Keep integer amounts exact above 2^53. An unrepresentable cost must not become a smaller valid one.
        var scaled = BigDecimal.valueOf(content).multiply(BigDecimal.valueOf(modifier.multiplier()))
                .add(BigDecimal.valueOf(modifier.addition()));
        return scaled.compareTo(MAX) > 0 ? -1L : scaled.max(BigDecimal.ZERO).longValue();
    }

    @Override
    public List<NotifiableManaContainer> getCapabilityHandlers(MetaMachine machine) {
        return machine.getTraits(NotifiableManaContainer.class);
    }
}
