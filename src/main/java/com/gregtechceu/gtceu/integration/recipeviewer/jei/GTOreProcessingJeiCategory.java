package com.gregtechceu.gtceu.integration.recipeviewer.jei;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.integration.recipeviewer.widgets.GTOreByProduct;
import com.gregtechceu.gtceu.integration.recipeviewer.widgets.OreProcessingRecipeWidget;

import net.minecraft.network.chat.Component;

import brachy.modularui.integration.jei.recipe.ModularUIJeiCategory;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import org.jetbrains.annotations.NotNull;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.rawOre;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Iron;

public class GTOreProcessingJeiCategory extends
                                        ModularUIJeiCategory<Material> {

    public final static IRecipeType<Material> RECIPE_TYPE = IRecipeType.create(
            GTCEu.id("ore_processing_diagram"), Material.class);
    private final IDrawable icon;

    public GTOreProcessingJeiCategory(IJeiHelpers helpers) {
        super(OreProcessingRecipeWidget::new, Material::getResourceLocation);
        this.icon = helpers.getGuiHelper().createDrawableItemStack(ChemicalHelper.get(rawOre, Iron));
    }

    public static void registerRecipes(IRecipeRegistration registry) {
        registry.addRecipes(RECIPE_TYPE, GTRegistries.MATERIALS.stream()
                .filter(material -> material.hasProperty(PropertyKey.ORE) &&
                        !material.hasFlag(MaterialFlags.NO_ORE_PROCESSING_TAB))
                .toList());
    }

    public static void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(RECIPE_TYPE, MACERATOR[GTValues.LV].asStack());
        registration.addCraftingStation(RECIPE_TYPE, ORE_WASHER[GTValues.LV].asStack());
        registration.addCraftingStation(RECIPE_TYPE, THERMAL_CENTRIFUGE[GTValues.LV].asStack());
        registration.addCraftingStation(RECIPE_TYPE, CENTRIFUGE[GTValues.LV].asStack());
        registration.addCraftingStation(RECIPE_TYPE, CHEMICAL_BATH[GTValues.LV].asStack());
        registration.addCraftingStation(RECIPE_TYPE, ELECTROMAGNETIC_SEPARATOR[GTValues.LV].asStack());
        registration.addCraftingStation(RECIPE_TYPE, SIFTER[GTValues.LV].asStack());
    }

    @Override
    public int getMaxWidth() {
        return 180;
    }

    @Override
    public int getMaxHeight() {
        return 180;
    }

    @Override
    public void setupRecipeIngredients(IRecipeLayoutBuilder builder, Material material, IFocusGroup focuses) {
        GTOreByProduct byproducts = new GTOreByProduct(material);

        byproducts.getItemOutputs().forEach(
                stack -> builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
                        .add(VanillaTypes.ITEM_STACK, stack));

        var items = byproducts.getItemInputs();
        var fluids = byproducts.getFluidInputs();

        items.forEach(list -> list.getStacks().forEach(
                stack -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                        .add(VanillaTypes.ITEM_STACK, stack)));

        fluids.forEach(list -> list.getStacks().forEach(
                stack -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                        .add(NeoForgeTypes.FLUID_STACK, stack)));
    }

    @Override
    @NotNull
    public IRecipeType<Material> getRecipeType() {
        return RECIPE_TYPE;
    }

    @NotNull
    @Override
    public Component getTitle() {
        return Component.translatable("gtceu.jei.ore_processing_diagram");
    }

    @NotNull
    @Override
    public IDrawable getIcon() {
        return icon;
    }
}
