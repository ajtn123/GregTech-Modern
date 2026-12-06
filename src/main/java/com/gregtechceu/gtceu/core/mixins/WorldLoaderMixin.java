package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.core.MixinHelpers;

import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.WorldLoader;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// priority=1500 so this is after KubeJS has captured the registry access
@Mixin(value = WorldLoader.class, priority = 1500)
public class WorldLoaderMixin {

    // 26.1 loads the server resources in a lambda of WorldLoader#load, hence the wildcard
    @ModifyArg(method = "*",
               at = @At(value = "INVOKE",
                        target = "Lnet/minecraft/server/ReloadableServerResources;loadResources(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/core/LayeredRegistryAccess;Ljava/util/List;Lnet/minecraft/world/flag/FeatureFlagSet;Lnet/minecraft/commands/Commands$CommandSelection;Lnet/minecraft/server/permissions/PermissionSet;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"),
               index = 1)
    private static LayeredRegistryAccess<RegistryLayer> gtceu$postKJSVeinEvents(LayeredRegistryAccess<RegistryLayer> layered) {
        MixinHelpers.postKJSVeinEvents(layered.compositeAccess());
        return layered;
    }
}
