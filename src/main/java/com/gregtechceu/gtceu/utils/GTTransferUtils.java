package com.gregtechceu.gtceu.utils;

import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.transfer.item.IBundleInsertable;
import com.gregtechceu.gtceu.api.transfer.item.ITransferAmountLimiter;
import com.gregtechceu.gtceu.api.transfer.item.IVirtualItemHandler;
import com.gregtechceu.gtceu.api.transfer.item.ItemInventory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public class GTTransferUtils {

    public static Optional<ResourceHandler<FluidResource>> getAdjacentFluidHandler(Level level, BlockPos pos, Direction facing) {
        return Optional.ofNullable(GTCapabilityHelper.getFluidHandler(level, pos.relative(facing), facing.getOpposite()));
    }

    public static boolean hasAdjacentFluidHandler(Level level, BlockPos pos, Direction facing) {
        return getAdjacentFluidHandler(level, pos, facing).isPresent();
    }

    public static Optional<ResourceHandler<ItemResource>> getItemHandler(Level level, BlockPos pos, @Nullable Direction side) {
        return Optional.ofNullable(GTCapabilityHelper.getItemHandler(level, pos, side));
    }

    public static Optional<ResourceHandler<ItemResource>> getAdjacentItemHandler(Level level, BlockPos pos, Direction facing) {
        return getItemHandler(level, pos.relative(facing), facing.getOpposite());
    }

    public static boolean hasAdjacentItemHandler(Level level, BlockPos pos, Direction facing) {
        return getAdjacentItemHandler(level, pos, facing).isPresent();
    }

    public static Optional<IEnergyContainer> getEnergyContainer(Level level, BlockPos pos, @Nullable Direction side) {
        return Optional.ofNullable(level.getCapability(GTCapability.CAPABILITY_ENERGY_CONTAINER, pos, side));
    }

    public static Optional<IEnergyContainer> getAdjacentEnergyContainer(Level level, BlockPos pos, Direction facing) {
        return getEnergyContainer(level, pos.relative(facing), facing.getOpposite());
    }

    /**
     * Transfer fluids with the given filter
     *
     * @param source        storage to drain
     * @param dest          storage to fill
     * @param filter        Filter to test FluidStacks
     * @param transferLimit Amount to transfer
     * @return the amount transferred
     */
    public static int transferFluidsFiltered(ResourceHandler<FluidResource> source, ResourceHandler<FluidResource> dest,
                                             Predicate<FluidStack> filter, int transferLimit) {
        if (source == dest || transferLimit <= 0) return 0;
        return ResourceHandlerUtil.move(source, dest, fluid -> filter.test(fluid.toStack(1)), transferLimit, null);
    }

    public static void transferFluidsFiltered(@NotNull ResourceHandler<FluidResource> source, @NotNull ResourceHandler<FluidResource> dest,
                                              @NotNull Predicate<FluidStack> filter) {
        transferFluidsFiltered(source, dest, filter, Integer.MAX_VALUE);
    }

    /**
     * Transfer items with the given filter
     *
     * @param source        inventory to extract from
     * @param dest          inventory to insert into
     * @param filter        Filter to test ItemStacks
     * @param transferLimit Maximum amount to transfer
     * @return the amount transferred
     */
    public static int transferItemsFiltered(ResourceHandler<ItemResource> source, ResourceHandler<ItemResource> dest,
                                            Predicate<ItemStack> filter, int transferLimit) {
        if (source == dest || transferLimit <= 0) return 0;
        return ResourceHandlerUtil.moveStacking(source, dest, item -> filter.test(item.toStack()), transferLimit, null);
    }

    public static void transferItemsFiltered(@NotNull ResourceHandler<ItemResource> source, @NotNull ResourceHandler<ItemResource> dest,
                                             @NotNull Predicate<ItemStack> filter) {
        transferItemsFiltered(source, dest, filter, Integer.MAX_VALUE);
    }

    public static void moveInventoryItems(ResourceHandler<ItemResource> source, ResourceHandler<ItemResource> target) {
        if (source != target) ResourceHandlerUtil.moveStacking(source, target, item -> true, Integer.MAX_VALUE, null);
    }

    /** Check the entire batch together, including contention for the same last slot. */
    public static boolean addItemsToItemHandler(ResourceHandler<ItemResource> handler, boolean simulate,
                                                List<ItemStack> items) {
        try (var tx = Transaction.openRoot()) {
            for (var stack : items) {
                if (stack.isEmpty()) continue;
                int added = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), tx);
                if (added != stack.getCount()) return false;
            }
            if (!simulate) tx.commit();
            return true;
        }
    }

    public static boolean transferExactFluidStack(ResourceHandler<FluidResource> source,
                                                   ResourceHandler<FluidResource> dest, FluidStack stack) {
        if (stack.isEmpty() || source == dest) return false;
        var fluid = FluidResource.of(stack);
        int amount = stack.getAmount();
        try (var tx = Transaction.openRoot()) {
            if (source.extract(fluid, amount, tx) != amount || dest.insert(fluid, amount, tx) != amount) {
                return false;
            }
            tx.commit();
            return true;
        }
    }

    public static ItemStack insertItem(ResourceHandler<ItemResource> handler, ItemStack stack, boolean simulate) {
        if (handler == null || stack.isEmpty()) return stack;
        try (var tx = Transaction.openRoot()) {
            int inserted = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) tx.commit();
            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }

    public static boolean extractItemsFromPlayerInv(Player player, List<ItemStack> items, boolean simulate) {
        var inventory = player.getInventory();

        for (var stack : items) {
            var found = ContainerHelper.clearOrCountMatchingItems(inventory, (s) -> s.is(stack.getItem()),
                    stack.getCount(), simulate);
            if (found < stack.getCount()) return false;
        }

        if (!simulate) player.inventoryMenu.broadcastChanges();
        return true;
    }

    /** Pipes keep a bundle together instead of splitting it among destinations. */
    public static int insertBundle(ResourceHandler<ItemResource> target, ItemResource item, int amount,
                                   TransactionContext tx) {
        return target instanceof IBundleInsertable bundle ? bundle.insertBundle(item, amount, tx) :
                ResourceHandlerUtil.insertStacking(target, item, amount, tx);
    }

    @AllArgsConstructor
    private static class GroupItemInfo {

        public final ItemStack itemStack;
        public int totalCount;
    }

    /// Convenience wrapper around main stockInventoryItems overload that takes max transfer amount in items, and
    /// returns the amount of items that have been transferred
    public static int stockInventoryItems(ResourceHandler<ItemResource> sourceInventory, ResourceHandler<ItemResource> targetInventory,
                                          int maxTransferAmount, ToIntFunction<ItemStack> itemKeepAmountProvider) {
        TotalTransferAmountLimiter transferAmountLimiter = new TotalTransferAmountLimiter(maxTransferAmount);
        stockInventoryItems(sourceInventory, targetInventory, transferAmountLimiter, itemKeepAmountProvider);
        return maxTransferAmount - transferAmountLimiter.getTotalRemainingTransferAmount();
    }

    /// Similar to moveInventoryItems, but instead attempts to maintain amount of items per type as provided by
    /// itemKeepAmountProvider in target inventory.
    public static void stockInventoryItems(ResourceHandler<ItemResource> sourceInventory, ResourceHandler<ItemResource> targetInventory,
                                           ITransferAmountLimiter transferAmountLimiter,
                                           ToIntFunction<ItemStack> itemKeepAmountProvider) {
        // Delegate to the virtual item handler specific implementation if possible
        if (targetInventory instanceof IVirtualItemHandler virtualItemHandler) {
            virtualItemHandler.stockInventoryItems(sourceInventory, transferAmountLimiter, itemKeepAmountProvider);
            return;
        }

        Predicate<ItemStack> itemStackPredicate = itemStack -> itemKeepAmountProvider.applyAsInt(itemStack) > 0;
        Map<ItemStack, GroupItemInfo> targetItemAmounts = countInventoryItemsByMatchSlot(targetInventory,
                itemStackPredicate);
        Map<ItemStack, GroupItemInfo> sourceItemAmounts = countInventoryItemsByMatchSlot(sourceInventory,
                itemStackPredicate);

        Iterator<ItemStack> iterator = sourceItemAmounts.keySet().iterator();
        while (iterator.hasNext()) {
            ItemStack filteredItem = iterator.next();
            GroupItemInfo sourceInfo = sourceItemAmounts.get(filteredItem);
            int itemToKeepAmount = itemKeepAmountProvider.applyAsInt(sourceInfo.itemStack);

            int itemAmount = 0;
            if (targetItemAmounts.containsKey(filteredItem)) {
                GroupItemInfo destItemInfo = targetItemAmounts.get(filteredItem);
                itemAmount = destItemInfo.totalCount;
            }
            if (itemAmount < itemToKeepAmount) {
                sourceInfo.totalCount = itemToKeepAmount - itemAmount;
            } else {
                iterator.remove();
            }
        }

        moveInventoryItemGroups(sourceInventory, targetInventory, sourceItemAmounts, transferAmountLimiter,
                itemStackPredicate);
    }

    /// Moves inventory items between item handlers in specified groups
    private static void moveInventoryItemGroups(ResourceHandler<ItemResource> sourceInventory, ResourceHandler<ItemResource> targetInventory,
                                                Map<ItemStack, GroupItemInfo> itemInfos,
                                                ITransferAmountLimiter transferAmountLimiter,
                                                Predicate<ItemStack> itemStackPredicate) {
        for (int i = 0; i < sourceInventory.size(); i++) {
            ItemStack stack = ItemUtil.getStack(sourceInventory, i);
            if (stack.isEmpty() || !itemStackPredicate.test(stack)) continue;
            GroupItemInfo info = itemInfos.get(stack);
            if (info == null) continue;
            int amount = Math.min(info.totalCount, transferAmountLimiter.getRemainingTransferAmount(stack));
            if (amount <= 0) continue;
            int moved = ResourceHandlerUtil.moveStacking(RangedResourceHandler.ofSingleIndex(sourceInventory, i),
                    targetInventory, item -> true, amount, null);
            if (moved > 0) {
                transferAmountLimiter.notifyItemTransferred(stack.copyWithCount(moved));
                info.totalCount -= moved;
                if (info.totalCount == 0) itemInfos.remove(stack);
                if (itemInfos.isEmpty() || !transferAmountLimiter.canTransferMoreItems()) break;
            }
        }
    }

    private static Map<ItemStack, GroupItemInfo> countInventoryItemsByMatchSlot(ResourceHandler<ItemResource> inventory,
                                                                                Predicate<ItemStack> itemStackPredicate) {
        Map<ItemStack, GroupItemInfo> result = new Object2ObjectOpenCustomHashMap<>(
                ItemStackHashStrategy.comparingAllButCount());

        for (int srcIndex = 0; srcIndex < inventory.size(); srcIndex++) {
            ItemStack itemStack = ItemUtil.getStack(inventory, srcIndex);
            if (itemStack.isEmpty() || !itemStackPredicate.test(itemStack)) {
                continue;
            }

            var itemInfo = result.computeIfAbsent(itemStack, s -> new GroupItemInfo(s, 0));

            itemInfo.totalCount += itemStack.getCount();
        }
        return result;
    }

    /**
     * Merges partial stacks and orders the inventory by item id, then components, then size, largest first. From the
     * GTO edition's crate sort button.
     */
    public static void sortInventory(ItemInventory storage) {
        List<ItemStack> merged = new ArrayList<>();
        for (int i = 0; i < storage.getSlots(); i++) {
            var stack = storage.getStackInSlot(i).copy();
            if (stack.isEmpty()) continue;
            int limit = Math.min(stack.getMaxStackSize(), storage.getSlotLimit(i));
            for (var existing : merged) {
                if (stack.isEmpty()) break;
                if (existing.getCount() >= limit || !ItemStack.isSameItemSameComponents(existing, stack)) continue;
                int moved = Math.min(limit - existing.getCount(), stack.getCount());
                existing.grow(moved);
                stack.shrink(moved);
            }
            if (!stack.isEmpty()) merged.add(stack);
        }
        merged.sort(Comparator.comparing((ItemStack stack) -> BuiltInRegistries.ITEM.getKey(stack.getItem()))
                .thenComparing(stack -> stack.getComponentsPatch().toString())
                .thenComparing(ItemStack::getCount, Comparator.reverseOrder()));
        for (int i = 0; i < storage.getSlots(); i++) {
            storage.setStackInSlot(i, i < merged.size() ? merged.get(i) : ItemStack.EMPTY);
        }
    }
}
