package com.gregtechceu.gtceu.api.recipe.ingredient;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.CompoundFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.stream.Stream;

public class SizedIngredientExtensions {

    // Minecraft 26.1 and NeoForge 26.1 removed these ingredient conveniences. They are provided here so that classes
    // using @ExtensionMethod(SizedIngredientExtensions.class) keep their call sites.

    private static @Nullable ContextMap displayContext;

    /**
     * A display context backed by the built-in registries, for resolving ingredient displays outside a level.
     */
    public static ContextMap displayContext() {
        if (displayContext == null) {
            displayContext = new ContextMap.Builder()
                    .withParameter(SlotDisplayContext.REGISTRIES,
                            RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY))
                    .create(SlotDisplayContext.CONTEXT);
        }
        return displayContext;
    }

    /**
     * @return the stacks this ingredient displays, with components (circuits, data components) applied
     */
    public static ItemStack[] getItems(Ingredient self) {
        return self.display().resolveForStacks(displayContext()).toArray(ItemStack[]::new);
    }

    /**
     * @return the stacks this ingredient displays, each with this ingredient's count
     */
    public static ItemStack[] getItems(SizedIngredient self) {
        ItemStack[] stacks = getItems(self.ingredient());
        for (int i = 0; i < stacks.length; i++) {
            stacks[i] = stacks[i].copyWithCount(self.count());
        }
        return stacks;
    }

    /** Matching items for recipe logic, independent of the stacks used for display. */
    public static Stream<Holder<Item>> itemHolders(Ingredient ingredient) {
        var custom = ingredient.getCustomIngredient();
        return custom != null ? custom.items() : ingredient.getValues().stream();
    }

    public static boolean hasNoItems(Ingredient self) {
        return self.isEmpty();
    }

    /**
     * @return one bucket of each fluid this ingredient matches, with data components applied
     */
    public static FluidStack[] getStacks(FluidIngredient self) {
        if (self instanceof ExDataComponentFluidIngredient components) {
            return components.generateStacks().toArray(FluidStack[]::new);
        }
        if (self instanceof DataComponentFluidIngredient components) {
            return components.fluidSet().stream()
                    .map(fluid -> new FluidStack(fluid, FluidType.BUCKET_VOLUME, components.components().asPatch()))
                    .toArray(FluidStack[]::new);
        }
        if (self instanceof CompoundFluidIngredient compound) {
            return compound.children().stream()
                    .flatMap(child -> Arrays.stream(getStacks(child)))
                    .toArray(FluidStack[]::new);
        }
        return self.fluids().stream()
                .map(fluid -> new FluidStack(fluid, FluidType.BUCKET_VOLUME))
                .toArray(FluidStack[]::new);
    }

    /**
     * @return the fluids this ingredient matches, each with this ingredient's amount
     */
    public static FluidStack[] getFluids(SizedFluidIngredient self) {
        FluidStack[] stacks = getStacks(self.ingredient());
        for (int i = 0; i < stacks.length; i++) {
            stacks[i] = stacks[i].copyWithAmount(self.amount());
        }
        return stacks;
    }

    public static boolean hasNoFluids(FluidIngredient self) {
        return self.fluids().isEmpty();
    }

    public static boolean hasNoFluids(SizedFluidIngredient self) {
        return hasNoFluids(self.ingredient());
    }

    /**
     * NeoForge 26.1 removed {@code SizedFluidIngredient.of(FluidStack)}; like it, this matches the fluid only.
     */
    public static SizedFluidIngredient sizedOf(FluidStack stack) {
        return new SizedFluidIngredient(FluidIngredient.of(stack.getFluid()), stack.getAmount());
    }

    /**
     * Minecraft 26.1 removed {@code Ingredient.of(ItemStack)}; like it, this matches the item only.
     */
    public static Ingredient ingredientOf(ItemStack stack) {
        return Ingredient.of(stack.getItem());
    }

    public static SizedFluidIngredient shrink(SizedFluidIngredient self, int amount) {
        return new SizedFluidIngredient(self.ingredient(), self.amount() - amount);
    }

    public static SizedFluidIngredient copy(SizedFluidIngredient self) {
        FluidIngredient ingredient = self.ingredient();
        if (ingredient instanceof IntProviderFluidIngredient intProv) {
            ingredient = intProv.copy();
        }
        return new SizedFluidIngredient(ingredient, self.amount());
    }

    public static SizedFluidIngredient copyWithAmount(SizedFluidIngredient self, int amount) {
        return new SizedFluidIngredient(self.ingredient(), amount);
    }

    public static @Nullable ICustomIngredient getContainedCustom(SizedIngredient self) {
        return self.ingredient().getCustomIngredient();
    }

    public static SizedIngredient shrink(SizedIngredient self, int count) {
        return new SizedIngredient(self.ingredient(), self.count() - count);
    }

    public static SizedIngredient copy(SizedIngredient self) {
        if (getContainedCustom(self) instanceof IntCircuitIngredient) {
            return new SizedIngredient(self.ingredient(), self.count());
        } else if (getContainedCustom(self) instanceof IntProviderIngredient intProviderIngredient) {
            return new SizedIngredient(copyIntProvider(intProviderIngredient), self.count());
        }
        return new SizedIngredient(self.ingredient(), self.count());
    }

    public static SizedIngredient copyWithCount(SizedIngredient self, int count) {
        if (self.ingredient().getCustomIngredient() instanceof IntCircuitIngredient) {
            return new SizedIngredient(self.ingredient(), count);
        } else if (self.ingredient().getCustomIngredient() instanceof IntProviderIngredient intProviderIngredient) {
            return new SizedIngredient(copyIntProvider(intProviderIngredient), count);
        }
        return new SizedIngredient(self.ingredient(), count);
    }

    private static Ingredient copyIntProvider(IntProviderIngredient toCopy) {
        var copied = new IntProviderIngredient(toCopy.inner, toCopy.countProvider);
        copied.sampledCount = toCopy.sampledCount;
        return copied.toVanilla();
    }
}
