package com.gregtechceu.gtceu.api.recipe.ingredient;

import com.gregtechceu.gtceu.api.transfer.resource.FluidContainer;
import com.gregtechceu.gtceu.data.recipe.GTIngredientTypes;
import com.gregtechceu.gtceu.utils.TagUtil;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import com.mojang.serialization.MapCodec;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.stream.Stream;

public class FluidContainerIngredient implements ICustomIngredient {

    // spotless:off
    public static final MapCodec<FluidContainerIngredient> CODEC = SizedFluidIngredient.CODEC.fieldOf("fluid")
            .xmap(FluidContainerIngredient::new, FluidContainerIngredient::getFluid);
    // spotless:on
    @Getter
    private final SizedFluidIngredient fluid;

    public FluidContainerIngredient(SizedFluidIngredient fluid) {
        this.fluid = fluid;
    }

    public FluidContainerIngredient(TagKey<Fluid> tag, int amount) {
        this(TagUtil.sizedFluidIngredient(tag, amount));
    }

    @NotNull
    @Override
    public Stream<Holder<Item>> items() {
        return this.fluid.ingredient().fluids().stream()
                .map(fluid -> fluid.value().getBucket())
                .filter(bucket -> bucket != Items.AIR)
                .map(BuiltInRegistries.ITEM::wrapAsHolder);
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return false;
        var container = FluidContainer.open(stack);
        return container != null && extractFrom(container.handler(), true);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull IngredientType<?> getType() {
        return GTIngredientTypes.FLUID_CONTAINER_INGREDIENT.get();
    }

    public ItemStack getExtractedStack(ItemStack input) {
        var container = FluidContainer.open(input);
        return container != null && extractFrom(container.handler(), false) ? container.result() : input;
    }

    public boolean extractFrom(ResourceHandler<FluidResource> handler, boolean simulate) {
        for (int tank = 0; tank < handler.size(); tank++) {
            if (!fluid.test(FluidUtil.getStack(handler, tank))) continue;
            try (var tx = Transaction.openRoot()) {
                int drained = handler.extract(handler.getResource(tank), fluid.amount(), tx);
                if (drained != fluid.amount()) continue;
                if (!simulate) tx.commit();
                return true;
            }
        }
        return false;
    }
}
