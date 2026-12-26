// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.common.machine.trait.miner;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.server.level.ServerLevel;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BiConsumer;

/** Optional pack-owned work planner for the physical miners and deep ore drills. */
public final class MiningDriver {

    private static volatile @Nullable BiConsumer<RecipeLogic, ServerLevel> driver;
    private static String prompt;

    private MiningDriver() {}

    public static void install(BiConsumer<RecipeLogic, ServerLevel> planner, String translationKey) {
        if (driver != null) throw new IllegalStateException("A mining planner is already installed");
        prompt = Objects.requireNonNull(translationKey);
        driver = Objects.requireNonNull(planner);
    }

    public static String prompt() {
        return prompt;
    }

    public static boolean installed() {
        return driver != null;
    }

    public static boolean tick(RecipeLogic logic) {
        if (driver == null) return false;
        if (!logic.isWorkingEnabled()) {
            logic.setStatus(RecipeLogic.Status.SUSPEND);
        } else if (logic.getRLMachine().isRecipeLogicAvailable() &&
                logic.getMachine().getLevel() instanceof ServerLevel level) {
            driver.accept(logic, level);
        }
        return true;
    }
}
