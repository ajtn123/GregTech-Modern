package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.api.item.component.IRecipeRemainder;
import com.gregtechceu.gtceu.api.transfer.resource.FluidContainer;
import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidType;

public class ItemFluidContainer implements IRecipeRemainder {

    @Override
    public ItemStack getRecipeRemained(ItemStack itemStack) {
        var container = FluidContainer.open(itemStack);
        if (container == null) return itemStack;
        var fluid = StackTransfer.drain(container.handler(), FluidType.BUCKET_VOLUME, false);
        return fluid.getAmount() == FluidType.BUCKET_VOLUME ? container.result() : ItemStack.EMPTY;
    }
}
