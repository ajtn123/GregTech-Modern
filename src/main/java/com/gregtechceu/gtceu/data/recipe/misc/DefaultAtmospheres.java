package com.gregtechceu.gtceu.data.recipe.misc;

import com.gregtechceu.gtceu.api.data.worldgen.ores.OreGenerationProvider;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.level.Level;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.GAS_COLLECTOR_RECIPES;

/** Default collection sites for worlds without an external resource provider. */
public final class DefaultAtmospheres {

    private DefaultAtmospheres() {}

    public static void init(RecipeOutput provider) {
        if (OreGenerationProvider.get().suppliesDefaultVeins()) return;
        GAS_COLLECTOR_RECIPES.recipeBuilder("air")
                .circuitMeta(1)
                .outputFluids(Air.getFluid(10000))
                .dimension(Level.OVERWORLD)
                .duration(200).EUt(16).save(provider);

        GAS_COLLECTOR_RECIPES.recipeBuilder("nether_air")
                .circuitMeta(2)
                .outputFluids(NetherAir.getFluid(10000))
                .dimension(Level.NETHER)
                .duration(200).EUt(64).save(provider);

        GAS_COLLECTOR_RECIPES.recipeBuilder("ender_air")
                .circuitMeta(3)
                .outputFluids(EnderAir.getFluid(10000))
                .dimension(Level.END)
                .duration(200).EUt(256).save(provider);
    }
}
