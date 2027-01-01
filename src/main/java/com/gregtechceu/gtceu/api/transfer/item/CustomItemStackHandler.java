package com.gregtechceu.gtceu.api.transfer.item;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.sync_system.INBTSerializable;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.function.Predicate;

public class CustomItemStackHandler extends ItemStacksResourceHandler
                                    implements ItemInventory, INBTSerializable<CompoundTag> {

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
        this(1);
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
    public int insert(int slot, ItemResource resource, int amount, TransactionContext tx) {
        var stored = stacks.get(slot);
        if (stored.isEmpty() || amount <= 0 || resource.matches(stored) || !resource.is(stored.getItem())) {
            return super.insert(slot, resource, amount, tx);
        }

        // Different creation times may be combined. Only age the items that actually fit, on private copies.
        int accepted = Math.min(amount, getCapacity(slot, resource) - stored.getCount());
        if (accepted <= 0 || !isValid(slot, resource)) return 0;
        var incoming = resource.toStack(accepted);
        if (!SpoilUtils.isSameItemSameComponentsIgnoringSpoilable(stored, incoming)) return 0;
        var merged = stored.copy();
        SpoilUtils.mergeSpoilables(merged, incoming);
        if (!ItemStack.isSameItemSameComponents(merged, incoming)) return 0;
        int total = merged.getCount() + accepted;
        try (var merge = Transaction.open(tx)) {
            if (super.extract(slot, ItemResource.of(stored), stored.getCount(), merge) != stored.getCount() ||
                    super.insert(slot, ItemResource.of(merged), total, merge) != total) return 0;
            merge.commit();
            return accepted;
        }
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return stacks.get(slot);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return resource.isEmpty() || isItemValid(slot, resource.toStack());
    }

    @Override
    public int getSlotLimit(int slot) {
        return Item.ABSOLUTE_MAX_STACK_SIZE;
    }

    @Override
    protected int getCapacity(int slot, ItemResource resource) {
        return Math.min(getSlotLimit(slot), super.getCapacity(slot, resource));
    }

    @Override
    protected void onContentsChanged(int slot, ItemStack previous) {
        onContentsChanged(slot);
    }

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

    // Keep the sparse, slot-indexed save format used by machines and their synced inventories.
    @Override
    public void serialize(ValueOutput output) {
        var items = output.list("Items", ItemStackWithSlot.CODEC);
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (!stack.isEmpty()) items.add(new ItemStackWithSlot(i, stack));
        }
        output.putInt("Size", stacks.size());
    }

    @Override
    public void deserialize(ValueInput input) {
        setStacks(NonNullList.withSize(input.getIntOr("Size", size()), ItemStack.EMPTY));
        for (var entry : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {
            if (entry.isValidInContainer(stacks.size())) stacks.set(entry.slot(), entry.stack());
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.@NonNull Provider provider) {
        var tag = GTUtil.serializeToTag(this, provider);
        if (uniqueItems) tag.putBoolean("AntiClog", true);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.@NonNull Provider provider, CompoundTag nbt) {
        GTUtil.deserializeFromTag(this, provider, nbt);
        uniqueItems = nbt.getBooleanOr("AntiClog", false);
    }
}
