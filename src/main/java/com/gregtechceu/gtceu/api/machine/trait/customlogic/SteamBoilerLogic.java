package com.gregtechceu.gtceu.api.machine.trait.customlogic;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.transfer.item.ItemInventory;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.memoization.GTMemoizer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.ItemStackMap;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public abstract class SteamBoilerLogic implements GTRecipeType.ICustomRecipeLogic {

    private static final Set<SteamBoilerLogic> ALL_BOILER_LOGICS = new HashSet<>();
    private static final Identifier EMPTY_MARKER_ID = GTCEu.id("invalid_recipe");

    private final Map<ItemStack, GTRecipe> recipeCache = ItemStackMap.createTypeAndTagMap();
    private final Supplier<GTRecipe> emptyMarker = GTMemoizer
            .memoize(() -> new GTRecipeBuilder(EMPTY_MARKER_ID, getRecipeType())
                    .inputItems(emptyMarkerItem())
                    .build());

    /**
     * 26.1 binds item components after mod construction, so the marker stack is made when it is first needed.
     */
    private static ItemStack emptyMarkerItem() {
        ItemStack stack = new ItemStack(Items.BARRIER);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Invalid Recipe! Contact developers for help!"));
        return stack;
    }

    public SteamBoilerLogic() {
        ALL_BOILER_LOGICS.add(this);
    }

    public static void clearBoilerRecipeCaches() {
        for (SteamBoilerLogic logic : ALL_BOILER_LOGICS) {
            logic.recipeCache.clear();
        }
    }

    protected abstract GTRecipeType getRecipeType();

    protected abstract int modifyBurnTime(int originalBurnTime);

    private GTRecipe makeRecipe(ItemStack input, int burnTime) {
        Identifier itemId = BuiltInRegistries.ITEM.getKey(input.getItem());
        GTRecipe recipe = getRecipeType().recipeBuilder(GTCEu.id(itemId.toDebugFileName()))
                .inputItems(input.copyWithCount(1))
                .duration(modifyBurnTime(burnTime))
                .build();
        recipe.id = recipe.id.withPrefix("/");
        return recipe;
    }

    @Override
    public @Nullable GTRecipe createCustomRecipe(@NonNull IRecipeCapabilityHolder holder) {
        var itemInputs = holder.getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP).stream()
                .filter(ItemInventory.class::isInstance).map(ItemInventory.class::cast)
                .toList();
        var inputs = new CombinedResourceHandler<ItemResource>(itemInputs);
        for (int i = 0; i < inputs.size(); ++i) {
            ItemStack input = ItemUtil.getStack(inputs, i);
            GTRecipe cached = recipeCache.get(input);
            if (cached == emptyMarker.get()) {
                continue;
            } else if (cached != null) {
                return cached;
            }

            if (input.isEmpty() || !FluidUtil.getFirstStackContained(input).isEmpty()) {
                recipeCache.put(input, emptyMarker.get());
                continue;
            }
            int burnTime = GTUtil.getItemBurnTime(input);
            if (burnTime <= 0) {
                recipeCache.put(input, emptyMarker.get());
                continue;
            }
            GTRecipe recipe = makeRecipe(input, burnTime);
            recipeCache.put(input, recipe);
            return recipe;
        }
        return null;
    }

    @Override
    public void buildRepresentativeRecipes() {
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack input = item.getDefaultInstance();
            if (input.isEmpty() || !FluidUtil.getFirstStackContained(input).isEmpty()) {
                continue;
            }
            int burnTime = GTUtil.getItemBurnTime(input);
            if (burnTime <= 0) {
                continue;
            }
            GTRecipe recipe = makeRecipe(input, burnTime);
            getRecipeType().addToMainCategory(recipe);
        }
    }
}
