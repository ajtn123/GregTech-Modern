package com.gregtechceu.gtceu.common.pipelike.item;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.filter.Filter;
import com.gregtechceu.gtceu.api.cover.filter.SimpleItemFilter;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.api.transfer.item.ITransferAmountLimiter;
import com.gregtechceu.gtceu.api.transfer.item.IVirtualItemHandler;
import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;
import com.gregtechceu.gtceu.common.blockentity.ItemPipeBlockEntity;
import com.gregtechceu.gtceu.common.cover.ConveyorCover;
import com.gregtechceu.gtceu.common.cover.RobotArmCover;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.ToIntFunction;

public class ItemNetHandler implements IVirtualItemHandler {

    /** The pipe's net as of the last transfer. Looked up again on each transfer, as nets merge and split. */
    @Getter
    @Setter
    private @Nullable ItemPipeNet network;
    private final ItemPipeBlockEntity pipe;
    @Getter
    private final Direction facing;

    public ItemNetHandler(@Nullable ItemPipeNet net, ItemPipeBlockEntity pipe, Direction facing) {
        this.network = net;
        this.pipe = pipe;
        this.facing = facing;
    }

    // capability caches keep this handler while the pipe's net changes, so it follows the pipe's current net
    private void refreshNetwork() {
        if (pipe != null && !pipe.isRemoved()) network = pipe.getItemPipeNet();
    }

    @Override
    public int insert(int index, ItemResource item, int amount, TransactionContext tx) {
        return insert(item, amount, tx, InsertionMode.SPLIT);
    }

    @Override
    public int insertBundle(ItemResource item, int amount, TransactionContext tx) {
        return insert(item, amount, tx, InsertionMode.ATOMIC);
    }

    private int insert(ItemResource item, int amount, TransactionContext tx, InsertionMode mode) {
        TransferPreconditions.checkNonEmptyNonNegative(item, amount);
        if (amount == 0) return 0;
        return amount - handleInsert(item.toStack(amount), tx, mode).getCount();
    }

    @Override
    public void stockInventoryItems(ResourceHandler<ItemResource> sourceInventory, ITransferAmountLimiter transferAmountLimiter,
                                    ToIntFunction<ItemStack> itemKeepAmountProvider) {
        refreshNetwork();
        if (network == null || pipe == null || pipe.isRemoved() || (facing != null && pipe.isBlocked(facing)) ||
                network.isTransferringItem()) {
            return;
        }

        try {
            // Protect against recursive transfers via external item handlers
            network.setTransferringItem(true);

            CoverBehavior sourcePipeCover = pipe.getCoverContainer().getCoverAtSide(facing);
            CoverBehavior sourceBlockCover = getCoverOnNeighbour(pipe.getBlockPos(), facing);

            // abort if there are two conveyors
            if (sourcePipeCover instanceof ConveyorCover && sourceBlockCover instanceof ConveyorCover) return;

            List<ItemRoutePath> routePaths = network.getNetData(pipe.getBlockPos(), facing, ItemRoutePathSet.FULL);

            // Distribution mode does not matter for stocking - we just loop all route paths and attempt to stock all of
            // them
            for (ItemRoutePath routePath : routePaths) {

                // Restrict the maximum transfer amount for the route
                ITransferAmountLimiter routeTransferAmountLimiter = new ITransferAmountLimiter() {

                    @Override
                    public int getRemainingTransferAmount(ItemStack stack) {
                        return Math.min(checkTransferable(routePath, stack),
                                transferAmountLimiter.getRemainingTransferAmount(stack));
                    }

                    @Override
                    public void notifyItemTransferred(ItemStack stack) {
                        transfer(routePath, stack);
                        transferAmountLimiter.notifyItemTransferred(stack);
                    }

                    @Override
                    public boolean canTransferMoreItems() {
                        return checkAnyTransferable(routePath) &&
                                transferAmountLimiter.canTransferMoreItems();
                    }
                };

                if (!routeTransferAmountLimiter.canTransferMoreItems())
                    continue;

                ResourceHandler<ItemResource> neighbourHandler = routePath.getHandler(network.getLevel());
                if (neighbourHandler == null)
                    continue;

                CoverBehavior destinationPipeCover = routePath.getTargetPipe().getCoverContainer()
                        .getCoverAtSide(routePath.getTargetFacing());

                // Wrap the original item amount provider with route-specific filter
                GTTransferUtils.stockInventoryItems(sourceInventory, neighbourHandler,
                        routeTransferAmountLimiter, itemStack -> getItemKeepAmountViaRoute(
                                itemStack, destinationPipeCover, routePath, itemKeepAmountProvider));
            }
        } finally {
            network.setTransferringItem(false);
        }
    }

