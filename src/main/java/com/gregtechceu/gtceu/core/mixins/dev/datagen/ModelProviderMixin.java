package com.gregtechceu.gtceu.core.mixins.dev.datagen;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.data.model.VanillaGeneratedBlocks;

import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.providers.generators.RegistrateModelProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

/**
 * GT writes its blockstates, models and client items with {@link
 * com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider}, so Registrate's model provider for GT
 * must not require a definition for every GT block and item. The block items of blocks it does make blockstates for,
 * with vanilla's generators, still get vanilla's default client item, which renders the block's model.
 */
@Mixin(ModelProvider.class)
public abstract class ModelProviderMixin {

    @Shadow
    @Final
    public String modId;

    @Inject(method = "getKnownBlocks", at = @At("HEAD"), cancellable = true)
    private void gtceu$noKnownBlocks(CallbackInfoReturnable<Stream<? extends Holder<Block>>> cir) {
        if (gtceu$isGTRegistrateProvider()) cir.setReturnValue(Stream.empty());
    }

    @Inject(method = "getKnownItems", at = @At("HEAD"), cancellable = true)
    private void gtceu$noKnownItems(CallbackInfoReturnable<Stream<? extends Holder<Item>>> cir) {
        if (gtceu$isGTRegistrateProvider()) {
            // read after the models are registered, when the blocks given blockstates are known
            cir.setReturnValue(VanillaGeneratedBlocks.BLOCKS.stream()
                    .map(Block::asItem)
                    .filter(item -> item instanceof BlockItem)
                    .map(BuiltInRegistries.ITEM::wrapAsHolder));
        }
    }

    @Unique
    private boolean gtceu$isGTRegistrateProvider() {
        return (Object) this instanceof RegistrateModelProvider && GTCEu.MOD_ID.equals(modId);
    }
}
