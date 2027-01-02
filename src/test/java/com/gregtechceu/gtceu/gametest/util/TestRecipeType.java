// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.gametest.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Locale;

/** Each test suite stages its own recipes. Only the test mod registers these types. */
public enum TestRecipeType {
    ADJACENT_FLUID_CONDITIONS_TESTS(GTRecipeTypes.ROCK_BREAKER_RECIPES),
    ADVANCED_MACHINE_CONTROLLER_POWER_TEST(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    ASSLINE_TESTS(GTRecipeTypes.ASSEMBLY_LINE_RECIPES),
    BENCHMARK_LCR(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    INPUT_SEPARATION_LOGIC_LCR_TESTS(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    MAINTENANCE_RESTART_TEST(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    MANA_RECIPE_TEST(GTRecipeTypes.CHEMICAL_RECIPES),
    MULTIPLE_ENERGY_HATCH_LCR_TESTS(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    OVERCLOCK_LOGIC_CR_TESTS(GTRecipeTypes.CHEMICAL_RECIPES),
    OVERCLOCK_LOGIC_LCR_TESTS(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    PATTERN_BUFFER_TESTS(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    RANGED_FLUID_INGREDIENT_CENTRIFUGE_TESTS(GTRecipeTypes.CENTRIFUGE_RECIPES),
    RANGED_FLUID_INGREDIENT_CR_TESTS(GTRecipeTypes.CHEMICAL_RECIPES),
    RANGED_FLUID_INGREDIENT_LCR_TESTS(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    RANGED_INGREDIENT_CENTRIFUGE_TESTS(GTRecipeTypes.CENTRIFUGE_RECIPES),
    RANGED_INGREDIENT_CR_TESTS(GTRecipeTypes.CHEMICAL_RECIPES),
    RANGED_INGREDIENT_LCR_TESTS(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    RECIPE_HANDLING_TEST(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    RECIPE_LOCK_TEST(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    RECIPE_LOGIC_TEST_CR(GTRecipeTypes.CHEMICAL_RECIPES),
    RECIPE_LOGIC_TEST_LCR(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    RECIPE_LOOKUP(2, 2, 2, 2),
    RESEARCH_COMPUTATION_TESTS(GTRecipeTypes.RESEARCH_STATION_RECIPES),
    SPOILAGE_LCR_TESTS(GTRecipeTypes.LARGE_CHEMICAL_RECIPES),
    STRESS_TESTS(3, 3, 3, 3);

    private final ResourceKey<RecipeType<?>> key = ResourceKey.create(Registries.RECIPE_TYPE,
            GTCEu.id(name().toLowerCase(Locale.ROOT)));
    private final GTRecipeType.Properties properties = new GTRecipeType.Properties(GTRecipeTypes.ELECTRIC,
            RecipeType.SMELTING);

    TestRecipeType(GTRecipeTypeEntry source) {
        this(source.getMaxInputs(ItemRecipeCapability.CAP), source.getMaxOutputs(ItemRecipeCapability.CAP),
                source.getMaxInputs(FluidRecipeCapability.CAP), source.getMaxOutputs(FluidRecipeCapability.CAP));
    }

    TestRecipeType(int itemInputs, int itemOutputs, int fluidInputs, int fluidOutputs) {
        properties.maxInputs().put(EURecipeCapability.CAP, 1);
        properties.maxInputs().put(ItemRecipeCapability.CAP, itemInputs);
        properties.maxInputs().put(FluidRecipeCapability.CAP, fluidInputs);
        properties.maxOutputs().put(ItemRecipeCapability.CAP, itemOutputs);
        properties.maxOutputs().put(FluidRecipeCapability.CAP, fluidOutputs);
    }

    // Keep these types out of standalone runs that include only the GameTest framework.
    // The subscriber can load before GT binds its machine types at LOW. Only initialize the enum afterwards.
    @EventBusSubscriber(modid = GTCEu.MOD_ID)
    public static final class Registration {

        private Registration() {}

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void registerRecipeTypes(RegisterEvent event) {
            event.register(Registries.RECIPE_TYPE, TestRecipeType::register);
        }
    }

    private static void register(RegisterEvent.RegisterHelper<RecipeType<?>> helper) {
        for (var type : values()) {
            // GTRecipeType also registers its default category and serializer while registries are open.
            var id = type.key.identifier();
            helper.register(id, new GTRecipeType(id, type.properties));
        }
    }

    public GTRecipeType get() {
        return (GTRecipeType) BuiltInRegistries.RECIPE_TYPE.getValueOrThrow(key);
    }
}