    private int getItemKeepAmountViaRoute(ItemStack itemStack,
                                          CoverBehavior destinationPipeCover,
                                          ItemRoutePath routePath,
                                          ToIntFunction<ItemStack> sourceItemKeepAmountProvider) {
        // Evaluate route filters
        if (!routePath.matchesFilters(itemStack))
            return 0;

        // Evaluate filter on destination item pipe (route filters do not include source/destination)
        if (destinationPipeCover != null) {
            var defaultHandler = new CustomItemStackHandler(1);
            defaultHandler.setStackInSlot(0, itemStack.copyWithCount(1));
            var itemHandler = destinationPipeCover.getItemHandlerCap(defaultHandler);

            // If cover returns null item handler, it disallows item transfer explicitly
            if (itemHandler == null)
                return 0;

            // Cover might prevent insertion of this particular item type, or restrict the amount
            // We ignore amount restrictions when stocking, so the only case that matters is item type being explicitly
            // disallowed
            if (itemHandler != defaultHandler && StackTransfer.extractItem(itemHandler, 0, 1, true).isEmpty())
                return 0;
        }

        // Evaluate the original item amount provider
        return sourceItemKeepAmountProvider.applyAsInt(itemStack);
    }

    private ItemStack handleInsert(ItemStack stack, TransactionContext tx, InsertionMode mode) {
        if (stack.isEmpty()) return stack;
        refreshNetwork();

        if (network == null || pipe == null || pipe.isRemoved() || (facing != null && pipe.isBlocked(facing)) ||
                network.isTransferringItem()) {
            return stack;
        }

        try {
            // Protect against recursive transfers via external item handlers
            network.setTransferringItem(true);

            CoverBehavior pipeCover = pipe.getCoverContainer().getCoverAtSide(facing);
            CoverBehavior tileCover = getCoverOnNeighbour(pipe.getBlockPos(), facing);
            ConveyorCover conveyor = null;

            // abort if there are two conveyors
            if (pipeCover instanceof ConveyorCover && tileCover instanceof ConveyorCover) return stack;

            if (pipeCover instanceof ConveyorCover pipeConveyor) conveyor = pipeConveyor;
            if (tileCover instanceof ConveyorCover tileConveyor) conveyor = tileConveyor;

            List<ItemRoutePath> routePaths = network.getNetData(pipe.getBlockPos(), facing, ItemRoutePathSet.FULL);
            if (routePaths.isEmpty()) return stack;
            List<ItemRoutePath> routePathsCopy = new ArrayList<>(routePaths);

            if (conveyor == null) return distributeHighestPriority(routePathsCopy, stack, tx, mode);

            return switch (conveyor.getDistributionMode()) {
                case INSERT_FIRST -> distributeHighestPriority(routePathsCopy, stack, tx, mode);
                case ROUND_ROBIN_GLOBAL -> distributeEqually(routePathsCopy, stack, tx, mode);
                case ROUND_ROBIN_PRIO -> distributeEquallyNoRestrictive(stack, tx, mode);
            };
        } finally {
            network.setTransferringItem(false);
        }
    }

