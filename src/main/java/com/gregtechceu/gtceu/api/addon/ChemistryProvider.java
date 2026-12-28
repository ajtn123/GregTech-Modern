package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.data.recipes.RecipeOutput;

import java.util.function.Consumer;

/**
 * Optional owner of the chemical recipe pass. It runs in GT's normal recipe order, before addon
 * progression and recycling. The ordinary addRecipes callback still runs later.
 */
public interface ChemistryProvider extends IGTAddon {

    void addChemicalRecipes(RecipeOutput output);

    /** Per-machine controller. The addon can supply controls without replacing the machine definition or GUI. */
    default RecipeLogic createReactorLogic() {
        return new RecipeLogic();
    }

    static RecipeLogic reactorLogic() {
        var owner = find();
        return owner == null ? new RecipeLogic() : owner.createReactorLogic();
    }

    /** Register single-block reactor crafts at the native machine pass, before material recovery is finalized. */
    default void addReactorCrafts(RecipeOutput output, Consumer<RecipeOutput> nativeCrafts) {
        nativeCrafts.accept(output);
    }

    /** A provider may observe the native generator pass to derive reactions using the current fuel values. */
    default void addGeneratorFuels(RecipeOutput output, Consumer<RecipeOutput> nativeFuels) {
        nativeFuels.accept(output);
    }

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
