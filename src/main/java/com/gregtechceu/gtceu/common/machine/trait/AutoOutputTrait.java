package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.CachedCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.trait.*;
import com.gregtechceu.gtceu.api.machine.trait.feature.IAttachConfiguratorsTrait;
import com.gregtechceu.gtceu.api.machine.trait.feature.IFrontFacingTrait;
import com.gregtechceu.gtceu.api.machine.trait.feature.IInteractionTrait;
import com.gregtechceu.gtceu.api.machine.trait.feature.IRenderingTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.sync_system.annotations.RerenderOnChanged;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.data.item.GTItemAbilities;
import com.gregtechceu.gtceu.common.item.tool.behavior.ToolModeSwitchBehavior;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.common.mui.SideOverview;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.ISubscription;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import brachy.modularui.drawable.UITexture;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.datafixers.util.Pair;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * A machine trait which handles the auto output behaviour that most singleblock machines use.
 */
public class AutoOutputTrait extends MachineTrait implements IRenderingTrait, IInteractionTrait, IFrontFacingTrait,
                             IAttachConfiguratorsTrait {

    @Getter
    protected final List<ResourceHandler<ItemResource>> itemHandlers;
    @Getter
    protected final List<ResourceHandler<FluidResource>> fluidHandlers;

    @SaveField
    @SyncToClient
    @RerenderOnChanged
    protected @Nullable Direction itemOutputDirection = null, fluidOutputDirection = null;
    @Getter
    @SaveField
    @SyncToClient
    @RerenderOnChanged
    protected boolean autoOutputItems = false;
    @Getter
    @SaveField
    @SyncToClient
    @RerenderOnChanged
    protected boolean autoOutputFluids = false;
    @SaveField
    protected boolean allowItemInputFromOutputSide = false;
    @SaveField
    protected boolean allowFluidInputFromOutputSide = false;

    /**
     * Ticks between transfers. 0, the default, follows {@link ConfigHolder.MachineConfigs#autoIOInterval}.
     */
    @Setter
    @Getter
    protected int ticksPerCycle = 0;
    @Setter
    protected Predicate<@Nullable Direction> itemOutputDirectionValidator = $ -> true;
    @Setter
    protected Predicate<@Nullable Direction> fluidOutputDirectionValidator = $ -> true;
    protected @Nullable TickableSubscription itemOutputSub, fluidOutputSub;
    protected List<ISubscription> itemSubs = new ArrayList<>();
    protected List<ISubscription> fluidSubs = new ArrayList<>();
    private final boolean useDefaultToolHandlers;

    public AutoOutputTrait(List<ResourceHandler<ItemResource>> itemHandlers, List<ResourceHandler<FluidResource>> fluidHandlers,
                           boolean useDefaultToolHandlers) {
        super();

        this.itemHandlers = itemHandlers.stream().filter(h -> {
            if (h.size() == 0) return false;
            if (h instanceof ICapabilityTrait cap) return cap.canCapOutput();
            return true;
        }).toList();
        this.fluidHandlers = fluidHandlers.stream().filter(h -> {
            if (h.size() == 0) return false;
            if (h instanceof ICapabilityTrait cap) return cap.canCapOutput();
            return true;
        }).toList();
        this.useDefaultToolHandlers = useDefaultToolHandlers;
    }

    public AutoOutputTrait(List<ResourceHandler<ItemResource>> itemHandlers, List<ResourceHandler<FluidResource>> fluidHandlers) {
        this(itemHandlers, fluidHandlers, true);
    }

    public static AutoOutputTrait ofItems(ResourceHandler<ItemResource>... itemHandlers) {
        return new AutoOutputTrait(Arrays.asList(itemHandlers), List.of());
    }

    public static AutoOutputTrait ofFluids(ResourceHandler<FluidResource>... fluidHandlers) {
        return new AutoOutputTrait(List.of(), Arrays.asList(fluidHandlers));
    }

    @Override
    public void onMachineLoad() {
        super.onMachineLoad();

        Direction defaultDirection = getMachine().hasFrontFacing() ? getMachine().getFrontFacing().getOpposite() :
                Direction.UP;
        if (this.itemOutputDirection == null) this.itemOutputDirection = defaultDirection;
        if (this.fluidOutputDirection == null) this.fluidOutputDirection = defaultDirection;

        getMachine().scheduleForNextServerTick(this::updateFluidOutputSubscription);
        getMachine().scheduleForNextServerTick(this::updateItemOutputSubscription);
        for (var handler : itemHandlers) {
            if (handler instanceof NotifiableItemStackHandler notifiable)
                itemSubs.add(notifiable.addChangedListener(this::updateItemOutputSubscription));
        }

        for (var handler : fluidHandlers) {
            if (handler instanceof NotifiableFluidTank notifiable)
                fluidSubs.add(notifiable.addChangedListener(this::updateFluidOutputSubscription));
        }
    }

    @Override
    public void onMachineUnload() {
        if (itemOutputSub != null) {
            itemOutputSub.unsubscribe();
            itemOutputSub = null;
        }
        if (fluidOutputSub != null) {
            fluidOutputSub.unsubscribe();
            fluidOutputSub = null;
        }
        itemSubs.forEach(ISubscription::unsubscribe);
        itemSubs.clear();
        fluidSubs.forEach(ISubscription::unsubscribe);
        fluidSubs.clear();
        super.onMachineUnload();
    }

    @Override
    public void onMachineNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        updateItemOutputSubscription();
        updateFluidOutputSubscription();
    }

    public boolean supportsAutoOutputItems() {
        return !itemHandlers.isEmpty();
    }

    public boolean supportsAutoOutputFluids() {
        return !fluidHandlers.isEmpty();
    }

    public @Nullable Direction getItemOutputDirection() {
        return supportsAutoOutputItems() ? itemOutputDirection : null;
    }

    public @Nullable Direction getFluidOutputDirection() {
        return supportsAutoOutputFluids() ? fluidOutputDirection : null;
    }

    public boolean allowsItemInputFromOutputSide() {
        return allowItemInputFromOutputSide;
    }

    public boolean allowsFluidInputFromOutputSide() {
        return allowFluidInputFromOutputSide;
    }

    public void setAllowAutoOutputItems(boolean allow) {
        if (supportsAutoOutputItems()) {
            this.autoOutputItems = allow;
            syncDataHolder.markClientSyncFieldDirty("autoOutputItems");
            updateItemOutputSubscription();
        }
    }

    public void setAllowAutoOutputFluids(boolean allow) {
        if (supportsAutoOutputFluids()) {
            this.autoOutputFluids = allow;
            syncDataHolder.markClientSyncFieldDirty("autoOutputFluids");
            updateFluidOutputSubscription();
        }
    }

    // the output side's handlers refuse input unless input from the output side is allowed
    public void setAllowItemInputFromOutputSide(boolean allow) {
        if (allowItemInputFromOutputSide == allow) return;
        allowItemInputFromOutputSide = allow;
        getMachine().invalidateCapabilities();
    }

    public void setAllowFluidInputFromOutputSide(boolean allow) {
        if (allowFluidInputFromOutputSide == allow) return;
        allowFluidInputFromOutputSide = allow;
        getMachine().invalidateCapabilities();
    }

    public void setFluidOutputDirection(@Nullable Direction outputFacing) {
        if (supportsAutoOutputFluids()) {
            if (!fluidOutputDirectionValidator.test(outputFacing) ||
                    (getMachine().hasFrontFacing() && getMachine().getFrontFacing() == outputFacing))
                return;
            this.fluidOutputDirection = outputFacing;
            syncDataHolder.markClientSyncFieldDirty("fluidOutputDirection");
            getMachine().invalidateCapabilities();
            updateFluidOutputSubscription();
        }
    }

    public void setItemOutputDirection(@Nullable Direction outputFacing) {
        if (supportsAutoOutputItems()) {
            if (!itemOutputDirectionValidator.test(outputFacing) ||
                    (getMachine().hasFrontFacing() && getMachine().getFrontFacing() == outputFacing))
                return;
            this.itemOutputDirection = outputFacing;
            syncDataHolder.markClientSyncFieldDirty("itemOutputDirection");
            getMachine().invalidateCapabilities();
            updateItemOutputSubscription();
        }
    }

    private boolean shouldKeepItemSubscription() {
        if (!supportsAutoOutputItems()) return false;

        return isAutoOutputItems() && getItemOutputDirection() != null &&
                adjacentItems(getItemOutputDirection()) != null;
    }

    private boolean shouldKeepFluidSubscription() {
        if (!supportsAutoOutputFluids()) return false;
        return isAutoOutputFluids() && getFluidOutputDirection() != null &&
                adjacentFluids(getFluidOutputDirection()) != null;
    }

    protected void updateItemOutputSubscription() {
        if (shouldKeepItemSubscription()) {
            itemOutputSub = subscribeServerTick(itemOutputSub, this::autoOutputItems);
        } else if (itemOutputSub != null) {
            itemOutputSub.unsubscribe();
            itemOutputSub = null;
        }
    }

    protected void updateFluidOutputSubscription() {
        if (shouldKeepFluidSubscription()) {
            fluidOutputSub = subscribeServerTick(fluidOutputSub, this::autoOutputFluids);
        } else if (fluidOutputSub != null) {
            fluidOutputSub.unsubscribe();
            fluidOutputSub = null;
        }
    }

    private boolean isOutputTick() {
        if (ticksPerCycle <= 0) return getMachine().isAutoIOTick();
        return getMachine().getOffsetTimer() % ticksPerCycle == 0;
    }

    // the subscription is rechecked only on the ticks that output, as the check looks up the neighbour
    protected void autoOutputItems() {
        if (!isOutputTick()) return;
        if (getItemOutputDirection() != null) {
            itemHandlers.forEach(this::exportItemToNearby);
        }
        updateItemOutputSubscription();
    }

    protected void autoOutputFluids() {
        if (!isOutputTick()) return;
        if (getFluidOutputDirection() != null) {
            fluidHandlers.forEach(this::exportFluidToNearby);
        }
        updateFluidOutputSubscription();
    }

    // the neighbours on the output sides, kept between output cycles
    private @Nullable CachedCapability<ResourceHandler<ItemResource>> itemTarget;
    private @Nullable CachedCapability<ResourceHandler<FluidResource>> fluidTarget;

    private @Nullable ResourceHandler<ItemResource> adjacentItems(Direction facing) {
        var level = getLevel();
        var pos = getBlockPos();
        if (itemTarget == null || !itemTarget.matches(level, pos.relative(facing), facing.getOpposite())) {
            itemTarget = CachedCapability.adjacentItems(level, pos, facing, this::isCacheValid);
        }
        return itemTarget.get();
    }

    private @Nullable ResourceHandler<FluidResource> adjacentFluids(Direction facing) {
        var level = getLevel();
        var pos = getBlockPos();
        if (fluidTarget == null || !fluidTarget.matches(level, pos.relative(facing), facing.getOpposite())) {
            fluidTarget = CachedCapability.adjacentFluids(level, pos, facing, this::isCacheValid);
        }
        return fluidTarget.get();
    }

    private boolean isCacheValid() {
        return !getMachine().isRemoved();
    }

    private void exportFluidToNearby(ResourceHandler<FluidResource> handler) {
        var filter = getMachine().getFluidCapFilter(getFluidOutputDirection(), IO.OUT);
        var adj = adjacentFluids(getFluidOutputDirection());
        if (adj != null) GTTransferUtils.transferFluidsFiltered(handler, adj, filter);
    }

    private void exportItemToNearby(ResourceHandler<ItemResource> handler) {
        var filter = getMachine().getItemCapFilter(getItemOutputDirection(), IO.OUT);
        var adj = adjacentItems(getItemOutputDirection());
        if (adj != null) GTTransferUtils.transferItemsFiltered(handler, adj, filter);
    }

    @Override
    public boolean isValidFrontFace(Direction direction) {
        return direction != getItemOutputDirection() && direction != getFluidOutputDirection();
    }

    @Override
    public boolean shouldRenderGridOverlay(Player player, BlockPos pos, BlockState state, ItemStack held,
                                           Set<GTToolType> toolTypes) {
        return toolTypes.contains(GTToolType.SCREWDRIVER) || toolTypes.contains(GTToolType.WRENCH);
    }

    @Override
    public void attachLeftConfigurators(Flow flow, ModularPanel<?> panel, PanelSyncManager syncManager) {
        flow.childIf(supportsAutoOutputItems() || supportsAutoOutputFluids(),
                () -> SideOverview.createButton(this, panel, syncManager));
    }

    @Override
    public void attachRightConfigurators(Flow flow, ModularPanel<?> panel, PanelSyncManager syncManager) {
        flow.childIf(supportsAutoOutputItems(), () -> GTMuiWidgets.createAutoOutputItemButton(this))
                .childIf(supportsAutoOutputFluids(), () -> GTMuiWidgets.createAutoOutputFluidButton(this))
                .childIf(supportsAutoOutputItems(), () -> GTMuiWidgets.createInputFromOutputItem(this))
                .childIf(supportsAutoOutputFluids(), () -> GTMuiWidgets.createInputFromOutputFluid(this));
    }

    @Override
    public @Nullable UITexture getGridOverlayIcon(Player player, BlockPos pos, BlockState state,
                                                  Set<GTToolType> toolTypes, ItemStack held, Direction side) {
        if (toolTypes.contains(GTToolType.WRENCH)) {
            if (!player.isShiftKeyDown()) {
                if (!getMachine().hasFrontFacing() || side != getMachine().getFrontFacing()) {
                    var canSwitchItemOutputToSide = supportsAutoOutputItems() &&
                            itemOutputDirectionValidator.test(side) && side != getItemOutputDirection();
                    var canSwitchFluidOutputToSide = supportsAutoOutputFluids() &&
                            fluidOutputDirectionValidator.test(side) && side != getFluidOutputDirection();
                    if (canSwitchItemOutputToSide || canSwitchFluidOutputToSide)
                        return GTGuiTextures.TOOL_IO_FACING_ROTATION;
                }
            }
        }
        if (toolTypes.contains(GTToolType.SCREWDRIVER)) {
            if (side == getItemOutputDirection() || side == getFluidOutputDirection()) {
                if (player.isShiftKeyDown()) return GTGuiTextures.TOOL_ALLOW_INPUT;
                return GTGuiTextures.TOOL_AUTO_OUTPUT;
            }
        }
        return null;
    }

    @Override
    public Pair<@Nullable GTToolType, InteractionResult> onToolClick(ExtendedUseOnContext context) {
        var toolType = context.getToolType();
        if (useDefaultToolHandlers) {
            if (toolType.contains(GTToolType.WRENCH)) {
                return Pair.of(GTToolType.WRENCH, onWrenchClick(context));
            }
            if (toolType.contains(GTToolType.SCREWDRIVER)) {
                return Pair.of(GTToolType.SCREWDRIVER, onScrewdriverClick(context));
            }
        }
        return IInteractionTrait.super.onToolClick(context);
    }

    private InteractionResult onWrenchClick(ExtendedUseOnContext context) {
        var itemStack = context.getItemInHand();
        var gridSide = context.getGridSide();

        boolean hasChanged = false;
        if (ToolModeSwitchBehavior.INSTANCE.canPerformAction(itemStack, GTItemAbilities.WRENCH_CONFIGURE_ITEMS)) {
            if ((!getMachine().hasFrontFacing() || gridSide != getMachine().getFrontFacing()) &&
                    itemOutputDirectionValidator.test(gridSide)) {
                setItemOutputDirection(gridSide);
                hasChanged = true;
            }
        }
        if (ToolModeSwitchBehavior.INSTANCE.canPerformAction(itemStack, GTItemAbilities.WRENCH_CONFIGURE_FLUIDS)) {
            if ((!getMachine().hasFrontFacing() || gridSide != getMachine().getFrontFacing()) &&
                    fluidOutputDirectionValidator.test(gridSide)) {
                setFluidOutputDirection(gridSide);
                hasChanged = true;
            }
        }
        return hasChanged ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        var player = context.getPlayer();
        var gridSide = context.getGridSide();

        boolean hasChanged = false;
        if (player.isShiftKeyDown()) {
            if (getItemOutputDirection() == gridSide) {
                setAllowItemInputFromOutputSide(!allowsItemInputFromOutputSide());
                player.sendOverlayMessage(Component
                        .translatable("gtceu.machine.basic.input_from_output_side." +
                                (allowsItemInputFromOutputSide() ? "allow" : "disallow"))
                        .append(Component.translatable("gtceu.creative.chest.item")));
                hasChanged = true;
            }

            if (getFluidOutputDirection() == gridSide) {
                setAllowFluidInputFromOutputSide(!allowsFluidInputFromOutputSide());
                player.sendOverlayMessage(Component
                        .translatable("gtceu.machine.basic.input_from_output_side." +
                                (allowsFluidInputFromOutputSide() ? "allow" : "disallow"))
                        .append(Component.translatable("gtceu.creative.tank.fluid")));
                hasChanged = true;
            }

        } else {
            if (getItemOutputDirection() == gridSide) {
                setAllowAutoOutputItems(!isAutoOutputItems());
                hasChanged = true;
            }
            if (getFluidOutputDirection() == gridSide) {
                setAllowAutoOutputFluids(!isAutoOutputFluids());
                hasChanged = true;
            }
        }
        return hasChanged ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
