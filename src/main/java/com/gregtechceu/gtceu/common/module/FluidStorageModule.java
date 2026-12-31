package com.gregtechceu.gtceu.common.module;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.IComponentItem;
import com.gregtechceu.gtceu.api.item.component.ThermalFluidStats;
import com.gregtechceu.gtceu.api.item.module.CapabilityProviderItemModule;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.api.misc.forge.SimpleThermalFluidHandlerItemStack;
import com.gregtechceu.gtceu.api.misc.forge.ThermalFluidHandlerItemStack;
import com.gregtechceu.gtceu.api.transfer.resource.FluidItemResourceHandler;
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
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class FluidStorageModule extends CapabilityProviderItemModule<IFluidHandlerItem> {

    public FluidStorageModule(Identifier id) {
        super(id);
    }

    @Override
    public Object getCapabilityKey() {
        return Capabilities.Fluid.ITEM;
    }

    @Override
    public @Nullable IFluidHandlerItem getCapability(ItemStack stack) {
        return GTCapabilityHelper.getFluidHandlerItem(stack);
    }

    @Override
    protected void registerCapability(RegisterCapabilitiesEvent event, Item item,
                                      Function<ItemStack, @Nullable IFluidHandlerItem> provider) {
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> provider.apply(stack) == null ? null :
                FluidItemResourceHandler.of(access, copy -> Objects.requireNonNull(provider.apply(copy))), item);
    }

    @Override
    public void applyInitialCapabilityData(IFluidHandlerItem newCap, ModuleContext context) {
        var moduleItemData = GTCapabilityHelper.getFluidHandlerItem(context.getData().getModuleItem());
        if (moduleItemData != null) newCap.fill(moduleItemData.getFluidInTank(0), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public ItemStack copyCapabilityDataToModuleItem(IFluidHandlerItem cap, ModuleContext context) {
        var newItem = context.getData().getModuleItem().copy();
        newItem.set(GTDataComponents.FLUID_CONTENT, SimpleFluidContent.copyOf(cap.getFluidInTank(0)));
        return newItem;
    }

    @Override
    public @Nullable IFluidHandlerItem createCapabilityForStack(ModuleContext context, ItemStack stack) {
        if (!(context.getData().getModuleItem().getItem() instanceof IComponentItem componentItem)) return null;
        ThermalFluidStats thermalStats = null;
        for (var component : componentItem.getComponents()) {
            if (component instanceof ThermalFluidStats stats) {
                thermalStats = stats;
                break;
            }
        }
        if (thermalStats == null) return null;
        if (thermalStats.allowPartialFill) {
            return new ThermalFluidHandlerItemStack(stack, thermalStats);
        }
        return new SimpleThermalFluidHandlerItemStack(stack, thermalStats);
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
        IFluidHandlerItem fluidHandler = GTCapabilityHelper.getFluidHandlerItem(moduleContext.getAppliedTo());
        if (fluidHandler != null) {
            FluidStack fluid = fluidHandler.getFluidInTank(0);
            int capacity = fluidHandler.getTankCapacity(0);
            tooltips.add(Component.translatable("module.gtceu.fluid_storage.current_stored",
                    FormattingUtil.formatNumbers(fluid.getAmount()), FormattingUtil.formatNumbers(capacity),
                    fluid.getHoverName()));
        }
    }
}
