package com.gregtechceu.gtceu.common.fluid.potion;

import com.gregtechceu.gtceu.api.fluids.GTFluid;
import com.gregtechceu.gtceu.api.fluids.GTFluidType;
import com.gregtechceu.gtceu.common.data.GTFluids;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

public class PotionFluid extends GTFluid {

    public PotionFluid(Properties properties) {
        super(com.gregtechceu.gtceu.api.fluids.FluidState.LIQUID, 0, properties
                .bucket(() -> Items.AIR)
                .block(() -> (LiquidBlock) Blocks.WATER));
        registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.@NotNull Builder<Fluid, FluidState> builder) {
        super.createFluidStateDefinition(builder);
        builder.add(LEVEL);
    }

    public static FluidStack of(int amount, @NotNull Holder<Potion> potion) {
        return of(amount, new PotionContents(potion));
    }

    public static FluidStack of(int amount, @NotNull PotionContents potion) {
        FluidStack fluidStack = new FluidStack(GTFluids.POTION.get().getSource(), amount);
        fluidStack.set(DataComponents.POTION_CONTENTS, potion);
        return fluidStack;
    }

    @Override
    public boolean isSource(@NotNull FluidState state) {
        return this == GTFluids.POTION.get().getSource();
    }

    @Override
    public int getAmount(@NotNull FluidState state) {
        return state.getValue(LEVEL);
    }

    public static class PotionFluidType extends GTFluidType {

        /**
         * Default constructor.
         *
         * @param properties the general properties of the fluid type
         */
        public PotionFluidType(Properties properties) {
            super(properties, GTMaterials.PotionSolution.value());
        }

        @Override
        public Component getDescription() {
            return GTMaterials.PotionSolution.value().getLocalizedName();
        }

        @Override
        public @NotNull Component getDescription(FluidStack stack) {
            return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                    .getName(Items.POTION.getDescriptionId() + ".effect.");
        }
    }
}
