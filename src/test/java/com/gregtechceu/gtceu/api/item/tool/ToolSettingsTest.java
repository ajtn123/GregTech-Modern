package com.gregtechceu.gtceu.api.item.tool;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.datacomponents.AoESymmetrical;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.item.tool.behavior.ToolModeSwitchBehavior;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The tool setting key: it steps a tool's selected setting, and with Shift selects the next one.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ToolSettingsTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ToolSettings")
    public static void miningAreaStepsTest(GameTestHelper helper) {
        var player = FakePlayerFactory.getMinecraft(helper.getLevel());
        ItemStack hammer = ToolHelper.get(GTToolType.MINING_HAMMER, GTMaterials.Iron);
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
        hammer = player.getMainHandItem();
        var max = hammer.getOrDefault(GTDataComponents.MAX_AOE, AoESymmetrical.ZERO);
        helper.assertFalse(max.isZero(), "The mining hammer has no mining area");
        helper.assertValueEqual(ToolSettings.of(hammer), java.util.List.of(ToolSettings.MINING_AREA), "Settings");

        hammer.set(GTDataComponents.AOE, AoESymmetrical.ZERO);
        ToolSettings.onKey(player, false);
        helper.assertValueEqual(ToolHelper.getAoEDefinition(hammer), AoESymmetrical.of(Math.min(1, max.column()),
                Math.min(1, max.row()), Math.min(1, max.layer())), "Area after one press");
        int steps = Math.max(max.column(), Math.max(max.row(), max.layer()));
        for (int i = 1; i < steps; i++) ToolSettings.onKey(player, false);
        helper.assertValueEqual(ToolHelper.getAoEDefinition(hammer), max, "Area at the largest step");
        ToolSettings.onKey(player, false);
        helper.assertTrue(ToolHelper.getAoEDefinition(hammer).isZero(), "The area does not wrap to one block");
        // One setting: Shift with the key keeps it selected
        ToolSettings.onKey(player, true);
        helper.assertValueEqual(ToolSettings.selected(hammer, ToolSettings.of(hammer)), 0, "Selected setting");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ToolSettings")
    public static void wrenchModeStepsTest(GameTestHelper helper) {
        var player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.OFF_HAND, ToolHelper.get(GTToolType.WRENCH, GTMaterials.Iron));
        var wrench = player.getOffhandItem();
        helper.assertTrue(ToolSettings.of(wrench).contains(ToolSettings.WRENCH_MODE), "The wrench has no mode");
        var before = wrench.getOrDefault(GTDataComponents.TOOL_MODE, ToolModeSwitchBehavior.ModeType.BOTH);
        ToolSettings.onKey(player, false);
        helper.assertValueEqual(wrench.get(GTDataComponents.TOOL_MODE), before.nextMode(),
                "The key does not step the off-hand wrench");
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        helper.succeed();
    }
}
