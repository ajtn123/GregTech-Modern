package com.gregtechceu.gtceu.api.item.tool;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.datacomponents.AoESymmetrical;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.item.tool.behavior.ToolModeSwitchBehavior;
import com.gregtechceu.gtceu.utils.input.SyncedKeyMappings;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Tool settings the tool setting key changes, from the GTO edition (dbf251f2): the key steps the selected setting,
 * and Shift with the key selects the next setting. The settings screens GregTech opens by sneak-using a tool stay.
 */
public final class ToolSettings {

    private ToolSettings() {}

    /** A setting the key can step. */
    public interface Setting {

        String nameKey();

        boolean appliesTo(ItemStack stack);

        Component value(ItemStack stack);

        void cycle(ItemStack stack);
    }

    /** The mining area, stepped through squares up to the tool's largest, then back to a single block. */
    public static final Setting MINING_AREA = new Setting() {

        @Override
        public String nameKey() {
            return "item.gtceu.tool.setting.aoe";
        }

        @Override
        public boolean appliesTo(ItemStack stack) {
            return !stack.getOrDefault(GTDataComponents.MAX_AOE, AoESymmetrical.ZERO).isZero();
        }

        @Override
        public Component value(ItemStack stack) {
            var aoe = ToolHelper.getAoEDefinition(stack);
            return Component.translatable("item.gtceu.tool.setting.aoe.value",
                    2 * aoe.column() + 1, 2 * aoe.row() + 1, aoe.layer() + 1);
        }

        @Override
        public void cycle(ItemStack stack) {
            var max = stack.getOrDefault(GTDataComponents.MAX_AOE, AoESymmetrical.ZERO);
            var current = ToolHelper.getAoEDefinition(stack);
            int steps = Math.max(max.column(), Math.max(max.row(), max.layer()));
            int next = 0;
            for (int i = 0; i < steps; i++) {
                if (preset(max, i).equals(current)) {
                    next = i + 1;
                    break;
                }
            }
            stack.set(GTDataComponents.AOE, preset(max, next));
        }

        private static AoESymmetrical preset(AoESymmetrical max, int level) {
            return AoESymmetrical.of(Math.min(level, max.column()), Math.min(level, max.row()),
                    Math.min(level, max.layer()));
        }
    };

    /** Which outputs a wrench sets: items, fluids or both. */
    public static final Setting WRENCH_MODE = new Setting() {

        @Override
        public String nameKey() {
            return "item.gtceu.tool.setting.wrench_mode";
        }

        @Override
        public boolean appliesTo(ItemStack stack) {
            return ToolHelper.getToolTypes(stack).contains(GTToolType.WRENCH);
        }

        @Override
        public Component value(ItemStack stack) {
            return stack.getOrDefault(GTDataComponents.TOOL_MODE, ToolModeSwitchBehavior.ModeType.BOTH).getName();
        }

        @Override
        public void cycle(ItemStack stack) {
            stack.set(GTDataComponents.TOOL_MODE,
                    stack.getOrDefault(GTDataComponents.TOOL_MODE, ToolModeSwitchBehavior.ModeType.BOTH).nextMode());
        }
    };

    private static final List<Setting> ALL = new ArrayList<>(List.of(MINING_AREA, WRENCH_MODE));

    /** Adds a setting for tools of other mods, before GregTech's own. Call it while mods are constructed. */
    public static synchronized void register(Setting setting) {
        ALL.addFirst(setting);
    }

    /** The settings {@code stack} has, in key order. */
    public static List<Setting> of(ItemStack stack) {
        if (stack.isEmpty()) return List.of();
        List<Setting> settings = new ArrayList<>(ALL.size());
        for (var setting : ALL) {
            if (setting.appliesTo(stack)) settings.add(setting);
        }
        return settings;
    }

    public static int selected(ItemStack stack, List<Setting> settings) {
        int index = stack.getOrDefault(GTDataComponents.TOOL_SETTING, 0);
        return index >= 0 && index < settings.size() ? index : 0;
    }

    /**
     * Handles the key for the tool in the main hand, or else the off hand: steps the selected setting, or with
     * {@code switchSetting} selects the next one.
     */
    public static void onKey(ServerPlayer player, boolean switchSetting) {
        if (player.isSpectator() || !player.isAlive()) return;
        ItemStack stack = player.getMainHandItem();
        var settings = of(stack);
        if (settings.isEmpty()) {
            stack = player.getOffhandItem();
            settings = of(stack);
            if (settings.isEmpty()) return;
        }
        int index = selected(stack, settings);
        if (switchSetting) {
            index = (index + 1) % settings.size();
            if (index == 0) stack.remove(GTDataComponents.TOOL_SETTING);
            else stack.set(GTDataComponents.TOOL_SETTING, index);
        } else {
            settings.get(index).cycle(stack);
        }
        var setting = settings.get(index);
        player.sendOverlayMessage(Component.translatable("item.gtceu.tool.setting.value",
                Component.translatable(setting.nameKey()), setting.value(stack)));
    }

    /** Tells how the key changes {@code stack}'s settings. */
    public static void addTooltip(ItemStack stack, List<Component> tooltip) {
        var settings = of(stack);
        if (settings.isEmpty() || !GTCEu.isClientSide()) return;
        var key = SyncedKeyMappings.TOOL_SETTING.getKeyMapping().getTranslatedKeyMessage();
        var current = settings.get(selected(stack, settings));
        tooltip.add(Component.translatable("item.gtceu.tool.setting.adjust", key,
                Component.translatable(current.nameKey()), current.value(stack)).withStyle(ChatFormatting.GRAY));
        if (settings.size() > 1) {
            tooltip.add(Component.translatable("item.gtceu.tool.setting.switch", key)
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
