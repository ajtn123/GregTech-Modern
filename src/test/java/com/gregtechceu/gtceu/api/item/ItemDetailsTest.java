// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.item.behavior.PortableScannerBehavior;
import com.gregtechceu.gtceu.data.pack.GTDynamicDataPack;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.ArrayList;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ItemDetailsTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ItemDetails")
    public static void details(GameTestHelper helper) {
        var charcoal = GTBlocks.BRITTLE_CHARCOAL.asStack();
        checkLine(helper, charcoal, "tile.gtceu.brittle_charcoal.tooltip.0");
        checkLine(helper, charcoal, "tile.gtceu.brittle_charcoal.tooltip.1");
        checkLine(helper, GTItems.PORTABLE_SCANNER.asStack(), "behavior.portable_scanner.mode.caption");
        checkLine(helper, GTItems.NANO_HELMET.asStack(), "tooltip.gtceu.configure_modular_armor");
        checkLine(helper, GTItems.NANO_HELMET.asStack(), "gtceu.tooltip.hold_shift");
        checkLine(helper, ToolHelper.get(GTToolType.WRENCH, GTMaterials.Steel), "item.gtceu.tool.tooltip.crafting_uses");
        checkLine(helper, ChemicalHelper.get(TagPrefix.dustImpure, GTMaterials.Copper), "metaitem.dust.tooltip.purify");
        checkLine(helper, GTMaterialBlocks.ITEM_PIPE_BLOCKS.get(TagPrefix.pipeNormalItem.value(),
                GTMaterials.Tin.get()).asStack(), "gtceu.tool_action.show_tooltips");
        charcoal.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(true, TooltipDisplay.DEFAULT.hiddenComponents()));
        helper.assertTrue(charcoal.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.NORMAL).isEmpty(),
                "The global appender respects hidden tooltips");
        helper.succeed();
    }

    private static void checkLine(GameTestHelper helper, ItemStack stack, String key) {
        for (var flag : new TooltipFlag[] { TooltipFlag.NORMAL, TooltipFlag.ADVANCED }) {
            var lines = new ArrayList<Component>();
            stack.addDetailsToTooltip(Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT, null, flag, lines::add);
            long count = lines.stream().filter(c -> c.getContents() instanceof TranslatableContents t &&
                    key.equals(t.getKey())).count();
            helper.assertValueEqual(count, 1L, "Expected one " + key + " on " + stack);
        }
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ItemDetails")
    public static void scanBlock(GameTestHelper helper) {
        var pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.OBSIDIAN);
        var lines = new ArrayList<Component>();
        new PortableScannerBehavior(1).addScannerInfo(helper.makeMockPlayer(GameType.SURVIVAL), helper.getLevel(),
                helper.absolutePos(pos), PortableScannerBehavior.DisplayMode.SHOW_BLOCK_INFO, lines);
        helper.assertTrue(lines.stream().anyMatch(c -> c.getContents() instanceof TranslatableContents t &&
                t.getKey().equals("behavior.portable_scanner.block_hardness") &&
                t.getArgs()[1] instanceof Component value && value.getString().equals(FormattingUtil.formatNumbers(1200f))),
                "The scanner displays obsidian's base blast resistance");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ItemDetails")
    public static void recipeParent(GameTestHelper helper) {
        var advancement = GTDynamicDataPack.recipeAdvancement().build(GTCEu.id("test_recipe"));
        helper.assertValueEqual(advancement.value().parent().orElseThrow(), RecipeBuilder.ROOT_RECIPE_ADVANCEMENT,
                "Dynamic recipe advancements use the vanilla recipe root");
        helper.succeed();
    }
}
