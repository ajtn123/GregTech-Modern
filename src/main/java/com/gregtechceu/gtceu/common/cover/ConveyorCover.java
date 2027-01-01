package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.*;
import com.gregtechceu.gtceu.api.cover.filter.Filter;
import com.gregtechceu.gtceu.api.cover.filter.FilterHandler;
import com.gregtechceu.gtceu.api.machine.ConditionalSubscriptionHandler;
import com.gregtechceu.gtceu.api.sync_system.annotations.RerenderOnChanged;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.api.transfer.item.ItemHandlerDelegate;
import com.gregtechceu.gtceu.common.blockentity.ItemPipeBlockEntity;
import com.gregtechceu.gtceu.common.cover.data.DistributionMode;
import com.gregtechceu.gtceu.common.cover.data.ManualIOMode;
import com.gregtechceu.gtceu.common.mui.GTMuiCoverUtil;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.ItemStackHashStrategy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.*;
import brachy.modularui.widgets.layout.Flow;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import java.util.List;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@NullMarked
public class ConveyorCover extends CoverBehavior implements IIOCover, IMuiCover, IControllable {

    // 8 32 128 512 1024
    public static final Int2IntFunction CONVEYOR_SCALING = tier -> 2 * (int) Math.pow(4, Math.min(tier, GTValues.LuV));

    public final int tier;
    public final int maxItemTransferRate;
    @SaveField
    @Getter
    protected int transferRate;
    @SaveField
    @SyncToClient
    @Getter
    @RerenderOnChanged
    protected IO io;
    @Setter
    @SaveField
    @Getter
    protected DistributionMode distributionMode;
    @Setter
    @SaveField
    @Getter
    protected ManualIOMode manualIOMode = ManualIOMode.DISABLED;
    @SaveField
    @SyncToClient
    @Getter
    protected boolean isWorkingEnabled = true;
    protected int itemsLeftToTransferLastSecond;

    @SaveField
    @SyncToClient
    @Getter
    protected final FilterHandler<ItemStack> filterHandler;
    protected final ConditionalSubscriptionHandler subscriptionHandler;

