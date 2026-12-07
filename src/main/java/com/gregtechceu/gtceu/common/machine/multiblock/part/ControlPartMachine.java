package com.gregtechceu.gtceu.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import lombok.Getter;

/**
 * Machine Control Hatch, from the GTO edition: pauses and resumes the multiblock it belongs to from a redstone signal
 * at its front face, with the Machine Controller cover's minimum strength and inversion. A multiblock takes at most
 * one.
 */
public class ControlPartMachine extends MultiblockPartMachine implements IControllable, IMuiMachine {

    @SaveField
    @Getter
    private boolean inverted = false;
    @SaveField
    @Getter
    private int minRedstoneStrength = 1;
    @SaveField
    @Getter
    private boolean redstoneMode = false;
    @SaveField
    private boolean enabled = true;

    public ControlPartMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public boolean isWorkingEnabled() {
        return enabled;
    }

    @Override
    public void setWorkingEnabled(boolean workingEnabled) {
        enabled = workingEnabled;
        for (MultiblockControllerMachine controller : getControllers()) {
            if (controller instanceof IControllable controllable) {
                controllable.setWorkingEnabled(workingEnabled);
            }
        }
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String substructureName) {
        super.addedToController(controller, substructureName);
        updateInput();
    }

    @Override
    public void onNeighborChanged(Block neighborBlock, BlockPos neighborPos, boolean isMoving) {
        super.onNeighborChanged(neighborBlock, neighborPos, isMoving);
        updateInput();
    }

    public void setMinRedstoneStrength(int minRedstoneStrength) {
        this.minRedstoneStrength = Mth.clamp(minRedstoneStrength, 1, 15);
        updateInput();
    }

    public void setInverted(boolean inverted) {
        this.inverted = inverted;
        updateInput();
    }

    /**
     * Turning redstone mode off lets the multiblock run again.
     */
    public void setRedstoneMode(boolean redstoneMode) {
        this.redstoneMode = redstoneMode;
        if (redstoneMode) {
            updateInput();
        } else {
            setWorkingEnabled(true);
        }
    }

    public int getInputSignal() {
        Level level = getLevel();
        if (level == null) return 0;
        return level.getSignal(getBlockPos().relative(getFrontFacing()), getFrontFacing());
    }

    /**
     * In redstone mode, the multiblock runs while the signal is below the minimum strength, or only while it is at or
     * above it when inverted. Outside redstone mode the hatch leaves the multiblock alone.
     */
    private void updateInput() {
        Level level = getLevel();
        if (level == null || level.isClientSide() || !redstoneMode) return;
        boolean belowMinimum = getInputSignal() < minRedstoneStrength;
        setWorkingEnabled(inverted != belowMinimum);
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        var minStrength = new IntSyncValue(this::getMinRedstoneStrength, this::setMinRedstoneStrength).allowC2S();
        var invertedValue = new BooleanSyncValue(this::isInverted, this::setInverted).allowC2S();
        var redstoneValue = new BooleanSyncValue(this::isRedstoneMode, this::setRedstoneMode).allowC2S();
        mainWidget.child(Flow.col()
                .size(180, 66)
                .childPadding(2)
                .child(Flow.row().height(20).widthRel(1f)
                        .child(new ToggleButton().size(16).value(redstoneValue).marginLeft(4).verticalCenter()
                                .tooltip(t -> t.addLine(Text.lang("gtceu.machine.control_hatch.redstone_mode.tooltip"))))
                        .child(Text.lang("gtceu.machine.control_hatch.redstone_mode").asWidget()
                                .marginLeft(4).verticalCenter()))
                .child(Flow.row().height(20).widthRel(1f)
                        .child(new ToggleButton().size(16).value(invertedValue).marginLeft(4).verticalCenter()
                                .tooltip(t -> t.addLine(Text.lang("gtceu.machine.control_hatch.inverted.tooltip"))))
                        .child(Text.lang("gtceu.machine.control_hatch.inverted").asWidget()
                                .marginLeft(4).verticalCenter()))
                .child(Flow.row().height(20).widthRel(1f)
                        .child(new TextFieldWidget().width(32).setTextAlignment(Alignment.CENTER)
                                .setNumbers(1, 15).setDefaultNumber(1).value(minStrength)
                                .marginLeft(4).verticalCenter()
                                .tooltip(t -> t.addLine(Text.lang("gtceu.machine.control_hatch.min_strength.tooltip"))))
                        .child(Text.lang("gtceu.machine.control_hatch.min_strength").asWidget()
                                .marginLeft(4).verticalCenter())));
    }
}
