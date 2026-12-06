package com.gregtechceu.gtceu.api.recipe.ingredient;

import com.gregtechceu.gtceu.data.recipe.GTIngredientTypes;

import net.minecraft.core.Holder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredientType;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

/**
 * A fluid ingredient that matches nothing. NeoForge 26.1 removed {@code FluidIngredient.empty()} and no longer allows
 * a fluid ingredient without fluids, but GT recipe contents still use an empty sentinel.
 */
public final class EmptyFluidIngredient extends FluidIngredient {

    public static final EmptyFluidIngredient INSTANCE = new EmptyFluidIngredient();
    public static final MapCodec<EmptyFluidIngredient> CODEC = MapCodec.unit(INSTANCE);

    private EmptyFluidIngredient() {}

    @Override
    public boolean test(@NotNull FluidStack fluidStack) {
        return false;
    }

    @Override
    protected @NotNull Stream<Holder<Fluid>> generateFluids() {
        return Stream.empty();
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public @NotNull FluidIngredientType<?> getType() {
        return GTIngredientTypes.EMPTY_FLUID_INGREDIENT.get();
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public boolean equals(Object obj) {
        return obj == this;
    }
}
