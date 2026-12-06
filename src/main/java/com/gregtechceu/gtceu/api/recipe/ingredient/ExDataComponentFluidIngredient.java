package com.gregtechceu.gtceu.api.recipe.ingredient;

import com.gregtechceu.gtceu.data.recipe.GTIngredientTypes;
import com.gregtechceu.gtceu.utils.TagUtil;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredientType;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Fluid counterpart of {@link ExDataComponentIngredient}: like NeoForge's {@code DataComponentFluidIngredient}, but
 * the fluid set is only read when the ingredient is tested, so it can be built from a tag that is not loaded yet.
 */
public class ExDataComponentFluidIngredient extends FluidIngredient {

    // spotless:off
    public static final MapCodec<ExDataComponentFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            HolderSetCodec.create(Registries.FLUID, BuiltInRegistries.FLUID.holderByNameCodec(), false).fieldOf("fluids").forGetter(ExDataComponentFluidIngredient::fluidSet),
            DataComponentExactPredicate.CODEC.fieldOf("components").forGetter(ExDataComponentFluidIngredient::components),
            Codec.BOOL.optionalFieldOf("strict", false).forGetter(ExDataComponentFluidIngredient::isStrict)
    ).apply(builder, ExDataComponentFluidIngredient::new));
    // spotless:on

    private final HolderSet<Fluid> fluids;
    private final DataComponentExactPredicate components;
    private final boolean strict;
    private final @NotNull List<FluidStack> stacks = new ArrayList<>();

    public ExDataComponentFluidIngredient(HolderSet<Fluid> fluids, DataComponentExactPredicate components,
                                          boolean strict) {
        this.fluids = fluids;
        this.components = components;
        this.strict = strict;
        fluids.addInvalidationListener(this.stacks::clear);
    }

    private List<FluidStack> regenerateStacksIfEmpty() {
        if (this.stacks.isEmpty()) {
            this.fluids.stream()
                    .map(i -> new FluidStack(i, FluidType.BUCKET_VOLUME, components.asPatch()))
                    .forEach(this.stacks::add);
        }
        return this.stacks;
    }

    @Override
    public boolean test(@NotNull FluidStack stack) {
        if (this.strict) {
            for (FluidStack stack2 : this.regenerateStacksIfEmpty()) {
                if (FluidStack.isSameFluidSameComponents(stack, stack2)) return true;
            }
            return false;
        } else {
            return this.fluids.contains(stack.typeHolder()) && this.components.test(stack);
        }
    }

    @Override
    protected @NotNull Stream<Holder<Fluid>> generateFluids() {
        return this.fluids.stream();
    }

    /**
     * @return one bucket of each matching fluid, with the components applied
     */
    public @NotNull Stream<FluidStack> generateStacks() {
        return this.regenerateStacksIfEmpty().stream();
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull FluidIngredientType<?> getType() {
        return GTIngredientTypes.DATA_COMPONENT_FLUID_INGREDIENT.get();
    }

    public HolderSet<Fluid> fluidSet() {
        return fluids;
    }

    public DataComponentExactPredicate components() {
        return components;
    }

    public boolean isStrict() {
        return strict;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fluids, components, strict);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ExDataComponentFluidIngredient other)) return false;
        return other.fluids.equals(this.fluids) && other.components.equals(this.components) &&
                other.strict == this.strict;
    }

    /**
     * Creates a new ingredient matching any fluid from the list, containing the given components
     */
    public static @NotNull FluidIngredient of(boolean strict, DataComponentMap map, TagKey<Fluid> tag) {
        return of(strict, map, TagUtil.holderSet(BuiltInRegistries.FLUID, tag));
    }

    /**
     * Creates a new ingredient matching any fluid from the list, containing the given components
     */
    public static @NotNull FluidIngredient of(boolean strict, DataComponentMap map, HolderSet<Fluid> fluids) {
        return of(strict, DataComponentExactPredicate.allOf(map), fluids);
    }

    /**
     * Creates a new ingredient matching any fluid from the list, containing the given components
     */
    public static @NotNull FluidIngredient of(boolean strict, DataComponentExactPredicate predicate,
                                              HolderSet<Fluid> fluids) {
        return new ExDataComponentFluidIngredient(fluids, predicate, strict);
    }
}