    /**
     * Distributes items to handlers, attempting to fill handlers with a higher priority first
     */
    private ItemStack distributeHighestPriority(List<ItemRoutePath> routePaths, ItemStack stack, TransactionContext tx,
                                                InsertionMode mode) {
        return insertOrdered(routePaths, stack, tx, mode, false);
    }

    /// {@code trackFairness} records round-robin bookkeeping for the destination that ends up receiving items,
    /// so later calls keep rotating fairly.
    private ItemStack insertOrdered(List<ItemRoutePath> routePaths, ItemStack stack, TransactionContext tx,
                                    InsertionMode mode, boolean trackFairness) {
        for (ItemRoutePath inv : routePaths) {
            if (mode == InsertionMode.SPLIT) {
                stack = insertIntoTarget(inv, stack, tx, false);
                if (stack.isEmpty()) return ItemStack.EMPTY;
            } else {
                try (var bundle = Transaction.open(tx)) {
                    if (!insertIntoTarget(inv, stack, bundle, false).isEmpty()) continue;
                    if (trackFairness) transferTo(inv, stack);
                    bundle.commit();
                    return ItemStack.EMPTY;
                }
            }
        }
        return stack;
    }

    /////////////////////////////////////
    // *** DISTRIBUTION MODES ***//
    /////////////////////////////////////

    /**
     * Distributes items evenly to multiple handlers. Attempts to exclude handlers that are behind Restrictive Pipes,
     * unless no other routes are available.
     * Does not take in a list of routes, pulls a copy of the routes if it needs it
     *
     * @param stack    the {@link ItemStack} to insert
     * @param mode     see {@link InsertionMode}
     * @return any remaining items not inserted
     */
    private ItemStack distributeEquallyNoRestrictive(ItemStack stack, TransactionContext tx, InsertionMode mode) {
        // Round-robin distribute to all non-Restrictive destinations
        List<ItemRoutePath> routePathsNonRestrictedCopy = new ArrayList<>(
                network.getNetData(pipe.getBlockPos(), facing, ItemRoutePathSet.NONRESTRICTED));
        ItemStack remainsNonRestricted;
        if (routePathsNonRestrictedCopy.isEmpty()) {
            remainsNonRestricted = stack;
        } else {
            remainsNonRestricted = distributeEqually(routePathsNonRestrictedCopy, stack, tx, mode);
        }
        // if anything is left, distribute to Restrictive destinations
        if (!remainsNonRestricted.isEmpty()) {
            List<ItemRoutePath> routePathsRestrictiveCopy = new ArrayList<>(
                    network.getNetData(pipe.getBlockPos(), facing, ItemRoutePathSet.RESTRICTED));
            return distributeEqually(routePathsRestrictiveCopy, remainsNonRestricted, tx, mode);
        } else {
            return ItemStack.EMPTY;
        }
    }

