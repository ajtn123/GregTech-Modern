package com.gregtechceu.gtceu.common.machine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.feature.IAntiClogMachine;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * GTO's anti-clog switch: one slot per item in input buses and single-block machines.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class AntiClogTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "AntiClog")
    public static void inputBusTest(GameTestHelper helper) {
        var bus = (ItemBusPartMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.ITEM_IMPORT_BUS[GTValues.LV]);
        var storage = bus.getInventory().storage;
        helper.assertTrue(bus.hasAntiClog(), "An input bus has no anti-clog switch");
        helper.assertFalse(bus.isAntiClog(), "Anti-clog is on by default");

        // Off: the same item may go into a second slot
        storage.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 64));
        helper.assertTrue(storage.insertItem(1, new ItemStack(Items.IRON_INGOT, 64), true).isEmpty(),
                "Iron did not fit a second slot with anti-clog off");

        // On: the second slot refuses iron but takes another item, and the first still takes iron
        bus.setAntiClog(true);
        helper.assertTrue(bus.isAntiClog(), "Anti-clog did not switch on");
        storage.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 32));
        helper.assertValueEqual(storage.insertItem(1, new ItemStack(Items.IRON_INGOT, 64), false).getCount(), 64,
                "Iron left over for a second slot");
        helper.assertValueEqual(storage.insertItem(0, new ItemStack(Items.IRON_INGOT, 64), false).getCount(), 32,
                "Iron left over for its own slot");
        helper.assertTrue(storage.insertItem(1, new ItemStack(Items.GOLD_INGOT, 64), false).isEmpty(),
                "Gold did not fit an empty slot");

        // Saved with the contents
        var copy = new CustomItemStackHandler(storage.getSlots());
        copy.deserializeNBT(helper.getLevel().registryAccess(),
                storage.serializeNBT(helper.getLevel().registryAccess()));
        helper.assertTrue(copy.isUniqueItems(), "Anti-clog was not saved");
        helper.assertValueEqual(copy.getStackInSlot(1).getItem(), Items.GOLD_INGOT, "Contents were not saved");
        bus.setAntiClog(false);
        copy.deserializeNBT(helper.getLevel().registryAccess(),
                storage.serializeNBT(helper.getLevel().registryAccess()));
        helper.assertFalse(copy.isUniqueItems(), "Anti-clog off was not saved");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "AntiClog")
    public static void whereTheSwitchIsTest(GameTestHelper helper) {
        var output = (IAntiClogMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.ITEM_EXPORT_BUS[GTValues.LV]);
        helper.assertFalse(output.hasAntiClog(), "An output bus has an anti-clog switch");
        var furnace = (IAntiClogMachine) TestUtils.setMachine(helper, new BlockPos(3, 1, 1),
                GTMachines.ELECTRIC_FURNACE[GTValues.LV]);
        helper.assertFalse(furnace.hasAntiClog(), "A one-slot furnace has an anti-clog switch");

        var assembler = (IAntiClogMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 3),
                GTMachines.ASSEMBLER[GTValues.LV]);
        helper.assertTrue(assembler.hasAntiClog(), "The assembler has no anti-clog switch");
        assembler.setAntiClog(true);
        var inputs = assembler.getAntiClogInventories().getFirst().storage;
        inputs.setStackInSlot(0, new ItemStack(Items.IRON_INGOT));
        helper.assertValueEqual(inputs.insertItem(1, new ItemStack(Items.IRON_INGOT, 5), false).getCount(), 5,
                "Iron went into a second assembler slot");
        helper.succeed();
    }
}
