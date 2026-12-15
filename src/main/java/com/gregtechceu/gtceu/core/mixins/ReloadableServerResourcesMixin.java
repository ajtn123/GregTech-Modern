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

import java.util.List;

@Mixin(value = ReloadableServerResources.class, priority = 2000)
public abstract class ReloadableServerResourcesMixin {

    /**
     * Generates GT's recipes and loot into its dynamic pack, before the reload listeners read the pack.
     * <p>
     * In 26.1 the tags of built-in registries and the default item components are loaded for each reload and bound
     * only once it is done. GT's recipes are made of item stacks and tag ingredients, which need them; on the first load
     * nothing is bound yet, so the tags and components of this reload, which vanilla binds again afterwards, are bound
     * now. A later reload generates against the ones already bound, as before 26.1.
     * <p>
     * Each load starts from an empty pack, so a reload replaces the previous load's files instead of adding to them.
     */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void gtceu$init(LayeredRegistryAccess<RegistryLayer> fullLayers, HolderLookup.Provider loadingContext,
                            FeatureFlagSet enabledFeatures, Commands.CommandSelection commandSelection,
                            List<Registry.PendingTags<?>> postponedTags,
                            PermissionSet functionCompilationPermissions,
                            List<DataComponentInitializers.PendingComponents<?>> newComponents, CallbackInfo ci) {
        if (!BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR).areComponentsBound()) {
            postponedTags.forEach(Registry.PendingTags::apply);
            newComponents.forEach(DataComponentInitializers.PendingComponents::apply);
        }

        RegistryAccess.Frozen frozen = fullLayers.compositeAccess();
        GTDynamicDataPack.clearServer();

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
        MixinHelpers.generateGTDynamicLoot(GTDynamicDataPack::addLootTable, frozen);

        GTCEu.LOGGER.info("GregTech Data loading took {}ms", System.currentTimeMillis() - startTime);
    }
}
