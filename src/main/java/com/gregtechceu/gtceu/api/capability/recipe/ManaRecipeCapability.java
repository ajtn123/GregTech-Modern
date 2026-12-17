// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.capability.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableManaContainer;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeRunner;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.content.SerializerLong;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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

    public static boolean hasTickMana(GTRecipe recipe) {
        return !recipe.getTickInputContents(CAP).isEmpty() || !recipe.getTickOutputContents(CAP).isEmpty();
    }

    @Override
    public int getMaxParallelByInput(IRecipeCapabilityHolder holder, GTRecipe recipe, int limit, boolean tick) {
        return limitParallel(holder, recipe, IO.IN, limit, tick);
    }

    @Override
    public int limitMaxParallelByOutput(IRecipeCapabilityHolder holder, GTRecipe recipe, int limit, boolean tick) {
        return limitParallel(holder, recipe, IO.OUT, limit, tick);
    }

    private int limitParallel(IRecipeCapabilityHolder holder, GTRecipe recipe, IO io, int limit, boolean tick) {
        var contents = (io == IO.IN ? (tick ? recipe.tickInputs : recipe.inputs) :
                (tick ? recipe.tickOutputs : recipe.outputs)).get(this);
        if (contents == null || contents.isEmpty()) return limit;
        // Follow the same handler grouping and chance rules as recipe matching. Never debit simulated transfers.
        int low = 0;
        int high = limit;
        while (low < high) {
            int probe = low + (int) (((long) high - low + 1) / 2);
            var modifier = ContentModifier.multiplier(probe);
            var scaled = contents.stream().map(content -> content.copy(this, modifier)).toList();
            var runner = new RecipeRunner(recipe, io, tick, holder, Map.of(), true);
            if (runner.handle(Map.of(this, scaled)).isSuccess()) low = probe;
            else high = probe - 1;
        }
        return low;
    }

    @Override
    public List<NotifiableManaContainer> getCapabilityHandlers(MetaMachine machine) {
        return machine.getTraits(NotifiableManaContainer.class);
    }
}
