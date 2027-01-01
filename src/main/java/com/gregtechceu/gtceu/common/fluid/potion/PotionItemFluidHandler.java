package com.gregtechceu.gtceu.common.fluid.potion;

import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

/** Both sides of the one-bottle exchange use the same item access and participate in its transaction. */
public final class PotionItemFluidHandler extends ItemAccessResourceHandler<FluidResource> {

    public PotionItemFluidHandler(ItemAccess access) {
        super(access, 1);
    }

    @Override
    protected FluidResource getResourceFrom(ItemResource bottle, int index) {
        if (bottle.isEmpty() || bottle.is(Items.GLASS_BOTTLE)) return FluidResource.EMPTY;
        return FluidResource.of(PotionFluidHelper.getFluidFromPotionItem(bottle.toStack(), PotionFluidHelper.BOTTLE_AMOUNT));
    }

    @Override
    protected int getAmountFrom(ItemResource bottle, int index) {
        return getResourceFrom(bottle, index).isEmpty() ? 0 : PotionFluidHelper.BOTTLE_AMOUNT;
    }

    @Override
    protected int getCapacity(int index, FluidResource fluid) {
        return PotionFluidHelper.BOTTLE_AMOUNT;
    }

    @Override
    public boolean isValid(int index, FluidResource fluid) {
        return fluid.isEmpty() || fluid.toStack(1).is(CustomTags.POTION_FLUIDS);
    }

    @Override
    protected ItemResource update(ItemResource bottle, int index, FluidResource fluid, int amount) {
        if (amount == 0) return ItemResource.of(Items.GLASS_BOTTLE);
        if (amount != PotionFluidHelper.BOTTLE_AMOUNT || !bottle.is(Items.GLASS_BOTTLE)) return ItemResource.EMPTY;
        return ItemResource.of(Items.POTION).with(DataComponents.POTION_CONTENTS,
                fluid.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
    }
}
