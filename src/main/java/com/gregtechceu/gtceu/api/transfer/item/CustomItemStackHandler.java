package com.gregtechceu.gtceu.api.transfer.item;

import com.gregtechceu.gtceu.api.sync_system.INBTSerializable;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.ItemStackHandler;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.function.Predicate;

public class CustomItemStackHandler extends ItemStackHandler
                                    implements INBTSerializable<CompoundTag> {

    @Getter
    @Setter
    protected @NotNull Runnable onContentsChanged = () -> {};
    @Getter
    @Setter
    protected Predicate<ItemStack> filter = stack -> true;
    /**
     * GTO's anti-clog: while on, an item may only be in one slot, so one ingredient cannot fill every slot. Saved
     * with the contents.
     */
    @Getter
    @Setter
    protected boolean uniqueItems;

    public CustomItemStackHandler() {
        super();
    }

    public CustomItemStackHandler(int size) {
        super(size);
    }

    public CustomItemStackHandler(ItemStack itemStack) {
        this(NonNullList.of(ItemStack.EMPTY, itemStack));
    }

    public CustomItemStackHandler(NonNullList<ItemStack> stacks) {
        super(stacks);
    }

    /**
     * Sets the stack in the given slot, without executing the contents changed callback. Use carefully.
     */
    public void setStackInSlotNoCallback(int slot, ItemStack stack) {
        validateSlotIndex(slot);
        this.stacks.set(slot, stack);
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return filter.test(stack) && (!uniqueItems || !isInOtherSlot(slot, stack));
    }

    private boolean isInOtherSlot(int slot, ItemStack stack) {
        for (int i = 0; i < stacks.size(); i++) {
            if (i != slot && ItemStack.isSameItemSameComponents(stacks.get(i), stack)) return true;
        }
        return false;
    }

    @Override
    public void onContentsChanged(int slot) {
        onContentsChanged.run();
    }

    /**
     * Don't use unless necessary.<br>
     * (A good use case is loading/saving this container's items from/to a {@link ItemContainerContents} component)
     *
     * @return the internal list of items in this handler
     */
    @ApiStatus.Internal
    public NonNullList<ItemStack> getStacks() {
        return this.stacks;
    }

    public void clear() {
        stacks.clear();
        onContentsChanged.run();
    }

    public NonNullList<ItemStack> toList() {
        NonNullList<ItemStack> list = NonNullList.create();
        for (int slot = 0; slot < getSlots(); slot++) list.add(getStackInSlot(slot));
        return list;
    }

    public void dropInventoryInWorld(Level world, BlockPos pos) {
        for (ItemStack stack : stacks) {
            Block.popResource(world, pos, stack);
        }
        clear();
    }

    // NeoForge 26.1 handlers serialize through ValueIO; the tag keys are unchanged
    @Override
    public CompoundTag serializeNBT(HolderLookup.@NonNull Provider provider) {
        var tag = GTUtil.serializeToTag(this, provider);
        if (uniqueItems) tag.putBoolean("AntiClog", true);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.@NonNull Provider provider, CompoundTag nbt) {
        if (nbt.getIntOr("Size", 0) != stacks.size()) nbt.putInt("Size", stacks.size());
        GTUtil.deserializeFromTag(this, provider, nbt);
        uniqueItems = nbt.getBooleanOr("AntiClog", false);
    }
}
