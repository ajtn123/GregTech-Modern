package com.gregtechceu.gtceu.common.mui;

import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.IMuiCover;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.mui.factory.CoverUIFactory;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.DrawableStack;
import brachy.modularui.drawable.DynamicDrawable;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A machine's six sides in one panel, from the GTO edition's side overview (8216761e, c3691a08). Left-clicking a side
 * steps its item output and right-clicking its fluid output through none, output and auto-output, which GregTech
 * otherwise sets with a wrench. Shift-clicking a side with a cover opens the cover's settings.
 */
public final class SideOverview {

    /** The cells, as seen facing the machine's front: viewer's left is the machine's right. */
    private record Cell(RelativeDirection side, String nameKey, int x, int y) {}

    private static final int SIZE = 18, GAP = 2, STEP = SIZE + GAP;
    private static final List<Cell> CELLS = List.of(
            new Cell(RelativeDirection.UP, "gtceu.gui.side_overview.top", STEP, 0),
            new Cell(RelativeDirection.RIGHT, "gtceu.gui.side_overview.left", 0, STEP),
            new Cell(RelativeDirection.FRONT, "gtceu.gui.side_overview.front", STEP, STEP),
            new Cell(RelativeDirection.LEFT, "gtceu.gui.side_overview.right", 2 * STEP, STEP),
            new Cell(RelativeDirection.BACK, "gtceu.gui.side_overview.back", 3 * STEP, STEP),
            new Cell(RelativeDirection.DOWN, "gtceu.gui.side_overview.bottom", STEP, 2 * STEP));

    /** What a side does for one kind of output. */
    public enum Mode {

        NONE,
        OUTPUT,
        AUTO;

