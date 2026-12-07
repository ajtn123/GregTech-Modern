package com.gregtechceu.gtceu.api.machine.trait.notifiable;

import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.IRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.utils.ISubscription;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public abstract class NotifiableRecipeHandlerTrait<T> extends MachineTrait implements IRecipeHandlerTrait<T> {

    protected List<Runnable> listeners = new ArrayList<>();

    @SaveField
    @SyncToClient
    @Getter
    protected boolean isDistinct;

    /**
     * GTO: whether recipes may use this handler. When off it matches, consumes and outputs nothing and shows no
     * contents to the recipe lookup; automation still reaches the storage.
     */
    @SaveField
    @SyncToClient
    @Getter
    protected boolean recipeHandlingActive = true;

    public NotifiableRecipeHandlerTrait() {}

    public void setRecipeHandlingActive(boolean active) {
        if (recipeHandlingActive == active) return;
        recipeHandlingActive = active;
        syncDataHolder.markClientSyncFieldDirty("recipeHandlingActive");
        notifyListeners();
    }

    public void setDistinct(boolean distinct) {
        isDistinct = distinct;
        syncDataHolder.markClientSyncFieldDirty("isDistinct");
    }

    @Override
    public ISubscription addChangedListener(Runnable listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    public void notifyListeners() {
        listeners.forEach(Runnable::run);
    }
}