    /**
     * Equally distributes items to all handlers.
     *
     * @param routePaths the inventories to insert to
     * @param stack      the {@link ItemStack} to insert
     * @return remainder
     */
    private ItemStack distributeEqually(List<ItemRoutePath> routePaths, ItemStack stack, TransactionContext tx,
                                        InsertionMode mode) {
        // Since atomic mode cannot split the given itemstack over multiple destinations, we just cycle the destinations
        // for it
        if (mode == InsertionMode.ATOMIC) {
            routePaths.sort(Comparator.comparingInt(inv -> didTransferTo(inv)));
            return insertOrdered(routePaths, stack, tx, InsertionMode.ATOMIC, true);
        }

        List<EnhancedRoundRobinData> transferred = new ArrayList<>();
        IntList steps = new IntArrayList();
        int min = Integer.MAX_VALUE;

        // find inventories that are not full and get the amount that was inserted in total
        for (ItemRoutePath inv : routePaths) {
            int ins;
            try (var trial = Transaction.open(tx)) {
                ins = stack.getCount() - insertIntoTarget(inv, stack, trial, true).getCount();
            }
            if (ins <= 0) continue;

            int didTransfer = didTransferTo(inv);
            EnhancedRoundRobinData data = new EnhancedRoundRobinData(inv, ins, didTransfer);
            transferred.add(data);

            min = Math.min(min, didTransfer);

            if (!steps.contains(didTransfer)) {
                steps.add(didTransfer);
            }
        }

        if (transferred.isEmpty() || steps.isEmpty()) {
            return stack;
        }

        if (min > 0 && min < Integer.MAX_VALUE) {
            pipe.trackTransfers(tx);
            // min is already multiplied by the transferred stacks' max size factors
            decrementBy(min);
        }

        transferred.sort(Comparator.comparingInt(data -> data.transferred));
        steps.sort(Integer::compare);

        if (transferred.get(0).transferred != steps.getInt(0)) {
            return stack;
        }

        int amount = stack.getCount();
        int c = amount / transferred.size();
        int m = amount % transferred.size();
        List<EnhancedRoundRobinData> transferredCopy = new ArrayList<>(transferred);
        int nextStep = steps.removeInt(0);

        // equally distribute items over all inventories
        // it takes into account how much was inserted in total
        // f.e. if inv1 has 2 inserted and inv2 has 6 inserted, it will first try to insert 4 into inv1 so that both
        // have 6 and then it will distribute the rest equally
        outer:
        while (amount > 0 && !transferredCopy.isEmpty()) {
            Iterator<EnhancedRoundRobinData> iterator = transferredCopy.iterator();
            while (iterator.hasNext()) {
                EnhancedRoundRobinData data = iterator.next();
                if (nextStep >= 0 && data.transferred >= nextStep)
                    break;

                int toInsert;
                if (nextStep <= 0) {
                    if (amount <= m) {
                        // break outer;
                        toInsert = 1;
                    } else {
                        toInsert = Math.min(c, amount);
                    }
                } else {
                    toInsert = Math.min(amount, nextStep - data.transferred);
                }
                if (data.toTransfer + toInsert >= data.maxInsertable) {
                    data.toTransfer = data.maxInsertable;
                    iterator.remove();
                } else {
                    data.toTransfer += toInsert;
                }

                data.transferred += toInsert;

                if ((amount -= toInsert) == 0) {
                    break outer;
                }
            }

            if (transferredCopy.isEmpty()) break;
            for (EnhancedRoundRobinData data : transferredCopy) {
                if (data.transferred < nextStep)
                    continue outer;
            }
            if (steps.isEmpty()) {
                if (nextStep >= 0) {
                    c = amount / transferredCopy.size();
                    m = amount % transferredCopy.size();
                    nextStep = -1;
                }
            } else {
                nextStep = steps.removeInt(0);
            }
        }

        int inserted = 0;

        // finally actually insert the item
        for (EnhancedRoundRobinData data : transferred) {
            if (data.toTransfer <= 0) continue;
            ItemStack toInsert = stack.copyWithCount(data.toTransfer);

            ItemStack ins = insertIntoTarget(data.routePath, toInsert, tx, false);
            int insCount = data.toTransfer - ins.getCount();

            inserted += insCount;
            if (insCount > 0) {
                transferTo(data.routePath, stack.copyWithCount(insCount));
            }
        }

        ItemStack remainder = stack.copy();
        remainder.shrink(inserted);
        return remainder;
    }

    /////////////////////////////////////
    // *** ENDPOINT INSERTION LOGIC ***//
    /////////////////////////////////////

