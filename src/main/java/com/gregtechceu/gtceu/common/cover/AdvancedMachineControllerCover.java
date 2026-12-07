package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.cover.IMachineShutdownListener;
import com.gregtechceu.gtceu.api.machine.ConditionalSubscriptionHandler;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.cover.data.ControllerMode;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * A Machine Controller that also restarts its machine some time after the machine suspends itself for lack of power.
 * From the GTO edition (3407ed8e5). It does not restart a machine that a machine controller cover keeps off by
 * redstone, or one turned off by hand.
 */
@ParametersAreNonnullByDefault
@NullMarked
public class AdvancedMachineControllerCover extends MachineControllerCover implements IMachineShutdownListener {

    public static final int MAX_DELAY = 3600;

    @Getter
    @SaveField
    private boolean autoRestart = true;
    @Getter
    @SaveField
    private int restartDelay;
    @Getter
    @SaveField
    private int remainingTicks;

    private final ConditionalSubscriptionHandler subscriptionHandler;

    public AdvancedMachineControllerCover(CoverDefinition definition, ICoverable coverHolder,
                                          Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
        subscriptionHandler = new ConditionalSubscriptionHandler(coverHolder, this::tick, this::isRestartPending);
    }

    public void setAutoRestart(boolean autoRestart) {
        this.autoRestart = autoRestart;
        if (!autoRestart) cancel();
    }

    /**
     * @param restartDelay seconds, 0 to {@value #MAX_DELAY}; 0 restarts on the next tick
     */
    public void setRestartDelay(int restartDelay) {
        this.restartDelay = Mth.clamp(restartDelay, 0, MAX_DELAY);
    }

    public boolean isRestartPending() {
        return remainingTicks > 0;
    }

    @Override
    public void onMachineShutdown() {
        if (!autoRestart) return;
        remainingTicks = Math.max(1, restartDelay * 20);
        subscriptionHandler.updateSubscription();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        subscriptionHandler.initialize(coverHolder.getLevel());
    }

    @Override
    public void onUnload() {
        super.onUnload();
        subscriptionHandler.unsubscribe();
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
        subscriptionHandler.unsubscribe();
    }

    private void tick() {
        IControllable controllable = GTCapabilityHelper.getControllable(coverHolder.getLevel(),
                coverHolder.getBlockPos(), null);
        if (controllable == null || controllable.isWorkingEnabled()) {
            cancel();
            return;
        }
        if (--remainingTicks > 0) return;
        cancel();
        for (var cover : coverHolder.getCovers()) {
            if (cover instanceof MachineControllerCover controller &&
                    controller.getControllerMode() == ControllerMode.MACHINE && !controller.shouldAllowWorking()) {
                return;
            }
        }
        controllable.setWorkingEnabled(true);
    }

    private void cancel() {
        remainingTicks = 0;
        subscriptionHandler.updateSubscription();
    }

    //////////////////////////////////////
    // *********** GUI ***********//
    //////////////////////////////////////

    @Override
    protected int getExtraUIHeight() {
        return 62;
    }

    @Override
    protected Flow addExtraSettings(Flow column, PanelSyncManager syncManager) {
        var remaining = new IntSyncValue(this::getRemainingTicks);
        syncManager.syncValue("restartTicks", remaining);
        var auto = new BooleanSyncValue(this::isAutoRestart, this::setAutoRestart).allowC2S();
        syncManager.syncValue("autoRestart", auto);
        var delay = new IntSyncValue(this::getRestartDelay, this::setRestartDelay).allowC2S();
        return column
                .child(coverUIRow().child(Text.lang("cover.advanced_machine_controller.section").asWidget()
                        .height(16)))
                .child(coverUIRow()
                        .child(new ToggleButton().size(16).left(0).value(auto))
                        .child(Text.lang("cover.advanced_machine_controller.auto").asWidget()
                                .heightRel(1.0f).left(20)
                                .tooltip(t -> t.addLine(Text.lang("cover.advanced_machine_controller.auto.tooltip")))))
                .child(coverUIRow()
                        .child(new TextFieldWidget().size(40, 16).left(0)
                                .setTextAlignment(Alignment.CENTER)
                                .setNumbers(0, MAX_DELAY)
                                .value(delay))
                        .child(Text.lang("cover.advanced_machine_controller.delay").asWidget()
                                .heightRel(1.0f).left(44)
                                .tooltip(t -> t.addLine(Text.lang("cover.advanced_machine_controller.delay.tooltip")))))
                .child(coverUIRow().child(Text.dynamic(() -> statusText(auto.getBoolValue(), remaining.getIntValue()))
                        .asWidget().height(16).left(0)));
    }

    private static Component statusText(boolean autoRestart, int remainingTicks) {
        Component state;
        if (!autoRestart) {
            state = Component.translatable("cover.advanced_machine_controller.status.off");
        } else if (remainingTicks > 0) {
            state = Component.translatable("cover.advanced_machine_controller.status.waiting",
                    (remainingTicks + 19) / 20);
        } else {
            state = Component.translatable("cover.advanced_machine_controller.status.standby");
        }
        return Component.translatable("cover.advanced_machine_controller.status", state);
    }

    @Override
    public void copyConfig(CompoundTag tag) {
        super.copyConfig(tag);
        tag.putBoolean("autoRestart", autoRestart);
        tag.putInt("restartDelay", restartDelay);
    }

    @Override
    public void pasteConfig(ServerPlayer player, CompoundTag tag) {
        setAutoRestart(tag.getBooleanOr("autoRestart", true));
        setRestartDelay(tag.getIntOr("restartDelay", 0));
        super.pasteConfig(player, tag);
    }
}
