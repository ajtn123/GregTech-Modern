package com.gregtechceu.gtceu.data.datamap;

import com.gregtechceu.gtceu.data.recipe.misc.ComposterRecipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import com.tterrag.registrate.providers.RegistrateDataMapProvider;

public class DataMapsHandler {

    public static void init(RegistrateDataMapProvider provider) {
        final var compostables = provider.builder(NeoForgeDataMaps.COMPOSTABLES);
        ComposterRecipes.addComposterRecipes((item, chance) -> compostables.add(BuiltInRegistries.ITEM.wrapAsHolder(item),
                new Compostable(chance), false));
    }
}
