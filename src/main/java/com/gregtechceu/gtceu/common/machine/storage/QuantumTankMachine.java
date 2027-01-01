package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.item.datacomponents.LargeFluidContent;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.*;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.api.transfer.fluid.FluidInventory;
import com.gregtechceu.gtceu.api.transfer.resource.TransferJournal;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.FluidSlotSyncHandler;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.SyncHandlers;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.FluidSlot;
import it.unimi.dsi.fastutil.objects.Object2LongArrayMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class QuantumTankMachine extends TieredMachine implements IControllable,
                                IMuiMachine {

    public static Object2LongMap<MachineDefinition> TANK_CAPACITY = new Object2LongArrayMap<>();

    @SaveField
    @Getter
    @Setter
    private boolean isVoiding;

    @Getter
    private final long maxAmount;
    protected final FluidCache cache;
    private final StorageInteraction interaction = new StorageInteraction();
    @SyncToClient
    @SaveField
    private final CustomFluidTank lockedFluid;

    @Getter
    @SyncToClient
    @SaveField
    protected FluidStack stored = FluidStack.EMPTY;
    @Getter
    @SyncToClient
    @SaveField
    protected long storedAmount = 0;

    @SaveField
    @SyncToClient
    public final AutoOutputTrait autoOutput;

    public QuantumTankMachine(BlockEntityCreationInfo info, int tier, long maxAmount) {
        super(info, tier);
        this.maxAmount = maxAmount;
        this.cache = attachTrait(createCacheFluidHandler());
        this.lockedFluid = new CustomFluidTank(1000);
        this.autoOutput = attachTrait(AutoOutputTrait.ofFluids(cache));
    }

    //////////////////////////////////////
    // ***** Initialization ******//
    //////////////////////////////////////

    protected FluidCache createCacheFluidHandler() {
        return new FluidCache();
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        LargeFluidContent storage = componentInput.get(GTDataComponents.LARGE_FLUID_CONTENT);
        if (storage != null) {
            stored = storage.stored();
            storedAmount = storage.amount();
        }
    }

    @Override
    public void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!stored.isEmpty() && storedAmount != 0)
            components.set(GTDataComponents.LARGE_FLUID_CONTENT, new LargeFluidContent(stored, storedAmount));
    }

    protected void onFluidChanged() {
        if (!isRemote()) {
            syncDataHolder.markClientSyncFieldDirty("storedAmount");
            syncDataHolder.markClientSyncFieldDirty("stored");
        }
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

    @Override
    public boolean isWorkingEnabled() {
        return autoOutput.isAutoOutputFluids();
    }

    @Override
    public void setWorkingEnabled(boolean isWorkingAllowed) {
        autoOutput.setAllowAutoOutputFluids(isWorkingAllowed);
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
        if (context.getClickedFace() == getFrontFacing() &&
                GTCapabilityHelper.getFluidHandlerItem(context.getItemInHand()) != null) {
            if (isRemote()) {
                return InteractionResult.SUCCESS;
            }
            if (FluidUtil.interactWithFluidHandler(context.getPlayer(), context.getHand(), getBlockPos(), cache, null)) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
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
     * GTO drawer mode: right-clicking the display empties one held fluid container into the tank. A quick second
     * click empties the whole held stack and every other fluid container in the inventory.
     */
    private InteractionResult onDrawerUse(ExtendedUseOnContext context) {
        if (!StorageInteraction.isDisplayHit(getBlockPos(), getFrontFacing(), context.getHitResult())) {
            return InteractionResult.PASS;
        }
        if (isRemote()) return InteractionResult.SUCCESS;
        var player = context.getPlayer();
        var hand = context.getHand();
        boolean repeated = interaction.recordUse(player.getUUID(), hand, getLevel().getGameTime());
        var inventory = StorageInteraction.inventory(player);
        var held = player.getItemInHand(hand);
        player.setItemInHand(hand, StorageInteraction.transferContainers(held, cache, inventory, player,
                repeated ? held.getCount() : 1, false));
        if (repeated && !stored.isEmpty()) {
            var items = player.getInventory().getNonEquipmentItems();
            for (int slot = 0; slot < items.size(); slot++) {
                var stack = items.get(slot);
                if (!stack.isEmpty()) {
                    items.set(slot, StorageInteraction.transferContainers(stack, cache, inventory, player,
                            stack.getCount(), false));
                }
            }
        }
        player.getInventory().setChanged();
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean onLeftClick(Player player, InteractionHand hand, @Nullable Direction direction) {
        if (StorageInteraction.isDrawerMode() && onDrawerLeftClick(player, hand, direction)) return true;
        return super.onLeftClick(player, hand, direction);
    }

    /**
     * GTO drawer mode: left-clicking the display with a fluid container fills one container, or the whole held stack
     * while sneaking. Holding the click repeats it every few ticks.
     */
    private boolean onDrawerLeftClick(Player player, InteractionHand hand, @Nullable Direction direction) {
        var held = player.getItemInHand(hand);
        if (direction != getFrontFacing() || GTToolType.WRENCH.matchTags.stream().anyMatch(held::is) ||
                GTCapabilityHelper.getFluidHandlerItem(held) == null ||
                !StorageInteraction.isLookingAtDisplay(player, getBlockPos(), getFrontFacing())) {
            return false;
        }
        if (!isRemote() && interaction.claimExtraction(getLevel().getGameTime())) {
            player.setItemInHand(hand, StorageInteraction.transferContainers(held, cache,
                    StorageInteraction.inventory(player), player, player.isShiftKeyDown() ? held.getCount() : 1, true));
            player.getInventory().setChanged();
        }
        return true;
    }

    public boolean isLocked() {
        return !lockedFluid.isEmpty();
    }

    protected void setLocked(boolean locked) {
        if (!stored.isEmpty() && locked) {
            var copied = stored.copyWithAmount(FluidType.BUCKET_VOLUME);
            lockedFluid.setFluid(copied);
        } else if (!locked) {
            lockedFluid.setFluid(FluidStack.EMPTY);
        }
        syncDataHolder.markClientSyncFieldDirty("lockedFluid");
    }

    protected void setLocked(FluidStack fluid) {
        if (fluid.isEmpty()) setLocked(false);
        else if (stored.isEmpty()) lockedFluid.setFluid(fluid);
        else if (stored.is(fluid.getFluid())) setLocked(true);
        syncDataHolder.markClientSyncFieldDirty("lockedFluid");
    }

    public FluidStack getLockedFluid() {
        return lockedFluid.getFluid();
    }

    //////////////////////////////////////
    // *********** GUI ***********//
    //////////////////////////////////////
    // TODO: Needs AOI widget
    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        LongSyncValue bucketSyncer = new LongSyncValue(this::getStoredAmount, (ignored) -> {});
        syncManager.syncValue("bucket_amount", bucketSyncer);

        mainWidget
                .child(new ParentWidget<>()
                        .background(GTGuiTextures.DISPLAY)
                        .size(90, 63)
                        .center()
                        .child(Text.lang("gtceu.gui.fluid_amount").asWidget()
                                .color(0xffffff)
                                .margin(8, 0, 8, 0))
                        .child(Text.dynamic(
                                () -> Component.literal(
                                        FormattingUtil.formatNumbers(bucketSyncer.getLongValue()) + " mB")
                                        .withStyle(ChatFormatting.WHITE))
                                .asWidget()
                                .margin(8, 0, 18, 0))
                        .child(Flow.row()
                                .margin(4, 0, 41, 0)
                                .coverChildren()
                                .child(GTMuiWidgets.createAutoOutputFluidButton(autoOutput))
                                .child(GTMuiWidgets.createToggleButton(this::isLocked, this::setLocked,
                                        GTGuiTextures.BUTTON_LOCK, "gtceu.gui.fluid_lock.tooltip"))
                                .child(GTMuiWidgets.createToggleButton(this::isVoiding, this::setVoiding,
                                        GTGuiTextures.BUTTON_VOID, "gtceu.gui.fluid_voiding_partial.tooltip")))
                        .child(Flow.column()
                                .margin(68, 0, 23, 0)
                                .coverChildren()
                                .child(createFluidSlot(syncManager))
                                .child(createPhantomLockedFluidSlot(syncManager))));
    }

    protected IWidget createFluidSlot(PanelSyncManager syncManager) {
        syncManager.syncValue("fluid_slot",
                SyncHandlers.fluidSlot(cache).controlsAmount(false));
        return new FluidSlot().syncHandler("fluid_slot", 0).background(GTGuiTextures.FLUID_SLOT);
    }

    protected IWidget createPhantomLockedFluidSlot(PanelSyncManager syncManager) {
        syncManager.syncValue("locked_fluid_slot",
                new FluidSlotSyncHandler(lockedFluid).controlsAmount(false).phantom(true));
        return new FluidSlot().syncHandler("locked_fluid_slot", 0).background(GTGuiTextures.FLUID_SLOT);
    }

    protected class FluidCache extends MachineTrait implements FluidInventory {

        private final Predicate<FluidStack> filter = f -> !isLocked() ||
                FluidStack.isSameFluidSameComponents(getLockedFluid(), f);

        private final TransferJournal<LargeFluidContent> changes = new TransferJournal<>(
                () -> new LargeFluidContent(stored, storedAmount), snapshot -> {
                    stored = snapshot.stored();
                    storedAmount = snapshot.amount();
                }, QuantumTankMachine.this::onFluidChanged);

        @Override
        public int size() {
            return 1;
        }

        @Override
        public FluidResource getResource(int index) {
            return FluidResource.of(stored);
        }

        @Override
        public long getAmountAsLong(int index) {
            return storedAmount;
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return maxAmount;
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.isEmpty() || filter.test(resource.toStack(1));
        }

        @Override
        public void set(int index, FluidResource resource, int amount) {
            stored = amount == 0 ? FluidStack.EMPTY : resource.toStack(FluidType.BUCKET_VOLUME);
            storedAmount = amount;
            onFluidChanged();
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext tx) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if ((!stored.isEmpty() && !resource.matches(stored)) || !isValid(index, resource)) return 0;
            int inserted = (int) Math.min(amount, Math.max(0L, maxAmount - storedAmount));
            if (inserted > 0) {
                changes.updateSnapshots(tx);
                if (stored.isEmpty()) stored = resource.toStack(FluidType.BUCKET_VOLUME);
                storedAmount += inserted;
            }
            return isVoiding ? amount : inserted;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext tx) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (!resource.matches(stored)) return 0;
            int taken = (int) Math.min(storedAmount, amount);
            if (taken > 0) {
                changes.updateSnapshots(tx);
                storedAmount -= taken;
                if (storedAmount == 0) stored = FluidStack.EMPTY;
            }
            return taken;
        }

        public void exportToNearby(Direction... facings) {
            if (stored.isEmpty()) return;
            var level = getMachine().getLevel();
            var pos = getMachine().getBlockPos();
            for (Direction facing : facings) {
                var filter = getMachine().getFluidCapFilter(facing, IO.OUT);
                GTTransferUtils.getAdjacentFluidHandler(level, pos, facing)
                        .ifPresent(adj -> GTTransferUtils.transferFluidsFiltered(this, adj, filter));
            }
        }
    }
}
