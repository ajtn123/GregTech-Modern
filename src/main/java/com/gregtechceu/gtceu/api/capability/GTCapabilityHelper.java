package com.gregtechceu.gtceu.api.capability;

import com.gregtechceu.gtceu.api.item.module.IModularItem;
import com.gregtechceu.gtceu.api.item.spoilage.ISpoilableItem;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.common.capability.MedicalConditionTracker;
import com.gregtechceu.gtceu.common.data.GTAttachmentTypes;
import com.gregtechceu.gtceu.core.mixins.neoforge.BlockCapabilityAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class GTCapabilityHelper {

    @SuppressWarnings("unchecked")
    public static <T, C extends @Nullable Object> boolean isBlockRegistered(BlockCapability<T, C> capability, Block block) {
        Objects.requireNonNull(capability);
        Objects.requireNonNull(block);
        return ((BlockCapabilityAccessor<T, C>) (Object) capability).gtceu$getProviders().containsKey(block);
    }

    @Nullable
    public static IElectricItem getElectricItem(ItemStack itemStack) {
        return itemStack.getCapability(GTCapability.CAPABILITY_ELECTRIC_ITEM);
    }

    @Nullable
    public static IEnergyStorage asEnergyStorage(@Nullable EnergyHandler handler) {
        return handler == null ? null : IEnergyStorage.of(handler);
    }

    @Nullable
    public static IEnergyStorage getForgeEnergyItem(ItemStack itemStack) {
        if (itemStack.isEmpty()) return null;
        return asEnergyStorage(itemStack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(itemStack)));
    }

    /**
     * @return the fluid handler of a stack, which changes the stack itself as long as its item stays the same
     */
    @Nullable
    public static ResourceHandler<FluidResource> getFluidHandlerItem(ItemStack itemStack) {
        if (itemStack.isEmpty()) return null;
        return ItemAccess.forStack(itemStack).getCapability(Capabilities.Fluid.ITEM);
    }

    @Nullable
    public static ResourceHandler<ItemResource> getItemHandlerItem(ItemStack itemStack) {
        if (itemStack.isEmpty()) return null;
        return itemStack.getCapability(Capabilities.Item.ITEM, ItemAccess.forStack(itemStack));
    }

    @Nullable
    public static ResourceHandler<ItemResource> getItemHandler(Entity entity) {
        if (entity instanceof Player player) return PlayerInventoryWrapper.of(player);
        return entity.getCapability(Capabilities.Item.ENTITY, null);
    }

    @Nullable
    public static ResourceHandler<ItemResource> getItemHandler(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(Capabilities.Item.BLOCK, pos, side);
    }

    @Nullable
    public static ResourceHandler<FluidResource> getFluidHandler(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(Capabilities.Fluid.BLOCK, pos, side);
    }

    @Nullable
    public static IEnergyContainer getEnergyContainer(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_ENERGY_CONTAINER, pos, side);
    }

    @Nullable
    public static IEnergyInfoProvider getEnergyInfoProvider(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_ENERGY_INFO_PROVIDER, pos, side);
    }

    @Nullable
    public static ICoverable getCoverable(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_COVERABLE, pos, side);
    }

    @Nullable
    public static RecipeLogic getRecipeLogic(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_RECIPE_LOGIC, pos, side);
    }

    @Nullable
    public static IWorkable getWorkable(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_WORKABLE, pos, side);
    }

    @Nullable
    public static IControllable getControllable(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_CONTROLLABLE, pos, side);
    }

    @Nullable
    public static IEnergyStorage getForgeEnergy(Level level, BlockPos pos, @Nullable Direction side) {
        return asEnergyStorage(level.getCapability(Capabilities.Energy.BLOCK, pos, side));
    }

    @Nullable
    public static ILaserContainer getLaser(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_LASER, pos, side);
    }

    @Nullable
    public static IOpticalComputationProvider getOpticalComputationProvider(Level level, BlockPos pos,
                                                                            @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_COMPUTATION_PROVIDER, pos, side);
    }

    @Nullable
    public static IDataAccessHatch getDataAccess(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_DATA_ACCESS, pos, side);
    }

    @Nullable
    public static MedicalConditionTracker getMedicalConditionTracker(@NotNull Player entity) {
        return entity.getData(GTAttachmentTypes.MEDICAL_CONDITION_TRACKER);
    }

    @Nullable
    public static IMonitorComponent getMonitorComponent(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(GTCapability.CAPABILITY_MONITOR_COMPONENT, pos, side);
    }

    @Nullable
    public static IModularItem getModularItem(ItemStack stack) {
        return stack.getCapability(GTCapability.CAPABILITY_MODULAR_ITEM);
    }

    @Nullable
    public static ISpoilableItem getSpoilable(ItemStack stack) {
        return stack.getCapability(GTCapability.CAPABILITY_SPOILABLE_ITEM);
    }
}
