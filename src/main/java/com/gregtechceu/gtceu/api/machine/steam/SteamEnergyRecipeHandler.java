package com.gregtechceu.gtceu.api.machine.steam;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.utils.GTMath;
import com.gregtechceu.gtceu.utils.TagUtil;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SteamEnergyRecipeHandler implements IRecipeHandler<EnergyStack> {

    @Getter
    private final NotifiableFluidTank steamTank;
    private final double conversionRate; // mB steam per EU
    @Nullable
    private final Fluid steam; // null for anything tagged as steam

    public SteamEnergyRecipeHandler(NotifiableFluidTank steamTank, double conversionRate) {
        this(steamTank, conversionRate, null);
    }

    /** @param steam the one fluid to run on, or null for anything tagged as steam */
    public SteamEnergyRecipeHandler(NotifiableFluidTank steamTank, double conversionRate, @Nullable Fluid steam) {
        this.steamTank = steamTank;
        this.conversionRate = conversionRate;
        this.steam = steam;
    }

    @Override
    public List<EnergyStack> handleRecipeInner(IO io, GTRecipe recipe, List<EnergyStack> left,
                                               boolean simulate) {
        for (var it = left.listIterator(); it.hasNext();) {
            EnergyStack stack = it.next();
            if (stack.isEmpty()) {
                it.remove();
                continue;
            }

            long totalEU = stack.getTotalEU();
            int totalSteam = GTMath.saturatedCast((long) Math.ceil(totalEU * conversionRate));
            if (totalSteam > 0) {
                List<SizedFluidIngredient> list = new ArrayList<>();
                list.add(steamIngredient(io, totalSteam));
                List<SizedFluidIngredient> leftSteam = steamTank.handleRecipeInner(io, recipe, list, simulate);
                if (leftSteam.isEmpty()) {
                    it.remove();
                } else {
                    totalEU = (long) (leftSteam.get(0).amount() / conversionRate);
                    it.set(new EnergyStack(totalEU));
                }
            }
        }
        return left;
    }

    private SizedFluidIngredient steamIngredient(IO io, int amount) {
        if (steam != null) return SizedIngredientExtensions.sizedOf(new FluidStack(steam, amount));
        return io == IO.IN ? TagUtil.sizedFluidIngredient(GTMaterials.Steam.getFluidTag(), amount) :
                SizedIngredientExtensions.sizedOf(GTMaterials.Steam.getFluid(amount));
    }

    @Override
    public List<Object> getContents() {
        List<FluidStack> tankContents = new ArrayList<>();
        for (int i = 0; i < steamTank.getTanks(); ++i) {
            FluidStack stack = steamTank.getFluidInTank(i);
            if (!stack.isEmpty()) {
                tankContents.add(stack);
            }
        }
        long sum = tankContents.stream().mapToLong(FluidStack::getAmount).sum();
        long realSum = (long) Math.ceil(sum * conversionRate);
        return List.of(realSum);
    }

    @Override
    public double getTotalContentAmount() {
        List<FluidStack> tankContents = new ArrayList<>();
        for (int i = 0; i < steamTank.getTanks(); ++i) {
            FluidStack stack = steamTank.getFluidInTank(i);
            if (!stack.isEmpty()) {
                tankContents.add(stack);
            }
        }
        long sum = tankContents.stream().mapToLong(FluidStack::getAmount).sum();
        return (long) Math.ceil(sum * conversionRate);
    }

    @Override
    public RecipeCapability<EnergyStack> getCapability() {
        return EURecipeCapability.CAP;
    }

    public long getCapacity() {
        return steamTank.getTankCapacity(0);
    }

    public long getStored() {
        FluidStack stack = steamTank.getFluidInTank(0);
        if (stack != FluidStack.EMPTY) {
            return stack.getAmount();
        }
        return 0;
    }
}
