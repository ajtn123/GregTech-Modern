package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The GTO edition's crate sort button: partial stacks merge and the contents are ordered by item.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class CrateSortTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CrateSort")
    public static void sortMergesAndOrdersTest(GameTestHelper helper) {
        var crate = (CrateMachine) TestUtils.setMachine(helper, new BlockPos(2, 1, 2), GTMachines.BRONZE_CRATE);
        var storage = crate.inventory.storage;
        storage.setStackInSlot(0, new ItemStack(Items.STONE, 10));
        storage.setStackInSlot(3, new ItemStack(Items.APPLE, 5));
        storage.setStackInSlot(5, new ItemStack(Items.STONE, 60));
        storage.setStackInSlot(9, new ItemStack(Items.APPLE, 7));
        storage.setStackInSlot(12, new ItemStack(Items.ENDER_PEARL, 16));
        storage.setStackInSlot(20, new ItemStack(Items.ENDER_PEARL, 3));

        GTTransferUtils.sortInventory(storage);

        // apple, ender pearl, stone; ender pearls stack to 16, stone to 64
        ItemStack[] expected = { new ItemStack(Items.APPLE, 12), new ItemStack(Items.ENDER_PEARL, 16),
                new ItemStack(Items.ENDER_PEARL, 3), new ItemStack(Items.STONE, 64), new ItemStack(Items.STONE, 6) };
        for (int i = 0; i < storage.getSlots(); i++) {
            var actual = storage.getStackInSlot(i);
            if (i < expected.length) {
                helper.assertTrue(ItemStack.matches(actual, expected[i]),
                        "Slot " + i + " holds " + actual + " instead of " + expected[i]);
            } else {
                helper.assertTrue(actual.isEmpty(), "Slot " + i + " is not empty: " + actual);
            }
        }
        helper.succeed();
    }
}
