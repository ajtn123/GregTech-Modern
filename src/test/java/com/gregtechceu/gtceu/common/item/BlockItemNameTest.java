package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.BlockItem;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.ArrayList;

/**
 * In 26.1 an item takes an {@code item.*} name key unless its properties ask for the block's. Every GT block item,
 * machines included, must be named like its block, where the translations are.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class BlockItemNameTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "BlockItemName")
    public static void blockItemsUseBlockNamesTest(GameTestHelper helper) {
        var wrong = new ArrayList<String>();
        for (var item : BuiltInRegistries.ITEM) {
            if (!(item instanceof BlockItem blockItem)) continue;
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(GTCEu.MOD_ID)) continue;
            if (!item.getDescriptionId().equals(blockItem.getBlock().getDescriptionId())) wrong.add(id.toString());
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " block items have their own name key, such as " +
                wrong.stream().limit(5).toList());
        helper.succeed();
    }
}
