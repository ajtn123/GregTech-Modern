package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.api.item.IGTTool;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.1 reads anvil repair materials from the repairable component only; GT tools decide by their material, as their
 * {@code isValidRepairItem} override did before 26.1.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Shadow
    public abstract Item getItem();

    @Inject(method = "isValidRepairItem", at = @At("HEAD"), cancellable = true)
    private void gtceu$repairGTTool(ItemStack repairItem, CallbackInfoReturnable<Boolean> cir) {
        if (getItem() instanceof IGTTool tool) {
            cir.setReturnValue(tool.definition$isValidRepairItem((ItemStack) (Object) this, repairItem));
        }
    }
}