        public String key() {
            return "gtceu.gui.side_overview.mode." + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private SideOverview() {}

    public static Direction absolute(MetaMachine machine, RelativeDirection side) {
        Direction front = machine.hasFrontFacing() ? machine.getFrontFacing() : Direction.NORTH;
        Direction up = machine.hasFrontFacing() ? machine.getUpwardsFacing() : Direction.UP;
        return side.getRelativeFacing(front, up);
    }

    public static Mode itemMode(AutoOutputTrait trait, Direction side) {
        if (!trait.supportsAutoOutputItems() || trait.getItemOutputDirection() != side) return Mode.NONE;
        return trait.isAutoOutputItems() ? Mode.AUTO : Mode.OUTPUT;
    }

    public static Mode fluidMode(AutoOutputTrait trait, Direction side) {
        if (!trait.supportsAutoOutputFluids() || trait.getFluidOutputDirection() != side) return Mode.NONE;
        return trait.isAutoOutputFluids() ? Mode.AUTO : Mode.OUTPUT;
    }

    /** Steps {@code side}'s item output: none, output, auto-output, then none. */
    public static void cycleItems(AutoOutputTrait trait, Direction side) {
        if (!trait.supportsAutoOutputItems()) return;
        switch (itemMode(trait, side)) {
            case NONE -> {
                trait.setItemOutputDirection(side);
                if (trait.getItemOutputDirection() == side) trait.setAllowAutoOutputItems(false);
            }
            case OUTPUT -> trait.setAllowAutoOutputItems(true);
            case AUTO -> {
                trait.setAllowAutoOutputItems(false);
                trait.setItemOutputDirection(null);
            }
        }
    }

    /** Steps {@code side}'s fluid output: none, output, auto-output, then none. */
    public static void cycleFluids(AutoOutputTrait trait, Direction side) {
        if (!trait.supportsAutoOutputFluids()) return;
        switch (fluidMode(trait, side)) {
            case NONE -> {
                trait.setFluidOutputDirection(side);
                if (trait.getFluidOutputDirection() == side) trait.setAllowAutoOutputFluids(false);
            }
            case OUTPUT -> trait.setAllowAutoOutputFluids(true);
            case AUTO -> {
                trait.setAllowAutoOutputFluids(false);
                trait.setFluidOutputDirection(null);
            }
        }
    }

    /** The side column button that opens the overview. */
    public static ButtonWidget<?> createButton(AutoOutputTrait trait, ModularPanel<?> parent,
                                               PanelSyncManager syncManager) {
        var machine = trait.getMachine();
        syncManager.registerSyncedAction("sideOverview", false, true, buf -> {
            int side = buf.readVarInt();
            int button = buf.readVarInt();
            if (side < 0 || side >= Direction.values().length) return;
            Direction direction = Direction.values()[side];
            if (button == 2) {
                CoverBehavior cover = machine.getCoverContainer().getCoverAtSide(direction);
                if (cover instanceof IMuiCover uiCover && syncManager.getPlayer() instanceof ServerPlayer player) {
                    CoverUIFactory.INSTANCE.open(player, uiCover);
                }
            } else if (button == 1) {
                cycleFluids(trait, direction);
            } else {
                cycleItems(trait, direction);
            }
        });
        IPanelHandler handler = syncManager.syncedPanel("side_overview", true,
                (sm, sh) -> createPanel(trait, syncManager).relative(parent).leftRel(0.0f, -4, 1f));
        return new ButtonWidget<>()
                .size(18)
                .overlay(GTGuiTextures.TOOL_IO_FACING_ROTATION.asIcon().size(16))
                .onMousePressed((context, b) -> {
                    if (handler.isPanelOpen()) handler.closePanel();
                    else handler.openPanel();
                    return true;
                })
                .tooltip(r -> r.addLine(Text.lang("gtceu.gui.side_overview.title")));
    }

    private static ModularPanel<?> createPanel(AutoOutputTrait trait, PanelSyncManager syncManager) {
        var grid = new ParentWidget<>().size(4 * STEP - GAP, 3 * STEP - GAP).top(18).left(7);
        for (var cell : CELLS) {
            grid.child(createCell(trait, cell, syncManager).pos(cell.x(), cell.y()));
        }
        return new ModularPanel<>("side_overview")
                .size(4 * STEP - GAP + 14, 3 * STEP - GAP + 25)
                .child(Text.lang("gtceu.gui.side_overview.title").asWidget().top(6).left(7))
                .child(grid);
    }

    private static ButtonWidget<?> createCell(AutoOutputTrait trait, Cell cell, PanelSyncManager syncManager) {
        var machine = trait.getMachine();
        return new ButtonWidget<>()
                .size(SIZE)
                .overlay(new DynamicDrawable(() -> icon(trait, absolute(machine, cell.side()))))
                .onMousePressed((context, b) -> {
                    Direction side = absolute(machine, cell.side());
                    int action;
                    if (b == InputConstants.MOUSE_BUTTON_LEFT && GTUtil.isShiftDown()) {
                        action = 2;
                    } else if (b == InputConstants.MOUSE_BUTTON_RIGHT) {
                        action = 1;
                    } else if (b == InputConstants.MOUSE_BUTTON_LEFT) {
                        action = 0;
                    } else {
                        return false;
                    }
                    syncManager.callSyncedAction("sideOverview", buf -> {
                        buf.writeVarInt(side.ordinal());
                        buf.writeVarInt(action);
                    });
                    return true;
                })
                .tooltipAutoUpdate(true)
                .tooltipBuilder(r -> tooltip(r, trait, cell));
    }

    private static IDrawable icon(AutoOutputTrait trait, Direction side) {
        List<IDrawable> layers = new ArrayList<>();
        CoverBehavior cover = trait.getMachine().getCoverContainer().getCoverAtSide(side);
        if (cover != null) layers.add(new ItemDrawable(cover.getAttachItem()).asIcon().size(16).center());
        if (trait.getMachine().hasFrontFacing() && trait.getMachine().getFrontFacing() == side) {
            layers.add(GTGuiTextures.TOOL_FRONT_FACING_ROTATION.asIcon().size(16).center());
        }
        // Item output in the top left corner, fluid output in the bottom right
        if (itemMode(trait, side) != Mode.NONE) {
            layers.add(GTGuiTextures.BUTTON_ITEM_OUTPUT.asIcon().size(10).alignment(Alignment.TopLeft).margin(1));
        }
        if (fluidMode(trait, side) != Mode.NONE) {
            layers.add(GTGuiTextures.BUTTON_FLUID_OUTPUT.asIcon().size(10).alignment(Alignment.BottomRight)
                    .margin(1));
        }
        if (layers.isEmpty()) return IDrawable.EMPTY;
        return new DrawableStack(layers.toArray(IDrawable[]::new));
    }

    private static void tooltip(RichTooltip r, AutoOutputTrait trait, Cell cell) {
        var machine = trait.getMachine();
        Direction side = absolute(machine, cell.side());
        r.addLine(Component.translatable("gtceu.gui.side_overview.side", Component.translatable(cell.nameKey()),
                Component.translatable("gtceu.gui.side_overview.direction." + side.getName())));
        if (machine.hasFrontFacing() && machine.getFrontFacing() == side) {
            r.addLine(Component.translatable("gtceu.gui.side_overview.front_no_output")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            if (trait.supportsAutoOutputItems()) {
                r.addLine(Component.translatable("gtceu.gui.side_overview.items",
                        Component.translatable(itemMode(trait, side).key())));
            }
            if (trait.supportsAutoOutputFluids()) {
                r.addLine(Component.translatable("gtceu.gui.side_overview.fluids",
                        Component.translatable(fluidMode(trait, side).key())));
            }
        }
        @Nullable
        CoverBehavior cover = machine.getCoverContainer().getCoverAtSide(side);
        if (cover != null) {
            r.addLine(Component.translatable("gtceu.gui.side_overview.cover", cover.getAttachItem().getHoverName()));
            if (cover instanceof IMuiCover) {
                r.addLine(Component.translatable("gtceu.gui.side_overview.open_cover")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        if (!(machine.hasFrontFacing() && machine.getFrontFacing() == side)) {
            String hint = trait.supportsAutoOutputItems() && trait.supportsAutoOutputFluids() ? "both" :
                    trait.supportsAutoOutputItems() ? "item" : "fluid";
            r.addLine(Component.translatable("gtceu.gui.side_overview.hint." + hint)
                    .withStyle(ChatFormatting.YELLOW));
        }
    }
}
