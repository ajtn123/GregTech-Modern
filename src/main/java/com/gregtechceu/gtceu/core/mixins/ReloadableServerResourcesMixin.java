package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.trait.customlogic.SteamBoilerLogic;
import com.gregtechceu.gtceu.common.data.GTRecipes;
import com.gregtechceu.gtceu.core.MixinHelpers;
import com.gregtechceu.gtceu.data.pack.GTDynamicDataPack;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ICondition;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mixin(value = ReloadableServerResources.class, priority = 2000)
public abstract class ReloadableServerResourcesMixin {

    /**
     * Loot registries load before the ReloadableServerResources constructor. Publish the tables before
     * that load begins so ore and machine drops work on first startup as well as after /reload.
     */
    @Inject(method = "loadResources", at = @At("HEAD"))
    private static void gtceu$loot(ResourceManager manager, LayeredRegistryAccess<RegistryLayer> layers,
                                  List<Registry.PendingTags<?>> postponedTags, FeatureFlagSet features,
                                  Commands.CommandSelection selection, PermissionSet permissions,
                                  Executor background, Executor game,
                                  CallbackInfoReturnable<CompletableFuture<ReloadableServerResources>> cir) {
        if (!BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR).areComponentsBound()) {
            // Unification looks up the preferred item for each material in the pending tags.
            postponedTags.forEach(Registry.PendingTags::apply);
        }
        GTDynamicDataPack.clearServer();
        MixinHelpers.generateGTDynamicLoot(GTDynamicDataPack::addLootTable,
                layers.getAccessForLoading(RegistryLayer.RELOADABLE));
    }

    // Recipe generation needs the default item components prepared after the loot registries load.
    @Inject(method = "<init>", at = @At("TAIL"))
    private void gtceu$init(LayeredRegistryAccess<RegistryLayer> fullLayers, HolderLookup.Provider loadingContext,
                            FeatureFlagSet enabledFeatures, Commands.CommandSelection commandSelection,
                            List<Registry.PendingTags<?>> postponedTags,
                            PermissionSet functionCompilationPermissions,
                            List<DataComponentInitializers.PendingComponents<?>> newComponents, CallbackInfo ci) {
        if (!BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR).areComponentsBound()) {
            newComponents.forEach(DataComponentInitializers.PendingComponents::apply);
        }

        RegistryAccess.Frozen frozen = fullLayers.compositeAccess();

        // Register recipes & unification data again
        long startTime = System.currentTimeMillis();
        GTCraftingComponents.init();
        SteamBoilerLogic.clearBoilerRecipeCaches();
        GTRecipes.recipeAddition(new RecipeOutput() {

            @Override
            public Advancement.@NotNull Builder advancement() {
                // noinspection removal
                return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
            }

            @Override
            public void includeRootAdvancement() {}

            @Override
            public void accept(@NotNull ResourceKey<Recipe<?>> id, @NotNull Recipe<?> recipe,
                               @Nullable AdvancementHolder advancement, ICondition @NotNull... conditions) {
                GTDynamicDataPack.addRecipe(id.identifier(), recipe, advancement, frozen);
            }
        }, frozen);

        GTCEu.LOGGER.info("GregTech Data loading took {}ms", System.currentTimeMillis() - startTime);
    }
}
