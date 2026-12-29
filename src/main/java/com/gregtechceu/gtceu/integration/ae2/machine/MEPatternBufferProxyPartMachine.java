package com.gregtechceu.gtceu.integration.ae2.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.integration.ae2.machine.trait.ProxySlotRecipeHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@NullMarked
@ParametersAreNonnullByDefault
public class MEPatternBufferProxyPartMachine extends TieredIOPartMachine
                                             implements IMuiMachine, IDataStickInteractable {

    @Getter
    private final ProxySlotRecipeHandler proxySlotRecipeHandler;

    @SaveField
    @Getter
    @SyncToClient
    private @Nullable BlockPos bufferPos;

    private @Nullable MEPatternBufferPartMachine buffer = null;

    public MEPatternBufferProxyPartMachine(BlockEntityCreationInfo info) {
        super(info, GTValues.LuV, IO.IN);
        proxySlotRecipeHandler = new ProxySlotRecipeHandler(this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) {
            var target = loadedBuffer(bufferPos);
            if (target != null) attachBuffer(target);
        }
    }

    @Override
    public void onUnload() {
        if (buffer != null) detachBuffer(buffer);
        super.onUnload();
    }

    @Override
    public List<RecipeHandlerList> getRecipeHandlers() {
        return proxySlotRecipeHandler.getProxySlotHandlers();
    }

    private @Nullable MEPatternBufferPartMachine loadedBuffer(@Nullable BlockPos pos) {
        var level = getLevel();
        if (level == null || pos == null || !level.isLoaded(pos)) return null;
        return MetaMachine.getMachine(level, pos) instanceof MEPatternBufferPartMachine target && !target.isRemoved() ?
                target : null;
    }

    void attachBuffer(MEPatternBufferPartMachine target) {
        if (target == buffer || isRemoved() || target.isRemoved() || !target.getBlockPos().equals(bufferPos)) return;
        if (buffer != null) detachBuffer(buffer);
        buffer = target;
        target.addProxy(this);
        proxySlotRecipeHandler.updateProxy(target);
    }

    void detachBuffer(MEPatternBufferPartMachine target) {
        if (buffer != target) return;
        buffer = null;
        target.proxyUnloaded(this);
        proxySlotRecipeHandler.clearProxy();
    }

    public void setBuffer(@Nullable BlockPos pos) {
        if (isRemote() || isRemoved()) return;
        var target = loadedBuffer(pos);
        if (buffer != null && target != buffer) {
            var previous = buffer;
            detachBuffer(previous);
            previous.removeProxy(this);
        }
        bufferPos = target == null ? null : target.getBlockPos();
        if (target != null) attachBuffer(target);
        syncDataHolder.markClientSyncFieldDirty("bufferPos");
        setChanged();
    }

    @Nullable
    public MEPatternBufferPartMachine getBuffer() {
        if (isRemote()) return loadedBuffer(bufferPos);
        return buffer == null || buffer.isRemoved() ? null : buffer;
    }

    @Override
    public boolean shouldOpenUI(Player player, InteractionHand hand, BlockHitResult hit) {
        return getBuffer() != null;
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        assert getBuffer() != null;
        return getBuffer().getPanelBuilder(data, syncManager, settings);
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        assert getBuffer() != null;
        getBuffer().buildMainUI(mainWidget, guiData, syncManager, settings);
    }

    @Override
    public void onMachineDestroyed() {
        setBuffer(null);
        super.onMachineDestroyed();
    }

    @Override
    public InteractionResult onDataStickUse(Player player, ItemStack dataStick) {
        BlockPos bufferPos = dataStick.get(GTDataComponents.DATA_COPY_POS);
        if (bufferPos != null) {
            setBuffer(bufferPos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
