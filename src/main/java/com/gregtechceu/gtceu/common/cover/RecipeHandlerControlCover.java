package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.cover.IMuiCover;
import com.gregtechceu.gtceu.api.machine.MachineCoverContainer;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IRecipeHandlingPart;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Switches recipe handling of the item bus or fluid hatch it is attached to, from the GTO edition (eb2478c9e). The
 * switch is the same state as the hatch's own button. With a minimum redstone strength above 0, redstone cuts
 * recipe handling while the signal forbids it and restores the previous state afterwards.
 */
@ParametersAreNonnullByDefault
@NullMarked
public class RecipeHandlerControlCover extends CoverBehavior implements IMuiCover {

    /** Normal: allows while the signal reaches the minimum strength. Inverted: allows while it is below. */
    @Getter
    @SaveField
    private boolean inverted = false;
    /** 0 ignores redstone. */
    @Getter
    @SaveField
    private int minRedstoneStrength = 0;
    /** Whether redstone currently cuts recipe handling; the state before the cut is {@link #restoreActive}. */
    @SaveField
    private boolean redstoneCut = false;
    @SaveField
    private boolean restoreActive = true;

    public RecipeHandlerControlCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
    }

    @Override
    public boolean canAttach() {
        return super.canAttach() && getTarget() != null;
    }

    @Override
    public void onAttached(ItemStack itemStack, @Nullable ServerPlayer player) {
        super.onAttached(itemStack, player);
        updateTarget();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateTarget();
    }

    @Override
    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        super.onNeighborChanged(block, fromPos, isMoving);
        updateTarget();
    }

    @Override
    public boolean canConnectRedstone() {
        return true;
    }

    ///////////////////////////////////////////////////
    // *********** CONTROL LOGIC ***********//
    ///////////////////////////////////////////////////

    /**
     * @return the part the cover is on, or {@code null} if it has no item or fluid recipe handlers
     */
    public @Nullable IRecipeHandlingPart getTarget() {
        if (coverHolder instanceof MachineCoverContainer container &&
                container.getMachine() instanceof IRecipeHandlingPart part && part.hasRecipeContentHandlers()) {
            return part;
        }
        return null;
    }

    public boolean redstoneAllows() {
        if (minRedstoneStrength <= 0) return true;
        boolean reached = getInputSignal() >= minRedstoneStrength;
        return inverted != reached;
    }

    /**
     * Applies the redstone condition: cuts recipe handling and remembers the previous state while the signal forbids
     * it, and restores that state once it allows it again. With redstone ignored, it changes nothing.
     */
    public void updateTarget() {
        if (coverHolder.isRemote()) return;
        var target = getTarget();
        if (target == null) return;
        if (redstoneAllows()) {
            if (redstoneCut) {
                redstoneCut = false;
                target.setRecipeHandlingActive(restoreActive);
            }
        } else {
            if (!redstoneCut) {
                restoreActive = target.isRecipeHandlingActive();
                redstoneCut = true;
            }
            target.setRecipeHandlingActive(false);
        }
    }

    public boolean isTargetActive() {
        var target = getTarget();
        return target != null && target.isRecipeHandlingActive();
    }

    /**
     * While redstone cuts recipe handling, this sets the state restored afterwards.
     */
    public void setTargetActive(boolean active) {
        var target = getTarget();
        if (target == null) return;
        if (redstoneCut) {
            restoreActive = active;
        } else {
            target.setRecipeHandlingActive(active);
        }
    }

    public void setInverted(boolean inverted) {
        this.inverted = inverted;
        updateTarget();
    }

    public void setMinRedstoneStrength(int minRedstoneStrength) {
        this.minRedstoneStrength = Mth.clamp(minRedstoneStrength, 0, 15);
        updateTarget();
    }

    private int getInputSignal() {
        BlockPos sourcePos = coverHolder.getBlockPos().relative(attachedSide);
        return coverHolder.getLevel().getSignal(sourcePos, attachedSide);
    }

    //////////////////////////////////////
    // *********** GUI ***********//
    //////////////////////////////////////

    @Override
    public ModularPanel<?> buildUI(SidedPosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        updateTarget();
        var active = new BooleanSyncValue(this::isTargetActive, this::setTargetActive).allowC2S();
        var inv = new BooleanSyncValue(this::isInverted, this::setInverted).allowC2S();
        var strength = new IntSyncValue(this::getMinRedstoneStrength, this::setMinRedstoneStrength).allowC2S();
        var signal = new IntSyncValue(this::getInputSignal);
        var allows = new BooleanSyncValue(this::redstoneAllows);
        syncManager.syncValue("recipeHandling", active);
        syncManager.syncValue("signal", signal);
        syncManager.syncValue("redstoneAllows", allows);

        return ModularPanel.defaultPanel(coverDefinition.getId().getPath() + "." + data.getSide().getName(), 176, 112)
                .child(GTMuiWidgets.createTitleBar(() -> this.self().getAttachItem(), 176, GTGuiTextures.BACKGROUND))
                .child(Flow.col().top(7).margin(7, 0).childPadding(2).widthRel(1.0f).coverChildrenHeight()
                        .child(coverUIRow()
                                .child(new ToggleButton().size(16).left(0).value(active)
                                        .background(false, GTGuiTextures.BUTTON_RECIPE_HANDLING[0])
                                        .background(true, GTGuiTextures.BUTTON_RECIPE_HANDLING[1]))
                                .child(Text.lang("cover.recipe_handler_control.enabled").asWidget()
                                        .heightRel(1.0f).left(20)
                                        .tooltip(t -> t.addLine(
                                                Text.lang("cover.recipe_handler_control.enabled.tooltip")))))
                        .child(coverUIRow()
                                .child(new ToggleButton().size(16).left(0).value(inv)
                                        .overlay(GTGuiTextures.OVERLAY_REDSTONE_ON))
                                .child(Text.lang("cover.recipe_handler_control.inverted").asWidget()
                                        .heightRel(1.0f).left(20)
                                        .tooltip(t -> t.addLine(
                                                Text.lang("cover.recipe_handler_control.inverted.tooltip")))))
                        .child(coverUIRow()
                                .child(new TextFieldWidget().size(24, 16).left(0)
                                        .setTextAlignment(Alignment.CENTER)
                                        .setNumbers(0, 15).value(strength))
                                .child(Text.lang("cover.recipe_handler_control.min_strength").asWidget()
                                        .heightRel(1.0f).left(28)
                                        .tooltip(t -> t.addLine(
                                                Text.lang("cover.recipe_handler_control.min_strength.tooltip")))))
                        .child(coverUIRow().child(Text.dynamic(() -> statusText(active.getBoolValue(),
                                allows.getBoolValue(), signal.getIntValue())).asWidget().height(16).left(0))));
    }

    private static Component statusText(boolean active, boolean redstoneAllows, int signal) {
        Component state = Component.translatable(active ? "cover.recipe_handler_control.status.on" :
                redstoneAllows ? "cover.recipe_handler_control.status.off" :
                        "cover.recipe_handler_control.redstone_blocked");
        return Component.translatable("cover.recipe_handler_control.status", state, signal);
    }

    @Override
    public void copyConfig(CompoundTag tag) {
        super.copyConfig(tag);
        tag.putBoolean("inverted", inverted);
        tag.putInt("minRedstoneStrength", minRedstoneStrength);
    }

    @Override
    public void pasteConfig(ServerPlayer player, CompoundTag tag) {
        inverted = tag.getBooleanOr("inverted", false);
        setMinRedstoneStrength(tag.getIntOr("minRedstoneStrength", 0));
        super.pasteConfig(player, tag);
    }
}
