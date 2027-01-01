package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.cover.IMuiCover;
import com.gregtechceu.gtceu.api.cover.filter.Filter;
import com.gregtechceu.gtceu.api.cover.filter.Filters;
import com.gregtechceu.gtceu.api.cover.filter.SmartItemFilter;
import com.gregtechceu.gtceu.api.machine.MachineCoverContainer;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.transfer.item.ItemHandlerDelegate;
import com.gregtechceu.gtceu.common.cover.data.FilterMode;
import com.gregtechceu.gtceu.common.cover.data.ManualIOMode;
import com.gregtechceu.gtceu.common.mui.GTMuiCoverUtil;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class ItemFilterCover extends CoverBehavior implements IMuiCover {

    protected @Nullable Filter<ItemStack> itemFilter;
    @Setter
    @SaveField
    @Getter
    protected FilterMode filterMode = FilterMode.FILTER_INSERT;
    private @Nullable ItemHandlerDelegate itemFilterWrapper;
    @Setter
    @SaveField
    @Getter
    protected ManualIOMode allowFlow = ManualIOMode.DISABLED;

    public ItemFilterCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
    }

    @Override
    public void onAttached(ItemStack itemStack, @Nullable ServerPlayer player) {
        super.onAttached(itemStack, player);
        setFilterMode(FilterMode.defaultFor(coverHolder));
    }

    public Filter<ItemStack> getItemFilter() {
        if (itemFilter == null) {
            itemFilter = Filters.loadItemFilter(attachItem);
            if (itemFilter instanceof SmartItemFilter smart && coverHolder instanceof MachineCoverContainer mcc) {
                var machine = MetaMachine.getMachine(mcc.getLevel(), mcc.getBlockPos());
                if (machine != null) smart.setModeFromMachine(machine.getDefinition().getName());
            }
        }
        return itemFilter;
    }

    @Override
    public boolean canAttach() {
        return super.canAttach() && coverHolder.getItemHandlerCap(attachedSide, false) != null;
    }

    @Override
    public @Nullable ResourceHandler<ItemResource> getItemHandlerCap(@Nullable ResourceHandler<ItemResource> defaultValue) {
        if (defaultValue == null) {
            return null;
        }
        if (itemFilterWrapper == null || itemFilterWrapper.getDelegate() != defaultValue) {
            this.itemFilterWrapper = new ItemHandlerDelegate(defaultValue,
                    (resource, amount) -> allows(FilterMode.FILTER_EXTRACT, resource.toStack(amount)),
                    (resource, amount) -> allows(FilterMode.FILTER_INSERT, resource.toStack(amount)));
        }
        return itemFilterWrapper;
    }

    @Override
    public void createCoverUIRows(Flow column, SidedPosGuiData data, PanelSyncManager syncManager,
                                  UISettings settings) {
        EnumSyncValue<FilterMode> filterMode = new EnumSyncValue<>(FilterMode.class,
                this::getFilterMode, this::setFilterMode).allowC2S();

        EnumSyncValue<ManualIOMode> ioMode = new EnumSyncValue<>(ManualIOMode.class,
                this::getAllowFlow, this::setAllowFlow).allowC2S();

        syncManager.syncValue("filterMode", filterMode);
        syncManager.syncValue("ioMode", ioMode);

        column.child(getItemFilter().getFilterUI(data, syncManager, settings));

        GTMuiCoverUtil.addFilterModeRow(column, filterMode);
        GTMuiCoverUtil.addManualIORow(column, ioMode);
    }

    private boolean allows(FilterMode reverse, ItemStack stack) {
        if (filterMode == reverse) {
            if (allowFlow == ManualIOMode.DISABLED) return false;
            if (allowFlow == ManualIOMode.UNFILTERED) return true;
        }
        return getItemFilter().test(stack);
    }

    @Override
    public void copyConfig(CompoundTag tag) {
        super.copyConfig(tag);
        tag.putInt("manualIO", getAllowFlow().ordinal());
        tag.putInt("filterMode", getFilterMode().ordinal());
        tag.put("filter", GTUtil.saveItemStack(attachItem, coverHolder.getLevel().registryAccess()));
    }

    @Override
    public void pasteConfig(ServerPlayer player, CompoundTag tag) {
        setAllowFlow(ManualIOMode.values()[tag.getIntOr("manualIO", 0)]);
        setFilterMode(FilterMode.values()[tag.getIntOr("filterMode", 0)]);
        itemFilter = Filters.loadItemFilter(
                GTUtil.loadItemStack(coverHolder.getLevel().registryAccess(), tag.getCompoundOrEmpty("filter")));
        super.pasteConfig(player, tag);
    }
}
