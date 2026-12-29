// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.integration.ae2.machine;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;

import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.crafting.pattern.AEProcessingPattern;
import com.google.common.math.LongMath;
import org.jetbrains.annotations.Nullable;

/** Check the concrete order the CPU dispatched, including expanded wildcard patterns. */
final class ProcessingOrder {

    private ProcessingOrder() {}

    // The encoded batch size and the machine's actual parallel count can differ. Reduce both
    // quantities before comparing to avoid overflowing on a large AE order.
    private record Ratio(long encoded, long machine) {

        static Ratio of(long encoded, long machine) {
            long divisor = LongMath.gcd(encoded, machine);
            return new Ratio(encoded / divisor, machine / divisor);
        }
    }

    /** Positive for payable copies, zero for a mismatch, negative for unrelated special patterns. */
    static int runs(@Nullable IPatternDetails order, GTRecipe recipe, MEPatternBufferPartMachine.InternalSlot slot) {
        if (!(order instanceof AEProcessingPattern pattern)) return -1;
        Ratio scale = null;
        // AE may omit coproducts, but every promised key must be a guaranteed return.
        for (var output : pattern.getOutputs()) {
            long amount = quantity(recipe, output.what(), true);
            if (amount <= 0 || output.amount() <= 0) return 0;
            var ratio = Ratio.of(output.amount(), amount);
            if (scale != null && !scale.equals(ratio)) return 0;
            scale = ratio;
        }
        int runs = -1;
        // AEProcessingPattern condenses equal keys and stores their count as the multiplier.
        for (var input : pattern.getInputs()) {
            var key = input.getPossibleInputs()[0].what();
            long amount = quantity(recipe, key, false);
            if (amount == 0) continue; // Retained selector or catalyst.
            if (amount < 0 || input.getMultiplier() <= 0 || !Ratio.of(input.getMultiplier(), amount).equals(scale)) {
                return 0;
            }
            // A catalyst or a separate bulk feed may come from shared slots. For an encoded key,
            // only the unspent quantities the CPU actually delivered count toward the next charge.
            long available = slot.queuedAmount(key) / amount;
            if (available == 0) return 0;
            runs = (int) Math.min(available, runs < 0 ? Integer.MAX_VALUE : runs);
        }
        return Math.max(0, runs);
    }

    /** Sum repeated rows for this exact key. A missing key is distinct from a retained input. */
    private static long quantity(GTRecipe recipe, AEKey key, boolean output) {
        var cap = key instanceof AEItemKey ? ItemRecipeCapability.CAP : FluidRecipeCapability.CAP;
        long total = -1;
        for (var entry : output ? recipe.getOutputContents(cap) : recipe.getInputContents(cap)) {
            boolean retained = !output && entry.chance() == 0;
            if (!retained && (entry.chance() != entry.maxChance() || RecipeHelper.isRanged(entry).left())) continue;
            long amount;
            if (key instanceof AEItemKey item && entry.content() instanceof SizedIngredient ingredient) {
                if (output) {
                    var items = SizedIngredientExtensions.getItems(ingredient);
                    if (items.length != 1 || !key.equals(AEItemKey.of(items[0]))) continue;
                } else if (!ingredient.ingredient().test(item.toStack())) continue;
                amount = ingredient.count();
            } else if (key instanceof AEFluidKey fluid && entry.content() instanceof SizedFluidIngredient ingredient) {
                if (output) {
                    var fluids = SizedIngredientExtensions.getFluids(ingredient);
                    if (fluids.length != 1 || !key.equals(AEFluidKey.of(fluids[0]))) continue;
                } else if (!ingredient.ingredient().test(fluid.toStack(1))) continue;
                amount = ingredient.amount();
            } else continue;

            total = Math.max(0, total) + (retained ? 0 : amount);
        }
        return total;
    }
}
