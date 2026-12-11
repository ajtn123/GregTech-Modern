package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IDurabilityBar;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.Dialog;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The infinite spray can, from the GTO edition (2a8af155d): one reusable can that paints in a selected colour, or
 * strips paint with the solvent, without running out.
 * <ul>
 * <li>Right-click a block: paint that block.</li>
 * <li>Sneak and right-click the air: open the colour palette.</li>
 * <li>Sneak and scroll: cycle the colour.</li>
 * </ul>
 * GTO's recipe lives in GTOCore.
 */
public class InfiniteSprayCanBehaviour implements IItemUIHolder, IDurabilityBar, IAddInformation {

    /** Palette slot of the solvent; the dyes take slots 0 to 15. */
    public static final int SOLVENT_SLOT = DyeColor.values().length;
    public static final int SLOT_COUNT = SOLVENT_SLOT + 1;
    private static final int SOLVENT_COLOR = 0x969696;

    /** A spray for each slot that never runs out and paints one block at a time. */
    private static final ColorSprayBehaviour[] SPRAYS = new ColorSprayBehaviour[SLOT_COUNT];

    static {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            SPRAYS[slot] = new ColorSprayBehaviour(() -> ItemStack.EMPTY, 1, slot == SOLVENT_SLOT ? -1 : slot) {

                @Override
                public boolean useItemDurability(Player player, InteractionHand hand, ItemStack stack,
                                                 ItemStack replacementStack) {
                    return true;
                }

                @Override
                protected int maxBlocksToRecolor(Player player) {
                    return 1;
                }
            };
        }
    }

    public static int getColorSlot(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(GTDataComponents.SPRAY_COLOR, 0), 0, SOLVENT_SLOT);
    }

    public static void setColorSlot(ItemStack stack, int slot) {
        stack.set(GTDataComponents.SPRAY_COLOR, Mth.clamp(slot, 0, SOLVENT_SLOT));
    }

    /** Moves the selection by {@code direction} slots, wrapping around. */
    public static void cycle(ItemStack stack, int direction) {
        setColorSlot(stack, Math.floorMod(getColorSlot(stack) + direction, SLOT_COUNT));
    }

    /** @return the selected dye, or {@code null} for the solvent */
    public static @Nullable DyeColor getColor(ItemStack stack) {
        int slot = getColorSlot(stack);
        return slot == SOLVENT_SLOT ? null : DyeColor.byId(slot);
    }

    public static boolean isInfiniteSprayCan(ItemStack stack) {
        return GTItems.INFINITE_SPRAY_CAN.isIn(stack);
    }

    private static int slotColor(int slot) {
        return slot == SOLVENT_SLOT ? SOLVENT_COLOR : DyeColor.byId(slot).getTextColor();
    }

    private static Component colorName(int slot) {
        if (slot == SOLVENT_SLOT) return Component.translatable("behaviour.infinite_spray_can.solvent");
        return Component.translatable("color.minecraft." + DyeColor.byId(slot).getSerializedName());
    }

    private static ItemStack slotStack(int slot) {
        return slot == SOLVENT_SLOT ? GTItems.SPRAY_SOLVENT.asStack() : GTItems.SPRAY_CAN_DYES[slot].asStack();
    }

    // Interaction

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (context.getPlayer() == null) return InteractionResult.PASS;
        return SPRAYS[getColorSlot(stack)].onItemUseFirst(stack, context);
    }

    @Override
    public InteractionResult use(ItemStack item, Level level, Player player, InteractionHand usedHand) {
        if (player.isShiftKeyDown()) return IItemUIHolder.super.use(item, level, player, usedHand);
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // Blocks are painted in onItemUseFirst; the palette only opens on the air
        return InteractionResult.PASS;
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var selected = new IntSyncValue(() -> getColorSlot(data.getUsedItemStack()), slot -> {
            var stack = data.getUsedItemStack().copy();
            setColorSlot(stack, slot);
            data.setUsedItemStack(stack);
        }).allowC2S();
        syncManager.syncValue("spray_color", selected);
        var palette = new Grid()
                .coverChildren()
                // the grid fills whole rows, so the cells past the last slot stay empty
                .gridOfSizeWidth(SLOT_COUNT, 9, (x, y, slot) -> slot >= SLOT_COUNT ? null : new ToggleButton()
                        .size(18)
                        .padding(1)
                        .overlay(new ItemDrawable().item(slotStack(slot)))
                        .tooltip(t -> t.add(Text.comp(colorName(slot))))
                        .value(new BoolValue.Dynamic(() -> selected.getIntValue() == slot, on -> {
                            if (on) selected.setValue(slot);
                        })));
        return new Dialog<>("infinite_spray_can")
                .draggable(true)
                .closeOnOutOfBoundsClick(true)
                .coverChildren()
                .child(Flow.col()
                        .padding(4)
                        .coverChildren()
                        .childPadding(4)
                        .child(Text.lang("item.gtceu.infinite_spray_can").asWidget())
                        .child(palette));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag isAdvanced) {
        tooltip.add(Component.translatable("behaviour.infinite_spray_can.color", colorName(getColorSlot(stack))));
        tooltip.add(Component.translatable("behaviour.infinite_spray_can.tooltip"));
    }

    // The durability bar shows the selected colour

    @Override
    public float getDurabilityForDisplay(ItemStack stack) {
        return 1.0f;
    }

    @Override
    public int getMaxDurability(ItemStack stack) {
        return 1;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF000000 | slotColor(getColorSlot(stack));
    }

    @Override
    public @Nullable IntIntPair getDurabilityColorsForDisplay(ItemStack stack) {
        int color = 0xFF000000 | slotColor(getColorSlot(stack));
        return IntIntPair.of(color, color);
    }
}
