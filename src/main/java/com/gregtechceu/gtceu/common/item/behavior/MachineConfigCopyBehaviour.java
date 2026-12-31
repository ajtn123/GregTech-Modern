package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.api.blockentity.ICopyable;
import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.*;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;

import joptsimple.internal.Strings;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MachineConfigCopyBehaviour implements IInteractionItem, IAddInformation {

    private static final String NONE_DIRECTION = "null";
    private static final String CONFIG_DATA = "config_data";
    private static final String COPY_SOURCE = "copy_source";
    private static final String ITEMS_TO_PASTE = "items_to_paste";

    private static final Component ENABLED = Component.translatable("behaviour.memory_card.enabled");
    private static final Component DISABLED = Component.translatable("behaviour.memory_card.disabled");

    public static String directionToString(@Nullable Direction direction) {
        if (direction == null) return NONE_DIRECTION;
        return direction.getName();
    }

    public static @Nullable Direction stringToDirection(@Nullable String str) {
        if (Strings.isNullOrEmpty(str) || NONE_DIRECTION.equalsIgnoreCase(str)) return null;
        return Direction.byName(str);
    }

    public static Component directionListComponent(int directions) {
        MutableComponent list = Component.empty();
        for (Direction side : GTUtil.DIRECTIONS) {
            if ((directions & (1 << side.ordinal())) != 0) {
                FormattingUtil.combineComponents(list, directionComponent(side));
            }
        }
        return list;
    }

    private static Component directionComponent(Direction side) {
        return Component.translatable("gtceu.gui.side_overview.direction." + side.getName())
                .withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var blockEntity = context.getLevel().getBlockEntity(context.getClickedPos());
        var player = context.getPlayer();

        if (!(player instanceof ServerPlayer)) return InteractionResult.PASS;
        if (blockEntity instanceof MetaMachine mm &&
                !MachineOwner.canOpenOwnerMachine(context.getPlayer(), mm))
            return InteractionResult.FAIL;

        var configElem = stack.getOrDefault(GTDataComponents.DATA_COPY_TAG, CustomData.of(new CompoundTag()));
        var configTag = configElem.copyTag();

        if (context.isSecondaryUseActive()) {

            if (blockEntity instanceof ICopyable copyable) {
                configTag.put(COPY_SOURCE, GTUtil.saveItemStack(
                        new ItemStack(blockEntity.getBlockState().getBlock()), context.getLevel().registryAccess()));
                copyable.copyConfig(configTag);

                ListTag itemsTag = new ListTag();
                copyable.getItemsRequiredToPaste()
                        .forEach(v -> itemsTag.add(GTUtil.saveItemStack(v, context.getLevel().registryAccess())));
                configTag.put(ITEMS_TO_PASTE, itemsTag);
            } else {
                stack.remove(GTDataComponents.DATA_COPY_TAG);
                player.sendOverlayMessage(Component.translatable("behaviour.memory_card.client_msg.cleared"));
                return InteractionResult.SUCCESS;
            }

            player.sendOverlayMessage(Component.translatable("behaviour.memory_card.client_msg.copied"));

        } else {
            List<ItemStack> items = new ArrayList<>();
            configTag.getListOrEmpty(ITEMS_TO_PASTE).forEach(t -> {
                if (t instanceof CompoundTag c)
                    items.add(GTUtil.loadItemStack(context.getLevel().registryAccess(), c));
            });

            if (!player.isCreative() && !GTTransferUtils.extractItemsFromPlayerInv(player, items, true)) {
                player.sendOverlayMessage(Component.translatable("behaviour.memory_card.client_msg.missing_items"));
                return InteractionResult.FAIL;
            }
            if (!player.isCreative()) GTTransferUtils.extractItemsFromPlayerInv(player, items, false);

            if (blockEntity instanceof ICopyable copyable) {
                copyable.pasteConfig((ServerPlayer) player, configTag);
            }

            player.sendOverlayMessage(Component.translatable("behaviour.memory_card.client_msg.pasted"));

        }

        return InteractionResult.SUCCESS;
    }

    //// Logic for actual config options

    // NBT keys for machine config values
    private static final String PIPE_CONNECTIONS = "pipe_connections";
    private static final String PIPE_BLOCKED_CONNECTIONS = "pipe_blocked_connections";

    private static final String COVER = "cover";
    private static final String FACING_DIR = "front_facing";

    private static final String ITEM_OUTPUT_SIDE = "output_direction_item";
    private static final String ITEM_AUTO_OUTPUT = "item_auto_output";
    private static final String ALLOW_ITEM_IN_FROM_OUT = "allow_input_from_output_item";

    private static final String FLUID_OUTPUT_SIDE = "output_direction_fluid";
    private static final String FLUID_AUTO_OUTPUT = "fluid_auto_output";
    private static final String ALLOW_FLUID_IN_FROM_OUT = "allow_input_from_output_fluid";

    private static final String MUFFLED = "muffled";
    private static final String CIRCUIT = "circuit_config";

    private static void addConfigTooltips(List<Component> tooltip, CompoundTag tag, Item.TooltipContext context) {
        if (context.level() == null) return;

        ItemStack source = GTUtil.loadItemStack(context.level().registryAccess(), tag.getCompoundOrEmpty(COPY_SOURCE));
        tooltip.add(Component.translatable("behaviour.memory_card.copy_target", source.getHoverName()));
        tooltip.add(Component.empty());

        if (tag.contains(PIPE_CONNECTIONS) && tag.getIntOr(PIPE_CONNECTIONS, 0) != 0)
            tooltip.add(Component.translatable("behaviour.setting.tooltip.pipe_connections",
                    directionListComponent(tag.getIntOr(PIPE_CONNECTIONS, 0))));
        if (tag.contains(PIPE_BLOCKED_CONNECTIONS) && tag.getIntOr(PIPE_BLOCKED_CONNECTIONS, 0) != 0)
            tooltip.add(Component.translatable("behaviour.setting.tooltip.pipe_blocked_connections",
                    directionListComponent(tag.getIntOr(PIPE_BLOCKED_CONNECTIONS, 0))));

        addOutputTooltip(tooltip, tag, "behaviour.setting.tooltip.item_io",
                ITEM_OUTPUT_SIDE, ITEM_AUTO_OUTPUT, ALLOW_ITEM_IN_FROM_OUT);
        addOutputTooltip(tooltip, tag, "behaviour.setting.tooltip.fluid_io",
                FLUID_OUTPUT_SIDE, FLUID_AUTO_OUTPUT, ALLOW_FLUID_IN_FROM_OUT);

        if (tag.contains(MUFFLED)) tooltip.add(Component.translatable("behaviour.setting.tooltip.muffled",
                tag.getBooleanOr(MUFFLED, false) ? ENABLED : DISABLED));
        if (tag.contains(CIRCUIT)) tooltip.add(Component.translatable("behaviour.setting.tooltip.circuit_config")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal(Integer.toString(tag.getIntOr(CIRCUIT, 0))).withStyle(ChatFormatting.YELLOW)));

        if (tag.contains(ITEMS_TO_PASTE)) {
            List<ItemStack> items = new ArrayList<>();
            tag.getListOrEmpty(ITEMS_TO_PASTE).forEach(t -> {
                if (t instanceof CompoundTag c)
                    items.add(GTUtil.loadItemStack(context.level().registryAccess(), c));
            });

            if (items.isEmpty()) return;

            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("behaviour.memory_card.tooltip.items_to_paste"));

            for (var item : items) {
                tooltip.add(Component.literal("- " + FormattingUtil.formatNumbers(item.getCount()) + " × ")
                        .append(item.getHoverName()).withStyle(ChatFormatting.DARK_GREEN));
            }
        }
    }

    private static void addOutputTooltip(List<Component> tooltip, CompoundTag tag, String langKey,
                                         String sideKey, String autoOutputKey, String allowInputKey) {
        Direction side = stringToDirection(tag.getStringOr(sideKey, ""));
        if (side == null) return;

        boolean autoOutput = tag.getBooleanOr(autoOutputKey, false);
        boolean allowInput = tag.getBooleanOr(allowInputKey, false);
        Component mode = Component.empty();
        if (autoOutput || allowInput) {
            mode = Component.translatable("gtceu.universal.padded_parentheses",
                    Component.translatable("behaviour.setting.tooltip." + (autoOutput && allowInput ?
                            "auto_output_allow_input" : autoOutput ? "auto_output" : "allow_input")));
        }
        tooltip.add(Component.translatable(langKey, directionComponent(side), mode));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable("behaviour.memory_card.tooltip.copy"));
        tooltipComponents.add(Component.translatable("behaviour.memory_card.tooltip.paste"));
        CustomData data = stack.get(GTDataComponents.DATA_COPY_TAG);
        if (data == null) return;
        if (GTUtil.isShiftDown()) {
            tooltipComponents.add(CommonComponents.EMPTY);
            addConfigTooltips(tooltipComponents, data.copyTag(), context);
        } else {
            tooltipComponents.add(Component.translatable("behaviour.memory_card.tooltip.view_stored"));
        }
    }
}
