package com.gregtechceu.gtceu.api.item.module;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * An item module which adds capability data to the item its attached to.<br>
 * Due to limitations with capability handling, having multiple item modules providing the same capability will not
 * work.<br>
 * Capability data is stored on the item which the module is inserted into, not the module item itsself.
 */
public abstract class CapabilityProviderItemModule<T> extends ItemModule {

    public CapabilityProviderItemModule(Identifier id) {
        super(id);
    }

    /**
     * Identifies the capability this module provides, usually the capability object. A modular item gets each
     * capability from the first module that provides it.
     */
    public abstract Object getCapabilityKey();

    /**
     * Looks up the capability of a stack.
     */
    public abstract @Nullable T getCapability(ItemStack stack);

    /**
     * Registers {@code provider} as the capability of {@code item}. The provider returns null when the stack has no
     * module providing the capability.
     */
    protected abstract void registerCapability(RegisterCapabilitiesEvent event, Item item,
                                               Function<ItemStack, @Nullable T> provider);

    @Override
    public void onAttach(ModuleContext moduleContext) {
        super.onAttach(moduleContext);
        T cap = createCapabilityForStack(moduleContext, moduleContext.getAppliedTo());
        if (cap != null) applyInitialCapabilityData(cap, moduleContext);
    }

    @Override
    public void onRemove(ModuleContext moduleContext) {
        super.onRemove(moduleContext);
        clearCapabilityFromStack(moduleContext, moduleContext.getAppliedTo());
    }

    /**
     * Called when the module is attached, should apply existing capability data from the module item to the new
     * capability.<br>
     * E.g. if a battery is attached, the battery's current charge should be copied to the battery item module
     * capability.
     */
    public abstract void applyInitialCapabilityData(T newCap, ModuleContext context);

    /**
     * Called when the module item needs to be updated with capability data from the modular item.
     *
     * @return An item stack with updated data
     */
    public abstract ItemStack copyCapabilityDataToModuleItem(T cap, ModuleContext context);

    /**
     * Returns the capability, or {@code null} if not available.
     */
    public abstract @Nullable T createCapabilityForStack(ModuleContext context, ItemStack stack);

    /**
     * Called when the module is removed, should clear capability data from the item stack (e.g. remove the
     * {@link GTDataComponents#ENERGY_CONTENT} component from the item stack).<br>
     */
    public abstract void clearCapabilityFromStack(ModuleContext context, ItemStack stack);

    @Override
    public void updateModuleItem(ModuleContext moduleContext) {
        T capability = getCapability(moduleContext.getAppliedTo());
        if (capability == null) return;
        var newModuleItem = copyCapabilityDataToModuleItem(capability, moduleContext);
        moduleContext.setData(moduleContext.getData().withModuleItem(newModuleItem));
    }

    public void attachCapabilities(RegisterCapabilitiesEvent event, Item item) {
        registerCapability(event, item, this::createFromModules);
    }

    @SuppressWarnings("unchecked")
    protected @Nullable T createFromModules(ItemStack s) {
        var module = findModule(s);
        return module == null ? null :
                ((CapabilityProviderItemModule<T>) module.getModule()).createCapabilityForStack(module, s);
    }

    protected @Nullable ModuleContext findModule(ItemStack s) {
        var modular = GTCapabilityHelper.getModularItem(s);
        if (modular == null) return null;

        for (ModuleContext module : modular.getAllModuleInstances()) {
            if (module.getModule() instanceof CapabilityProviderItemModule<?> providerItemModule &&
                    providerItemModule.getCapabilityKey().equals(getCapabilityKey())) {
                return module;
            }
        }
        return null;
    }
}
