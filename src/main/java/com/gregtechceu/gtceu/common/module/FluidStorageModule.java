package com.gregtechceu.gtceu.common.module;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.IComponentItem;
import com.gregtechceu.gtceu.api.item.component.ThermalFluidStats;
import com.gregtechceu.gtceu.api.item.module.CapabilityProviderItemModule;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.api.misc.forge.ThermalFluidHandlerItemStack;
import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

public class FluidStorageModule extends CapabilityProviderItemModule<ResourceHandler<FluidResource>> {

    public FluidStorageModule(Identifier id) {
        super(id);
    }

    @Override
    public Object getCapabilityKey() {
        return Capabilities.Fluid.ITEM;
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> getCapability(ItemStack stack) {
        return GTCapabilityHelper.getFluidHandlerItem(stack);
    }

    @Override
    protected void registerCapability(RegisterCapabilitiesEvent event, Item item,
                                      Function<ItemStack, @Nullable ResourceHandler<FluidResource>> provider) {
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> {
            var module = findModule(stack);
            return module != null ? createHandler(module, access) : null;
        }, item);
    }

    @Override
    public void applyInitialCapabilityData(ResourceHandler<FluidResource> newCap, ModuleContext context) {
        var moduleItemData = GTCapabilityHelper.getFluidHandlerItem(context.getData().getModuleItem());
        if (moduleItemData != null) StackTransfer.fill(newCap, FluidUtil.getStack(moduleItemData, 0), false);
    }

    @Override
    public ItemStack copyCapabilityDataToModuleItem(ResourceHandler<FluidResource> cap, ModuleContext context) {
        var newItem = context.getData().getModuleItem().copy();
        newItem.set(GTDataComponents.FLUID_CONTENT, SimpleFluidContent.copyOf(FluidUtil.getStack(cap, 0)));
        return newItem;
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> createCapabilityForStack(ModuleContext context, ItemStack stack) {
        return createHandler(context, ItemAccess.forStack(stack));
    }

    private @Nullable ResourceHandler<FluidResource> createHandler(ModuleContext context, ItemAccess access) {
        if (!(context.getData().getModuleItem().getItem() instanceof IComponentItem componentItem)) return null;
        ThermalFluidStats thermalStats = null;
        for (var component : componentItem.getComponents()) {
            if (component instanceof ThermalFluidStats stats) {
                thermalStats = stats;
                break;
            }
        }
        return thermalStats == null ? null : new ThermalFluidHandlerItemStack(access, thermalStats);
    }

    @Override
    public void clearCapabilityFromStack(ModuleContext context, ItemStack stack) {
        stack.remove(GTDataComponents.FLUID_CONTENT);
    }

    @Override
    public Component getInfo() {
        return Component.translatable(getDescriptionLanguageKey());
    }

    @Override
    public void appendHoverText(ModuleContext moduleContext, Item.TooltipContext context, List<Component> tooltips,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(moduleContext, context, tooltips, isAdvanced);
        tooltips.add(moduleContext.getData().getModuleItem().getHoverName());
        ResourceHandler<FluidResource> fluidHandler = GTCapabilityHelper.getFluidHandlerItem(moduleContext.getAppliedTo());
        if (fluidHandler != null) {
            FluidStack fluid = FluidUtil.getStack(fluidHandler, 0);
            int capacity = fluidHandler.getCapacityAsInt(0, FluidResource.EMPTY);
            tooltips.add(Component.translatable("module.gtceu.fluid_storage.current_stored",
                    FormattingUtil.formatNumbers(fluid.getAmount()), FormattingUtil.formatNumbers(capacity),
                    fluid.getHoverName()));
        }
    }
}
