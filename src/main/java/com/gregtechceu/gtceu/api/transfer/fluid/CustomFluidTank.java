package com.gregtechceu.gtceu.api.transfer.fluid;

import com.gregtechceu.gtceu.api.sync_system.INBTSerializable;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

public class CustomFluidTank extends FluidStacksResourceHandler implements FluidInventory, INBTSerializable<CompoundTag> {

    @Getter
    @Setter
    protected @NotNull Runnable onContentsChanged = () -> {};

    private Predicate<FluidStack> validator;

    public CustomFluidTank(int capacity) {
        this(capacity, e -> true);
    }

    public CustomFluidTank(int capacity, Predicate<FluidStack> validator) {
        super(1, capacity);
        this.validator = validator;
    }

    public CustomFluidTank(FluidStack stack) {
        this(stack.getAmount());
        setFluid(stack);
    }

    @Override
    protected void onContentsChanged(int index, FluidStack previous) {
        onContentsChanged();
    }

    protected void onContentsChanged() {
        onContentsChanged.run();
    }

    public FluidStack getFluid() {
        return stacks.getFirst();
    }

    public void setFluid(FluidStack stack) {
        setFluidInTank(0, stack);
    }

    public int getFluidAmount() {
        return getFluid().getAmount();
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    protected int getCapacity(int index, FluidResource resource) {
        return getCapacity();
    }

    public CustomFluidTank setCapacity(int capacity) {
        this.capacity = capacity;
        return this;
    }

    public CustomFluidTank setValidator(Predicate<FluidStack> validator) {
        this.validator = validator;
        return this;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource.isEmpty() || isFluidValid(resource.toStack(1));
    }

    public boolean isFluidValid(FluidStack stack) {
        return validator.test(stack);
    }

    public boolean isEmpty() {
        return getFluid().isEmpty();
    }

    public int getSpace() {
        return Math.max(0, getCapacity() - getFluidAmount());
    }

    @Override
    public void serialize(ValueOutput output) {
        if (!getFluid().isEmpty()) output.store("Fluid", FluidStack.CODEC, getFluid());
    }

    @Override
    public void deserialize(ValueInput input) {
        stacks.set(0, input.read("Fluid", FluidStack.CODEC).orElse(FluidStack.EMPTY));
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        return GTUtil.serializeToTag(this, provider);
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        GTUtil.deserializeFromTag(this, provider, nbt);
    }
}
