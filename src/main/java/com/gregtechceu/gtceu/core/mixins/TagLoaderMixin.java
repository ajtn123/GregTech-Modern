package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.core.IGTTagLoader;
import com.gregtechceu.gtceu.core.MixinHelpers;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(value = TagLoader.class, priority = 500)
public class TagLoaderMixin implements IGTTagLoader {

    @Nullable
    @Unique
    private Registry<?> gtceu$storedRegistry;

    @Inject(method = "load", at = @At(value = "RETURN"))
    public void gtceu$load(ResourceManager resourceManager,
                           CallbackInfoReturnable<Map<Identifier, List<TagLoader.EntryWithSource>>> cir) {
        if (gtceu$storedRegistry == null) return;
        MixinHelpers.generateGTDynamicTags(cir.getReturnValue(), gtceu$storedRegistry);
    }

    // TagManager is gone in 26.1; registries' tags are loaded by loadPendingTags, which knows the registry
    @ModifyExpressionValue(method = "loadPendingTags",
                           at = @At(value = "NEW", target = "net/minecraft/tags/TagLoader"))
    private static <T> TagLoader<Holder<T>> gtceu$saveTagLoaderRegistry(TagLoader<Holder<T>> loader,
                                                                        ResourceManager manager, Registry<T> registry) {
        ((IGTTagLoader) loader).gtceu$setRegistry(registry);
        return loader;
    }

    @Override
    public void gtceu$setRegistry(Registry<?> registry) {
        this.gtceu$storedRegistry = registry;
    }
}
