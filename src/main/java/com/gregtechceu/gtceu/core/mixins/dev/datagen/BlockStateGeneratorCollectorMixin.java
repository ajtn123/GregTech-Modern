package com.gregtechceu.gtceu.core.mixins.dev.datagen;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.data.model.VanillaGeneratedBlocks;

import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records the GT blocks whose blockstates Registrate's model provider writes with vanilla's generators, so their
 * block items keep vanilla's default client item. See {@link ModelProviderMixin}.
 */
@Mixin(targets = "net.minecraft.client.data.models.ModelProvider$BlockStateGeneratorCollector")
public abstract class BlockStateGeneratorCollectorMixin {

    @Inject(method = "accept(Lnet/minecraft/client/data/models/blockstates/BlockModelDefinitionGenerator;)V",
            at = @At("HEAD"))
    private void gtceu$record(BlockModelDefinitionGenerator generator, CallbackInfo ci) {
        Block block = generator.block();
        if (GTCEu.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace())) {
            VanillaGeneratedBlocks.BLOCKS.add(block);
        }
    }
}
