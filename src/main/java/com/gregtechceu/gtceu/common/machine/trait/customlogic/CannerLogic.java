package com.gregtechceu.gtceu.common.machine.trait.customlogic;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.transfer.resource.FluidContainer;
import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import com.mojang.datafixers.util.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public enum CannerLogic implements GTRecipeType.ICustomRecipeLogic {

    INSTANCE;

    @Override
    public @Nullable GTRecipe createCustomRecipe(IRecipeCapabilityHolder holder) {
        var handlerLists = holder.getCapabilitiesForIO(IO.IN);
        if (handlerLists.isEmpty()) return null;
        List<RecipeHandlerList> distinct = new ArrayList<>();
        List<IRecipeHandler<?>> notDistinctItems = new ArrayList<>();
        List<IRecipeHandler<?>> notDistinctFluids = new ArrayList<>();

        for (var handlerList : handlerLists) {
            if (handlerList.isDistinct()) {
                distinct.add(handlerList);
            } else {
                notDistinctItems.addAll(handlerList.getCapability(ItemRecipeCapability.CAP));
                notDistinctFluids.addAll(handlerList.getCapability(FluidRecipeCapability.CAP));
            }
        }

        if (distinct.isEmpty() && notDistinctItems.isEmpty() && notDistinctFluids.isEmpty()) return null;

        List<ItemStack> itemStacks = new ArrayList<>();
        List<FluidStack> fluidStacks = new ArrayList<>();

        List<Pair<ItemStack, FluidContainer>> validItems = new ArrayList<>();
        List<FluidStack> validFluids = new ArrayList<>();

        for (var rhl : distinct) {
            itemStacks.clear();
            fluidStacks.clear();
            if (!collect(rhl, itemStacks, fluidStacks)) continue;

            for (var itemStack : itemStacks) {
                var single = itemStack.copyWithCount(1);
                var fluidHandler = FluidContainer.open(single);
                if (fluidHandler == null) continue;
                // Try to drain first
                var fluid = StackTransfer.drain(fluidHandler.handler(), Integer.MAX_VALUE, false);
                if (!fluid.isEmpty()) {
                    return GTRecipeTypes.CANNER_RECIPES
                            .recipeBuilder("drain_fluid")
                            .inputItems(single)
                            .outputItems(fluidHandler.result())
                            .outputFluids(fluid)
                            .duration(Math.max(16, fluid.getAmount() / 64))
                            .EUt(4)
                            .build();
                }

                for (var fluidStack : fluidStacks) {
                    var fluidCopy = fluidStack.copy();
                    var filled = StackTransfer.fill(fluidHandler.handler(), fluidCopy, false);
                    if (filled == 0) continue;
                    fluidCopy.setAmount(filled);
                    return GTRecipeTypes.CANNER_RECIPES
                            .recipeBuilder("fill_fluid")
                            .inputItems(single)
                            .inputFluids(fluidCopy)
                            .outputItems(fluidHandler.result())
                            .duration(Math.max(16, filled / 64))
                            .EUt(4)
                            .build();
                }
                validItems.add(Pair.of(single, fluidHandler));
            }
            validFluids.addAll(fluidStacks);
        }

        itemStacks.clear();
        fluidStacks.clear();
        collect(notDistinctItems, notDistinctFluids, itemStacks, fluidStacks);
        if (itemStacks.isEmpty() && validItems.isEmpty()) return null; // no items to fill/drain
        fluidStacks.addAll(validFluids);

        for (var itemStack : itemStacks) {
            var single = itemStack.copyWithCount(1);
            var fluidHandler = FluidContainer.open(single);
            if (fluidHandler == null) continue;
            // Try to drain first
            var fluid = StackTransfer.drain(fluidHandler.handler(), Integer.MAX_VALUE, false);
            if (!fluid.isEmpty()) {
                return GTRecipeTypes.CANNER_RECIPES
                        .recipeBuilder("drain_fluid")
                        .inputItems(single)
                        .outputItems(fluidHandler.result())
                        .outputFluids(fluid)
                        .duration(Math.max(16, fluid.getAmount() / 64))
                        .EUt(4)
                        .build();
            }

            for (var fluidStack : fluidStacks) {
                var fluidCopy = fluidStack.copy();
                var filled = StackTransfer.fill(fluidHandler.handler(), fluidCopy, false);
                if (filled == 0) continue;
                fluidCopy.setAmount(filled);
                return GTRecipeTypes.CANNER_RECIPES
                        .recipeBuilder("fill_fluid")
                        .inputItems(single)
                        .inputFluids(fluidCopy)
                        .outputItems(fluidHandler.result())
                        .duration(Math.max(16, filled / 64))
                        .EUt(4)
                        .build();
            }
        }

        if (fluidStacks.isEmpty()) return null;

        // Try filling containers from distinct handlers with fluids from indistinct handlers
        // We already tried draining them on L72
        for (var pair : validItems) {
            var stack = pair.getFirst();
            var single = stack.copyWithCount(1);
            var fluidHandler = pair.getSecond();

            for (var fluidStack : fluidStacks) {
                var fluidCopy = fluidStack.copy();
                var filled = StackTransfer.fill(fluidHandler.handler(), fluidCopy, false);
                if (filled == 0) continue;
                fluidCopy.setAmount(filled);
                return GTRecipeTypes.CANNER_RECIPES
                        .recipeBuilder("fill_fluid")
                        .inputItems(single)
                        .inputFluids(fluidCopy)
                        .outputItems(fluidHandler.result())
                        .duration(Math.max(16, filled / 64))
                        .EUt(4)
                        .build();
            }
        }

        return null;
    }

    private static boolean collect(RecipeHandlerList rhl, List<ItemStack> itemStacks, List<FluidStack> fluidStacks) {
        return collect(rhl.getCapability(ItemRecipeCapability.CAP),
                rhl.getCapability(FluidRecipeCapability.CAP),
                itemStacks, fluidStacks);
    }

    private static boolean collect(List<IRecipeHandler<?>> itemHandlers, List<IRecipeHandler<?>> fluidHandlers,
                                   List<ItemStack> itemStacks, List<FluidStack> fluidStacks) {
        for (var handler : itemHandlers) {
            for (var content : handler.getContents()) {
                if (content instanceof ItemStack stack && !stack.isEmpty()) {
                    itemStacks.add(stack);
                }
            }
        }

        for (var handler : fluidHandlers) {
            for (var content : handler.getContents()) {
                if (content instanceof FluidStack stack && !stack.isEmpty()) {
                    fluidStacks.add(stack);
                }
            }
        }

        return !(itemStacks.isEmpty() || fluidStacks.isEmpty());
    }
}
