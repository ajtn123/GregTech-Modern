package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.item.datacomponents.LargeItemContent;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.TieredMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.api.transfer.item.ItemInventory;
import com.gregtechceu.gtceu.api.transfer.resource.TransferJournal;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.utils.*;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.*;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.PhantomItemSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public class QuantumChestMachine extends TieredMachine implements IControllable,
                                 IMuiMachine {

    /**
     * Sourced from FunctionalStorage's
     * <a
     * href=https://github.com/Buuz135/FunctionalStorage/blob/1.21/src/main/java/com/buuz135/functionalstorage/block/tile/ItemControllableDrawerTile.java>
     * ItemControllerDrawerTile</a>
     */
    public static final Object2LongOpenHashMap<UUID> INTERACTION_LOGGER = new Object2LongOpenHashMap<>();

    @SaveField
    @Getter
    @Setter
    private boolean isVoiding;

    @Getter
    private final long maxAmount;
    protected final ItemCache cache;
    private final StorageInteraction interaction = new StorageInteraction();
    @SyncToClient
    @SaveField
    private final CustomItemStackHandler lockedItem;

    @Getter
    @SyncToClient
    @SaveField
    protected ItemStack stored = ItemStack.EMPTY;
    @Getter
    @SyncToClient
    @SaveField
    protected long storedAmount = 0;

    @SaveField
    @SyncToClient
    public final AutoOutputTrait autoOutput;

    public QuantumChestMachine(BlockEntityCreationInfo info, int tier, long maxAmount) {
        super(info, tier);
        this.maxAmount = maxAmount;
        this.cache = attachTrait(createCacheItemHandler());
        this.lockedItem = new CustomItemStackHandler();
        this.autoOutput = attachTrait(AutoOutputTrait.ofItems(cache));
        lockedItem.setOnContentsChanged(() -> syncDataHolder.markClientSyncFieldDirty("lockedItem"));
    }

    //////////////////////////////////////
    // ***** Initialization ******//
    //////////////////////////////////////

    protected ItemCache createCacheItemHandler() {
        return new ItemCache();
    }

    protected void onItemChanged() {
        if (!isRemote()) {
            syncDataHolder.markClientSyncFieldDirty("storedAmount");
            syncDataHolder.markClientSyncFieldDirty("stored");
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        LargeItemContent storage = componentInput.getOrDefault(GTDataComponents.LARGE_ITEM_CONTENT,
                LargeItemContent.EMPTY);
        stored = storage.stored();
        storedAmount = storage.amount();
    }

    @Override
    public void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!stored.isEmpty())
            components.set(GTDataComponents.LARGE_ITEM_CONTENT, new LargeItemContent(stored, storedAmount));
    }

    //////////////////////////////////////
    // ****** Capability ********//
    //////////////////////////////////////

    @Override
    public @Nullable ResourceHandler<ItemResource> getItemHandlerCap(@Nullable Direction side, boolean useCoverCapability) {
        if (side == getFrontFacing()) {
            return null;
        }
        return super.getItemHandlerCap(side, useCoverCapability);
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> getFluidHandlerCap(@Nullable Direction side, boolean useCoverCapability) {
        if (side == getFrontFacing()) {
            return null;
        }
        return super.getFluidHandlerCap(side, useCoverCapability);
    }

    //////////////////////////////////////
    // ******* Auto Output *******//
    //////////////////////////////////////

    @Override
    public boolean isWorkingEnabled() {
        return autoOutput.isAutoOutputItems();
    }

    @Override
    public void setWorkingEnabled(boolean isWorkingAllowed) {
        autoOutput.setAllowAutoOutputItems(isWorkingAllowed);
    }

    //////////////////////////////////////
    // ******* Interaction *******//
    //////////////////////////////////////

    @Override
    public InteractionResult onUseWithItem(ExtendedUseOnContext context) {
        if (StorageInteraction.isDrawerMode()) {
            if (context.getToolType().isEmpty()) {
                var result = onDrawerUse(context);
                if (result != InteractionResult.PASS) return result;
            }
            return super.onUseWithItem(context);
        }
        if (context.getClickedFace() == getFrontFacing() && !isRemote()) {
            var hit = context.getHitResult();

            var aabb = new AABB(hit.getBlockPos()).deflate(0.12);
            var hitVector = hit.getLocation().relative(getFrontFacing(), -0.5);
            if (!aabb.contains(hitVector)) return InteractionResult.PASS;

            var held = context.getItemInHand();
            var player = context.getPlayer();

            if (cache.canInsert(held)) { // push
                var remaining = cache.insertItem(0, held, false);
                player.setItemInHand(InteractionHand.MAIN_HAND, remaining);
                return InteractionResult.SUCCESS;
            } else if (isDoubleHit(player.getUUID())) {
                for (var stack : player.getInventory().getNonEquipmentItems()) {
                    if (!stack.isEmpty() && cache.canInsert(stack)) {
                        stack.setCount(cache.insertItem(0, stack, false).getCount());
                    }
                }
            }
            INTERACTION_LOGGER.put(player.getUUID(), System.currentTimeMillis());
            return InteractionResult.SUCCESS;

        }

        return super.onUseWithItem(context);
    }

    @Override
    public InteractionResult onUse(ExtendedUseOnContext context) {
        if (StorageInteraction.isDrawerMode()) {
            var result = onDrawerUse(context);
            if (result != InteractionResult.PASS) return result;
        }
        return super.onUse(context);
    }

    /**
     * GTO drawer mode: right-clicking the display inserts the held stack, and a quick second click also inserts every
     * matching stack from the inventory.
     */
    private InteractionResult onDrawerUse(ExtendedUseOnContext context) {
        if (!StorageInteraction.isDisplayHit(getBlockPos(), getFrontFacing(), context.getHitResult())) {
            return InteractionResult.PASS;
        }
        if (isRemote()) return InteractionResult.SUCCESS;
        var player = context.getPlayer();
        var hand = context.getHand();
        boolean repeated = interaction.recordUse(player.getUUID(), hand, getLevel().getGameTime());
        var held = player.getItemInHand(hand);
        if (!held.isEmpty() && cache.canInsert(held)) {
            player.setItemInHand(hand, cache.insertItem(0, held, false));
        }
        if (repeated && !stored.isEmpty()) {
            for (var stack : player.getInventory().getNonEquipmentItems()) {
                if (ItemStack.isSameItemSameComponents(stack, stored) && cache.canInsert(stack)) {
                    stack.setCount(cache.insertItem(0, stack, false).getCount());
                }
            }
        }
        player.getInventory().setChanged();
        return InteractionResult.SUCCESS;
    }

    private static boolean isDoubleHit(UUID uuid) {
        return (System.currentTimeMillis() - INTERACTION_LOGGER.getLong(uuid)) < 300;
    }

    @Override
    public boolean onLeftClick(Player player, InteractionHand hand,
                               @Nullable Direction direction) {
        if (StorageInteraction.isDrawerMode()) {
            return onDrawerLeftClick(player, hand, direction) || super.onLeftClick(player, hand, direction);
        }
        if (direction == getFrontFacing() && !isRemote()) {
            if (GTToolType.WRENCH.matchTags.stream().anyMatch(player.getItemInHand(hand)::is)) return false;
            if (!stored.isEmpty()) { // pull
                var drained = cache.extractItem(0, player.isShiftKeyDown() ? stored.getMaxStackSize() : 1, false);
                if (!drained.isEmpty()) {
                    if (!player.addItem(drained)) {
                        Block.popResourceFromFace(getLevel(), getBlockPos(), getFrontFacing(), drained);
                    }
                }
            }
        }
        return super.onLeftClick(player, hand, direction);
    }

    /**
     * GTO drawer mode: left-clicking the display extracts one item, or a stack while sneaking. Holding the click
     * repeats it every few ticks. Cancels the click on both sides so the block takes no break progress.
     */
    private boolean onDrawerLeftClick(Player player, InteractionHand hand, @Nullable Direction direction) {
        if (direction != getFrontFacing() || GTToolType.WRENCH.matchTags.stream().anyMatch(player.getItemInHand(hand)::is) ||
                !StorageInteraction.isLookingAtDisplay(player, getBlockPos(), getFrontFacing())) {
            return false;
        }
        if (!isRemote() && !stored.isEmpty() && interaction.claimExtraction(getLevel().getGameTime())) {
            var drained = cache.extractItem(0, player.isShiftKeyDown() ? stored.getMaxStackSize() : 1, false);
            if (!drained.isEmpty() && !player.addItem(drained)) {
                Block.popResourceFromFace(getLevel(), getBlockPos(), getFrontFacing(), drained);
            }
        }
        return true;
    }

    public boolean isLocked() {
        return !lockedItem.getStackInSlot(0).isEmpty();
    }

    protected void setLocked(boolean locked) {
        if (!stored.isEmpty() && locked) {
            var copied = stored.copyWithCount(1);
            lockedItem.setStackInSlot(0, copied);
        } else if (!locked) {
            lockedItem.setStackInSlot(0, ItemStack.EMPTY);
        }
    }

    public ItemStack getLockedItem() {
        return lockedItem.getStackInSlot(0);
    }

    //////////////////////////////////////
    // *********** GUI ***********//
    //////////////////////////////////////

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        LongSyncValue itemSyncer = new LongSyncValue(this::getStoredAmount, (ignored) -> {});
        syncManager.syncValue("item_amount", itemSyncer);
        // SlotGroup group = new SlotGroup("item_inv", 1, 0, true);

        mainWidget
                .child(new ParentWidget<>()
                        .background(GTGuiTextures.DISPLAY)
                        .size(90, 63)
                        .center()
                        .child(Text.lang("gtceu.machine.quantum_chest.items_stored").asWidget()
                                .color(0xffffff)
                                .margin(8, 0, 8, 0))
                        .child(Text.dynamic(
                                () -> Component.literal(
                                        FormattingUtil.formatNumbers(itemSyncer.getLongValue()))
                                        .withStyle(ChatFormatting.WHITE))
                                .asWidget()
                                .margin(8, 0, 18, 0))
                        .child(Flow.row()
                                .margin(4, 0, 41, 0)
                                .coverChildren()
                                .child(GTMuiWidgets.createAutoOutputItemButton(autoOutput))
                                .child(GTMuiWidgets.createToggleButton(this::isLocked, this::setLocked,
                                        GTGuiTextures.BUTTON_LOCK, "gtceu.gui.item_lock.tooltip"))
                                .child(GTMuiWidgets.createToggleButton(this::isVoiding, this::setVoiding,
                                        GTGuiTextures.BUTTON_VOID, "gtceu.gui.item_voiding_partial.tooltip")))
                        .child(Flow.column()
                                .margin(68, 0, 15, 0)
                                .coverChildren()
                                .child(createItemSlot(syncManager))
                                .child(createPhantomLockeditemSlot(syncManager)))

                );
    }

    private IWidget createItemSlot(PanelSyncManager syncManager) {
        ItemSlotSyncHandler slot = new ItemSlotSyncHandler(new ModularSlot(cache, 0)
                .ignoreMaxStackSize(true)
                .slotGroup(new SlotGroup("stored", 1, true)));
        syncManager.syncValue("stored", 1, slot);

        return new ItemSlot().syncHandler("stored", 1);
    }

    private IWidget createPhantomLockeditemSlot(PanelSyncManager syncManager) {
        lockedItem.setOnContentsChanged(() -> lockedItem.getStackInSlot(0).setCount(1));
        PhantomItemSlotSyncHandler lockSlot = new PhantomItemSlotSyncHandler(new ModularSlot(lockedItem, 0).filter(
                stack -> stored.isEmpty() || ItemStack.isSameItemSameComponents(stack, stored)));

        syncManager.syncValue("lock", lockSlot);
        return new PhantomItemSlot().syncHandler("lock");
    }

    //////////////////////////////////////
    // ******* Rendering ********//
    //////////////////////////////////////
    @Override
    public @Nullable UITexture sideTips(Player player, BlockPos pos, BlockState state, Set<GTToolType> toolTypes,
                                        ItemStack held, Direction side) {
        if (toolTypes.contains(GTToolType.SOFT_MALLET)) {
            if (side == getFrontFacing()) return null;
        }
        return super.sideTips(player, pos, state, toolTypes, held, side);
    }

    protected class ItemCache extends MachineTrait implements ItemInventory {

        private final Predicate<ItemStack> filter = i -> !isLocked() ||
                ItemStack.isSameItemSameComponents(i, getLockedItem());

        private final TransferJournal<LargeItemContent> changes = new TransferJournal<>(
                () -> new LargeItemContent(stored, storedAmount), snapshot -> {
                    stored = snapshot.stored();
                    storedAmount = snapshot.amount();
                }, QuantumChestMachine.this::onItemChanged);

        @Override
        public int size() {
            return 1;
        }

        @Override
        public ItemResource getResource(int index) {
            return ItemResource.of(stored);
        }

        @Override
        public long getAmountAsLong(int index) {
            return storedAmount;
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return maxAmount;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.isEmpty() || filter.test(resource.toStack(1));
        }

        @Override
        public void set(int index, ItemResource resource, int amount) {
            stored = amount == 0 ? ItemStack.EMPTY : resource.toStack(1);
            storedAmount = amount;
            onItemChanged();
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext tx) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if ((!stored.isEmpty() && !resource.matches(stored)) || !isValid(index, resource)) return 0;
            int inserted = (int) Math.min(amount, Math.max(0L, maxAmount - storedAmount));
            if (inserted > 0) {
                changes.updateSnapshots(tx);
                if (stored.isEmpty()) stored = resource.toStack(1);
                storedAmount += inserted;
            }
            return isVoiding ? amount : inserted;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext tx) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (!resource.matches(stored)) return 0;
            int taken = (int) Math.min(storedAmount, amount);
            if (taken > 0) {
                changes.updateSnapshots(tx);
                storedAmount -= taken;
                if (storedAmount == 0) stored = ItemStack.EMPTY;
            }
            return taken;
        }

        public void exportToNearby(Direction... facings) {
            if (stored.isEmpty()) return;
            var level = getMachine().getLevel();
            var pos = getMachine().getBlockPos();
            for (Direction facing : facings) {
                var filter = getMachine().getItemCapFilter(facing, IO.OUT);
                GTTransferUtils.getAdjacentItemHandler(level, pos, facing)
                        .ifPresent(adj -> GTTransferUtils.transferItemsFiltered(this, adj, filter));
            }
        }

        public boolean canInsert(ItemStack stack) {
            return filter.test(stack) && (insertItem(0, stack, true).getCount() != stack.getCount());
        }
    }
}