    public ConveyorCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide, int tier,
                         int maxTransferRate) {
        super(definition, coverHolder, attachedSide);
        this.tier = tier;
        this.maxItemTransferRate = maxTransferRate;
        this.transferRate = maxItemTransferRate;
        this.itemsLeftToTransferLastSecond = transferRate;
        this.io = IO.OUT;
        this.distributionMode = DistributionMode.INSERT_FIRST;

        subscriptionHandler = new ConditionalSubscriptionHandler(coverHolder, this::update, this::isSubscriptionActive);
        filterHandler = new FilterHandler<>(this, ItemStack.class)
                .onFilterLoaded(f -> configureFilter())
                .onFilterUpdated(f -> configureFilter())
                .onFilterRemoved(this::configureFilter);
    }

    public ConveyorCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide, int tier) {
        this(definition, coverHolder, attachedSide, tier, CONVEYOR_SCALING.applyAsInt(tier));
    }

    protected boolean isSubscriptionActive() {
        return isWorkingEnabled() && getAdjacentItemHandler() != null;
    }

    protected @Nullable ResourceHandler<ItemResource> getOwnItemHandler() {
        return coverHolder.getItemHandlerCap(attachedSide, false);
    }

    protected @Nullable ResourceHandler<ItemResource> getAdjacentItemHandler() {
        return GTTransferUtils.getAdjacentItemHandler(coverHolder.getLevel(), coverHolder.getBlockPos(), attachedSide)
                .orElse(null);
    }

    //////////////////////////////////////
    // ***** Initialization ******//
    //////////////////////////////////////

    @Override
    public boolean canAttach() {
        return super.canAttach() && getOwnItemHandler() != null;
    }

    public void setTransferRate(int transferRate) {
        this.transferRate = Mth.clamp(transferRate, 1, maxItemTransferRate);
    }

    public void setIo(IO io) {
        if (io == IO.IN || io == IO.OUT) {
            this.io = io;
        }
        subscriptionHandler.updateSubscription();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        subscriptionHandler.initialize(coverHolder.getLevel());
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
        subscriptionHandler.unsubscribe();
    }

    @Override
    public List<ItemStack> getAdditionalDrops() {
        var list = super.getAdditionalDrops();
        if (!filterHandler.getFilterItem().isEmpty()) {
            list.add(filterHandler.getFilterItem());
        }
        return list;
    }

    //////////////////////////////////////
    // ***** Transfer Logic *****//
    //////////////////////////////////////

    @Override
    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        subscriptionHandler.updateSubscription();
    }

    @Override
    public void setWorkingEnabled(boolean isWorkingAllowed) {
        if (this.isWorkingEnabled != isWorkingAllowed) {
            this.isWorkingEnabled = isWorkingAllowed;
            subscriptionHandler.updateSubscription();
        }
    }

    protected void update() {
        long timer = coverHolder.getOffsetTimer();
        if (timer % 5 == 0) {
            if (itemsLeftToTransferLastSecond > 0) {
                var adjacent = getAdjacentItemHandler();
                var self = getOwnItemHandler();

                if (adjacent != null && self != null) {
                    int totalTransferred = switch (io) {
                        case IN -> doTransferItems(adjacent, self, itemsLeftToTransferLastSecond);
                        case OUT -> doTransferItems(self, adjacent, itemsLeftToTransferLastSecond);
                        default -> 0;
                    };
                    this.itemsLeftToTransferLastSecond -= totalTransferred;
                }
            }
            if (timer % 20 == 0) {
                this.itemsLeftToTransferLastSecond = transferRate;
            }
            subscriptionHandler.updateSubscription();
        }
    }

    protected int doTransferItems(ResourceHandler<ItemResource> sourceInventory, ResourceHandler<ItemResource> targetInventory, int maxTransferAmount) {
        return moveInventoryItems(sourceInventory, targetInventory, maxTransferAmount);
    }

    protected int moveInventoryItems(ResourceHandler<ItemResource> sourceInventory, ResourceHandler<ItemResource> targetInventory,
                                     int maxTransferAmount) {
        if (sourceInventory == targetInventory || maxTransferAmount <= 0) return 0;
        return ResourceHandlerUtil.moveStacking(sourceInventory, targetInventory,
                item -> filterHandler.test(item.toStack(1)), maxTransferAmount, null);
    }

    protected static boolean moveInventoryItemsExact(ResourceHandler<ItemResource> sourceInventory,
                                                     ResourceHandler<ItemResource> targetInventory, TypeItemInfo itemInfo) {
        if (sourceInventory == targetInventory || itemInfo.totalCount <= 0) return false;
        var item = ItemResource.of(itemInfo.itemStack);
        try (var tx = Transaction.openRoot()) {
            int remaining = itemInfo.totalCount;
            for (int i = 0; i < itemInfo.slots.size() && remaining > 0; i++) {
                remaining -= sourceInventory.extract(itemInfo.slots.getInt(i), item, remaining, tx);
            }
            if (remaining != 0 ||
                    GTTransferUtils.insertBundle(targetInventory, item, itemInfo.totalCount, tx) != itemInfo.totalCount) {
                return false;
            }
            tx.commit();
            return true;
        }
    }

    protected Map<ItemStack, TypeItemInfo> countInventoryItemsByType(ResourceHandler<ItemResource> inventory) {
        Filter<ItemStack> filter = filterHandler.getFilter();
        Map<ItemStack, TypeItemInfo> result = new Object2ObjectOpenCustomHashMap<>(
                ItemStackHashStrategy.comparingAllButCount());

        for (int srcIndex = 0; srcIndex < inventory.size(); srcIndex++) {
            ItemStack itemStack = ItemUtil.getStack(inventory, srcIndex);
            if (itemStack.isEmpty() || !filter.test(itemStack)) {
                continue;
            }

            var itemInfo = result.computeIfAbsent(itemStack, s -> new TypeItemInfo(s, new IntArrayList(), 0));

            itemInfo.totalCount += itemStack.getCount();
            itemInfo.slots.add(srcIndex);
        }

        return result;
    }

    @AllArgsConstructor
    protected static class TypeItemInfo {

        public final ItemStack itemStack;
        public final IntList slots;
        public int totalCount;
    }

    public boolean shouldRespectDistributionMode() {
        return ((io == IO.IN) ?
                (coverHolder.getLevel().getBlockEntity(coverHolder.getBlockPos()) instanceof ItemPipeBlockEntity) :
                (coverHolder.getLevel().getBlockEntity(coverHolder.getBlockPos()
                        .relative(attachedSide)) instanceof ItemPipeBlockEntity));
    }

    //////////////////////////////////////
    // *********** GUI ***********//
    //////////////////////////////////////

    @Override
    public void createCoverUIRows(Flow column, SidedPosGuiData data, PanelSyncManager syncManager,
                                  UISettings settings) {
        EnumSyncValue<ManualIOMode> manualMode = new EnumSyncValue<>(ManualIOMode.class,
                this::getManualIOMode, this::setManualIOMode).allowC2S();

        EnumSyncValue<DistributionMode> distMode = new EnumSyncValue<>(DistributionMode.class,
                this::getDistributionMode, this::setDistributionMode).allowC2S();

        IntSyncValue transferRate = new IntSyncValue(this::getTransferRate, this::setTransferRate).allowC2S();
        EnumSyncValue<IO> ioSync = new EnumSyncValue<>(IO.class, this::getIo, this::setIo).allowC2S();

        syncManager.syncValue("io", ioSync);
        syncManager.syncValue("manualMode", manualMode);
        syncManager.syncValue("distribution", distMode);
        syncManager.syncValue("throughput", transferRate);

        if (createThroughputRow()) {
            column.child(GTMuiWidgets.createIntInputWithButtons(transferRate, () -> 1, () -> maxItemTransferRate));
        }

        if (createFilterRow()) {
            column.child(Flow.row()
                    .coverChildrenHeight()
                    .widthRel(1.0f)
                    .child(GTMuiWidgets.createIOCycleButton(ioSync, false).left(0))
                    .child(Text.comp(Component.translatable(IO.getTitle())).asWidget().verticalCenter().rightRel(0.f)));
            column.child(GTMuiWidgets.createFilterRow(filterHandler, data, syncManager, settings));
        }

        if (createDistributionModeRow()) {
            GTMuiCoverUtil.addDistributionModeRow(column, distMode);
        }
        if (createManualIOModeRow()) {
            GTMuiCoverUtil.addManualIORow(column, manualMode);
        }
    }

    protected boolean createThroughputRow() {
        return true;
    }

    protected boolean createFilterRow() {
        return true;
    }

    protected boolean createConveyorIORow() {
        return true;
    }

    protected boolean createDistributionModeRow() {
        return true;
    }

    protected boolean createManualIOModeRow() {
        return true;
    }

    protected void configureFilter() {
        // Do nothing in the base implementation. This is intended to be overridden by subclasses.
    }

    /////////////////////////////////////
    // *** CAPABILITY OVERRIDE ***//
    /////////////////////////////////////

    private @Nullable ItemHandlerDelegate itemHandlerWrapper;

    @Nullable
    @Override
    public ResourceHandler<ItemResource> getItemHandlerCap(@Nullable ResourceHandler<ItemResource> defaultValue) {
        if (defaultValue == null) {
            return null;
        }
        if (itemHandlerWrapper == null || itemHandlerWrapper.getDelegate() != defaultValue) {
            this.itemHandlerWrapper = new ItemHandlerDelegate(defaultValue,
                    (resource, amount) -> allows(IO.OUT, resource.toStack(amount)),
                    (resource, amount) -> allows(IO.IN, resource.toStack(amount)));
        }
        return itemHandlerWrapper;
    }

    private boolean allows(IO reverse, ItemStack stack) {
        if (io == reverse) {
            if (manualIOMode == ManualIOMode.DISABLED) return false;
            if (manualIOMode == ManualIOMode.UNFILTERED) return true;
        }
        return filterHandler.test(stack);
    }

    @Override
    public void copyConfig(CompoundTag tag) {
        tag.putInt("transferRate", getTransferRate());
        tag.putInt("io", getIo().ordinal());
        tag.putInt("distributionMode", getDistributionMode().ordinal());
        tag.putInt("manualIO", getManualIOMode().ordinal());
        tag.put("filter", GTUtil.saveItemStack(filterHandler.getFilterItem(), coverHolder.getLevel().registryAccess()));
    }

    @Override
    public void pasteConfig(ServerPlayer player, CompoundTag tag) {
        setTransferRate(tag.getIntOr("transferRate", 0));
        setIo(IO.values()[tag.getIntOr("io", 0)]);
        setDistributionMode(DistributionMode.values()[tag.getIntOr("distributionMode", 0)]);
        setManualIOMode(ManualIOMode.values()[tag.getIntOr("manualIO", 0)]);
        filterHandler.setFilterItem(GTUtil.loadItemStack(coverHolder.getLevel().registryAccess(), tag.getCompoundOrEmpty("filter")));
        super.pasteConfig(player, tag);
    }
}