    /// Insert items into a target inventory using the specified route
    private ItemStack insertIntoTarget(ItemRoutePath routePath, ItemStack stack, TransactionContext tx,
                                       boolean ignoreLimit) {
        int allowed = ignoreLimit ? stack.getCount() : checkTransferable(routePath, stack);
        if (allowed <= 0 || !routePath.matchesFilters(stack)) {
            return stack;
        }

        CoverBehavior pipeCover = routePath.getTargetPipe().getCoverContainer()
                .getCoverAtSide(routePath.getTargetFacing());
        CoverBehavior tileCover = routePath.getTargetCover(network.getLevel());

        if (pipeCover != null) {
            var defaultHandler = new CustomItemStackHandler(1);
            defaultHandler.setStackInSlot(0, stack.copy());
            var itemHandler = pipeCover.getItemHandlerCap(defaultHandler);
            if (itemHandler == null) return stack;
            if (itemHandler != defaultHandler) {
                try (var trial = Transaction.open(tx)) {
                    allowed = itemHandler.extract(0, ItemResource.of(stack), allowed, trial);
                }
                if (allowed <= 0) return stack;
            }
        }
        ResourceHandler<ItemResource> neighbourHandler = routePath.getHandler(network.getLevel());
        // the route outlives what was at its end
        if (neighbourHandler == null) return stack;
        if (pipeCover instanceof RobotArmCover robotArm && robotArm.getIo() == IO.OUT) {
            return insertOverRobotArm(routePath, neighbourHandler, robotArm, stack, tx, allowed, ignoreLimit);
        }
        if (tileCover instanceof RobotArmCover robotArm && robotArm.getIo() == IO.IN) {
            return insertOverRobotArm(routePath, neighbourHandler, robotArm, stack, tx, allowed, ignoreLimit);
        }

        return insertIntoDestination(routePath, neighbourHandler, stack, tx, allowed, ignoreLimit);
    }

