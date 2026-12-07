package com.gregtechceu.gtceu.data.recipe.misc;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.AIR_SCRUBBER_RECIPES;

public class AirScrubberRecipes {

    public static void init(RecipeOutput provider) {
        AIR_SCRUBBER_RECIPES.recipeBuilder("carbon_monoxide_poisoning")
                .circuitMeta(1)
                .outputFluids(CarbonMonoxide.getFluid(1000))
                .duration(200).EUt(VHA[LV]).save(provider);
    }
}
