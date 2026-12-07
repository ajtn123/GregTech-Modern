package com.gregtechceu.gtceu.api.machine.feature.multiblock;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IMachineFeature;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;

import java.util.ArrayList;
import java.util.List;

/**
 * A multiblock part whose item and fluid recipe handlers can be switched off for recipes, from the GTO edition. While
 * off, recipes neither use its contents nor put outputs into it; automation still reaches the storage.
 */
public interface IRecipeHandlingPart extends IMachineFeature {

    /**
     * The item and fluid handlers that take part in recipes.
     */
    default List<NotifiableRecipeHandlerTrait<?>> getRecipeContentHandlers() {
        var holder = self().getTraitHolder();
        var result = new ArrayList<NotifiableRecipeHandlerTrait<?>>();
        for (var handler : holder.getTraits(NotifiableItemStackHandler.class)) {
            if (handler.handlerIO == IO.IN || handler.handlerIO == IO.OUT) result.add(handler);
        }
        for (var handler : holder.getTraits(NotifiableFluidTank.class)) {
            if (handler.handlerIO == IO.IN || handler.handlerIO == IO.OUT) result.add(handler);
        }
        return result;
    }

    default boolean hasRecipeContentHandlers() {
        return !getRecipeContentHandlers().isEmpty();
    }

    default boolean isRecipeHandlingActive() {
        for (var handler : getRecipeContentHandlers()) {
            if (!handler.isRecipeHandlingActive()) return false;
        }
        return true;
    }

    default void setRecipeHandlingActive(boolean active) {
        for (var handler : getRecipeContentHandlers()) handler.setRecipeHandlingActive(active);
    }
}
