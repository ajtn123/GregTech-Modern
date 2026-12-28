package com.gregtechceu.gtceu.api.addon;

import net.minecraft.data.recipes.RecipeOutput;

/**
 * Optional owner of the chemical recipe pass. It runs in GT's normal recipe order, before addon
 * progression and recycling. The ordinary addRecipes callback still runs later.
 */
public interface ChemistryProvider extends IGTAddon {

    void addChemicalRecipes(RecipeOutput output);

    static ChemistryProvider find() {
        ChemistryProvider owner = null;
        for (IGTAddon addon : AddonFinder.getAddonList()) {
            if (!(addon instanceof ChemistryProvider candidate)) continue;
            if (owner != null) throw new IllegalStateException("Multiple GT chemistry providers: " +
                    owner.getClass().getName() + " and " + candidate.getClass().getName());
            owner = candidate;
        }
        return owner;
    }
}
