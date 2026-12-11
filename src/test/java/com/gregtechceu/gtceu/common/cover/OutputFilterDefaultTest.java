package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.filter.SimpleItemFilter;
import com.gregtechceu.gtceu.common.cover.data.FilterMode;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.machine.storage.BufferMachine;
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
 * GTO's filter default: a filter cover on an output bus or hatch starts in extraction mode and filters auto-output.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class OutputFilterDefaultTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "OutputFilterDefault")
    public static void outputBusFilterTest(GameTestHelper helper) {
        var busPos = new BlockPos(2, 1, 2);
        var bus = (ItemBusPartMachine) TestUtils.setMachine(helper, busPos, GTMachines.ITEM_EXPORT_BUS[GTValues.LV]);
        var front = bus.getFrontFacing();
        var buffer = (BufferMachine) TestUtils.setMachine(helper, busPos.relative(front),
                GTMachines.BUFFER[GTValues.LV]);

        ItemStack filterItem = GTItems.ITEM_FILTER.asStack();
        var diamonds = new SimpleItemFilter();
        diamonds.getMatches()[0] = Items.DIAMOND.getDefaultInstance();
        filterItem.set(GTDataComponents.SIMPLE_ITEM_FILTER, diamonds);
        var cover = (ItemFilterCover) TestUtils.placeCover(helper, bus, filterItem, front);
        helper.assertValueEqual(cover.getFilterMode(), FilterMode.FILTER_EXTRACT,
                "A filter on an output bus does not start in extraction mode");

        bus.getInventory().setStackInSlot(0, new ItemStack(Items.FLINT, 8));
        bus.getInventory().setStackInSlot(1, new ItemStack(Items.DIAMOND, 4));
        bus.getInventory().exportToNearby(front);
        var out = buffer.getInventory();
        int diamondsOut = 0, flintOut = 0;
        for (int i = 0; i < out.getSlots(); i++) {
            var stack = out.getStackInSlot(i);
            if (stack.is(Items.DIAMOND)) diamondsOut += stack.getCount();
            if (stack.is(Items.FLINT)) flintOut += stack.getCount();
        }
        helper.assertValueEqual(diamondsOut, 4, "Diamonds left through the filter");
        helper.assertValueEqual(flintOut, 0, "Flint left through the filter");

        var hatch = TestUtils.setMachine(helper, new BlockPos(0, 1, 0), GTMachines.FLUID_EXPORT_HATCH[GTValues.LV]);
        var fluidCover = (FluidFilterCover) TestUtils.placeCover(helper, hatch, GTItems.FLUID_FILTER.asStack(),
                hatch.getFrontFacing());
        helper.assertValueEqual(fluidCover.getFilterMode(), FilterMode.FILTER_EXTRACT,
                "A filter on an output hatch does not start in extraction mode");

        var input = TestUtils.setMachine(helper, new BlockPos(4, 1, 4), GTMachines.ITEM_IMPORT_BUS[GTValues.LV]);
        var inputCover = (ItemFilterCover) TestUtils.placeCover(helper, input, GTItems.ITEM_FILTER.asStack(),
                input.getFrontFacing());
        helper.assertValueEqual(inputCover.getFilterMode(), FilterMode.FILTER_INSERT,
                "A filter on an input bus does not start in insertion mode");
        helper.succeed();
    }
}