    /// Insert into the actual destination
    private ItemStack insertIntoDestination(ItemRoutePath routePath, ResourceHandler<ItemResource> handler, ItemStack stack,
                                            TransactionContext tx, int allowed, boolean ignoreLimit) {
        int inserted = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack),
                Math.min(allowed, stack.getCount()), tx);
        if (inserted == 0) return stack;
        if (!ignoreLimit) {
            pipe.trackTransfers(tx);
            transfer(routePath, stack.copyWithCount(inserted));
        }
        return stack.copyWithCount(stack.getCount() - inserted);
    }

    /// Insert into a destination through a robot arm
    private ItemStack insertOverRobotArm(ItemRoutePath routePath, ResourceHandler<ItemResource> handler, RobotArmCover arm,
                                         ItemStack stack, TransactionContext tx, int allowed, boolean ignoreLimit) {
        int rate = arm.getFilterHandler().getFilter().supportsAmounts() ?
                arm.getFilterHandler().getFilter().testAmount(stack) : Integer.MAX_VALUE;
        int count;
        switch (arm.getTransferMode()) {
            case TRANSFER_ANY:
                return insertIntoDestination(routePath, handler, stack, tx, allowed, ignoreLimit);
            case KEEP_EXACT:
                if (rate == Integer.MAX_VALUE) {
                    rate = arm.getGlobalTransferLimit();
                }
                count = rate - countStack(handler, stack, arm);
                if (count <= 0) return stack;

                count = Math.min(allowed, Math.min(stack.getCount(), count));
                return insertIntoDestination(routePath, handler, stack, tx, count, ignoreLimit);
            case TRANSFER_EXACT:
                if (rate == Integer.MAX_VALUE) rate = arm.getGlobalTransferLimit();
                if (rate <= 0 || stack.getCount() < rate) return stack;
                if ((long) allowed + arm.getBuffer() < rate) {
                    arm.setBuffer(allowed + arm.getBuffer(), tx);
                    return stack;
                }
                try (var exact = Transaction.open(tx)) {
                    var remainder = insertIntoDestination(routePath, handler, stack, exact, rate, ignoreLimit);
                    if (remainder.getCount() != stack.getCount() - rate) return stack;
                    arm.setBuffer(0, exact);
                    exact.commit();
                    return remainder;
                }
        }
        return stack;
    }

    public static int countStack(ResourceHandler<ItemResource> handler, ItemStack stack, RobotArmCover arm) {
        if (arm == null) return 0;
        int count = 0;
        Filter<ItemStack> filter = arm.getFilterHandler().getFilter();
        boolean ignoreNBT = filter instanceof SimpleItemFilter simple && simple.isIgnoreNbt();
        for (int i = 0; i < handler.size(); i++) {
            ItemStack slot = ItemUtil.getStack(handler, i);
            if (slot.isEmpty()) continue;
            if (ignoreNBT && !ItemStack.isSameItem(stack, slot)) continue;
            if (!ignoreNBT && !SpoilUtils.isSameItemSameComponentsIgnoringSpoilable(stack, slot)) continue;
            if (arm.getFilterHandler().getFilter().test(slot)) {
                count += slot.getCount();
            }
        }
        return count;
    }

    public CoverBehavior getCoverOnNeighbour(BlockPos pos, Direction handlerFacing) {
        var level = pipe.getLevel();
        if (level == null || handlerFacing == null) return null;
        BlockEntity tile = pipe.getLevel().getBlockEntity(pos.relative(handlerFacing));
        if (tile == null) return null;

        ICoverable coverable = GTCapabilityHelper.getCoverable(pipe.getLevel(), pos.relative(handlerFacing),
                handlerFacing.getOpposite());
        if (coverable == null) return null;
        return coverable.getCoverAtSide(handlerFacing.getOpposite());
    }

    private boolean checkAnyTransferable(ItemRoutePath routePath) {
        int max = Math.round(routePath.getProperties().getTransferRate() * Item.DEFAULT_MAX_STACK_SIZE);
        return max > pipe.getTransferredItemCount();
    }

    private int checkTransferable(ItemRoutePath routePath, ItemStack stack) {
        int max = Math.round(routePath.getProperties().getTransferRate() * Item.DEFAULT_MAX_STACK_SIZE);
        int remaining = max - pipe.getTransferredItemCount();
        if (remaining <= 0) return 0;
        // Allow a slow pipe to pass at least one non-stackable item and charge its full weight.
        return Math.min(stack.getCount(), Math.ceilDiv(remaining, itemWeight(stack)));
    }

    private static int itemWeight(ItemStack stack) {
        return Math.max(1, Item.DEFAULT_MAX_STACK_SIZE / stack.getMaxStackSize());
    }

    private void transfer(ItemRoutePath routePath, ItemStack stack) {
        pipe.getTransferredItems().addTo(routePath, stack.getCount() * itemWeight(stack));
    }

    private void transferTo(ItemRoutePath handler, ItemStack stack) {
        pipe.getTransferredGlobalRoundRobin().addTo(handler.toFacingPos(), stack.getCount() * itemWeight(stack));
    }

    private int didTransferTo(ItemRoutePath handler) {
        return pipe.getTransferredGlobalRoundRobin().getInt(handler.toFacingPos());
    }

    private void decrementBy(int amount) {
        for (var entry : pipe.getTransferredGlobalRoundRobin().object2IntEntrySet()) {
            entry.setValue(entry.getIntValue() - amount);
        }
    }

    private enum InsertionMode {
        /** Stack being inserted can be split over multiple destinations */
        SPLIT,
        /**
         * The inserted stack should be treated as one logical item, and should not be split over multiple destinations,
         * or partially inserted
         */
        ATOMIC
    }

    private static class EnhancedRoundRobinData {

        private final ItemRoutePath routePath;
        private final int maxInsertable;
        private int transferred;
        private int toTransfer = 0;

        private EnhancedRoundRobinData(ItemRoutePath routePath, int maxInsertable, int transferred) {
            this.maxInsertable = maxInsertable;
            this.transferred = transferred;
            this.routePath = routePath;
        }
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int index) {
        return 0;
    }

    @Override
    public int extract(int index, ItemResource item, int amount, TransactionContext tx) {
        return 0;
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource item) {
        return Item.DEFAULT_MAX_STACK_SIZE;
    }

    @Override
    public boolean isValid(int index, ItemResource item) {
        return true;
    }
}
