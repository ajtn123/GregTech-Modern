package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;

import net.minecraft.data.recipes.RecipeOutput;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Optional owner of the chemical recipe pass. It runs in GT's normal recipe order, before addon
 * progression and recycling. The ordinary addRecipes callback still runs later.
 */
public interface ChemistryProvider extends IGTAddon {

    void addChemicalRecipes(RecipeOutput output);

    default MaterialChemistry materialChemistry(RecipeOutput output) {
        return MaterialChemistry.NATIVE;
    }

    /** Per-machine controller. The addon can supply controls without replacing the machine definition or GUI. */
    default RecipeLogic createReactorLogic() {
        return new RecipeLogic();
    }

    static RecipeLogic reactorLogic() {
        var owner = find();
        return owner == null ? new RecipeLogic() : owner.createReactorLogic();
    }

    /** Keep the controller ID, viewer and standard ports when the addon supplies a different vessel. */
    default WorkableElectricMultiblockMachine createLargeReactor(BlockEntityCreationInfo info) {
        return new WorkableElectricMultiblockMachine(info, createReactorLogic());
    }

    /** Return null to use the native PTFE pattern. */
    default @Nullable IBlockPattern largeReactorPattern(MultiblockMachineDefinition definition) {
        return null;
    }

    /** Register reactor crafts at the native machine pass, before material recovery is finalized. */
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
