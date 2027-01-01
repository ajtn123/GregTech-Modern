package com.gregtechceu.gtceu.api.capability;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.filter.SimpleItemFilter;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;
import com.gregtechceu.gtceu.common.blockentity.ItemPipeBlockEntity;
import com.gregtechceu.gtceu.common.cover.ItemFilterCover;
import com.gregtechceu.gtceu.common.cover.ShutterCover;
import com.gregtechceu.gtceu.common.cover.data.FilterMode;
import com.gregtechceu.gtceu.common.cover.data.ManualIOMode;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.storage.BufferMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * Capability caches held by other mods, such as an AE2 bus, see changes to what GregTech blocks expose: GregTech
 * invalidates its capabilities when they change, and its handlers follow settings and pipe nets that change under
 * them.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class CapabilityInvalidationTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CapabilityInvalidation")
    public static void machineCapabilityInvalidationTest(GameTestHelper helper) {
        var pos = new BlockPos(2, 1, 2);
        var buffer = (BufferMachine) TestUtils.setMachine(helper, pos, GTMachines.BUFFER[GTValues.LV]);
        var back = Direction.NORTH;
        int[] invalidations = { 0 };
        var cache = BlockCapabilityCache.create(Capabilities.Item.BLOCK, helper.getLevel(), helper.absolutePos(pos),
                Direction.UP, () -> true, () -> invalidations[0]++);

        // the listener fires once per valid period, so each step reads the cache again first
        var steps = new Object() {

            void expect(Runnable change, String what) {
                helper.assertTrue(cache.getCapability() != null, "No item handler before: " + what);
                int before = invalidations[0];
                change.run();
                helper.assertTrue(invalidations[0] > before, "Capabilities were not invalidated: " + what);
            }
        };
        steps.expect(() -> buffer.autoOutput.setItemOutputDirection(Direction.UP), "item output side set");
        steps.expect(() -> buffer.autoOutput.setAllowItemInputFromOutputSide(true), "input from output side");
        steps.expect(() -> buffer.autoOutput.setItemOutputDirection(null), "item output side cleared");
        steps.expect(() -> TestUtils.placeCover(helper, buffer, GTItems.COVER_SHUTTER.asStack(), back),
                "shutter placed");
        var shutter = (ShutterCover) buffer.getCoverContainer().getCoverAtSide(back);
        steps.expect(() -> shutter.setWorkingEnabled(false), "shutter opened");
        steps.expect(() -> buffer.getCoverContainer().removeCover(false, back, null), "shutter removed");

        // an energy hatch exposes energy only on its front
        var hatchPos = new BlockPos(0, 1, 0);
        var hatch = TestUtils.setMachine(helper, hatchPos, GTMachines.ENERGY_INPUT_HATCH[GTValues.LV]);
        var hatchFront = hatch.getFrontFacing();
        var energyCache = BlockCapabilityCache.create(GTCapability.CAPABILITY_ENERGY_CONTAINER, helper.getLevel(),
                helper.absolutePos(hatchPos), hatchFront);
        helper.assertTrue(energyCache.getCapability() != null, "No energy handler on the hatch's front");
        var newFront = hatchFront.getAxis().isHorizontal() ? hatchFront.getClockWise() : Direction.NORTH;
        hatch.setFrontFacing(newFront);
        helper.assertValueEqual(hatch.getFrontFacing(), newFront, "hatch front");
        helper.assertTrue(energyCache.getCapability() == null, "The hatch's old front still exposes energy");

        // a filter's settings are read on each transfer, so the cached handler follows them without invalidation
        ItemStack filterItem = GTItems.ITEM_FILTER.asStack();
        var diamonds = new SimpleItemFilter();
        diamonds.getMatches()[0] = Items.DIAMOND.getDefaultInstance();
        filterItem.set(GTDataComponents.SIMPLE_ITEM_FILTER, diamonds);
        var filter = (ItemFilterCover) TestUtils.placeCover(helper, buffer, filterItem, Direction.UP);
        filter.setFilterMode(FilterMode.FILTER_INSERT);
        var handler = cache.getCapability();
        TestUtils.assertNotNull(helper, handler, "No item handler under the filter");
        helper.assertValueEqual(insert(handler, new ItemStack(Items.FLINT)), 1, "Flint left over through the filter");
        helper.assertValueEqual(insert(handler, new ItemStack(Items.DIAMOND)), 0,
                "Diamonds left over through the filter");
        filter.setFilterMode(FilterMode.FILTER_EXTRACT);
        filter.setAllowFlow(ManualIOMode.UNFILTERED);
        helper.assertValueEqual(insert(handler, new ItemStack(Items.FLINT)), 0,
                "Flint left over after the filter stopped filtering input");
        helper.succeed();
    }

    private static int insert(ResourceHandler<ItemResource> handler, ItemStack stack) {
        try (var trial = Transaction.openRoot()) {
            return stack.getCount() - handler.insert(ItemResource.of(stack), stack.getCount(), trial);
        }
    }

    private static ItemPipeBlockEntity pipe(GameTestHelper helper, int x) {
        var pos = new BlockPos(x, 1, 2);
        helper.setBlock(pos, GTMaterialBlocks.ITEM_PIPE_BLOCKS.get(TagPrefix.pipeNormalItem.value(),
                GTMaterials.Tin.get()).get());
        var pipe = helper.getBlockEntity(pos, ItemPipeBlockEntity.class);
        pipe.setConnection(Direction.WEST, true, false);
        pipe.setConnection(Direction.EAST, true, false);
        return pipe;
    }

    private static int chestCount(GameTestHelper helper, int x) {
        var chest = helper.getBlockEntity(new BlockPos(x, 1, 2), ChestBlockEntity.class);
        int total = 0;
        for (int i = 0; i < chest.getContainerSize(); i++) total += chest.getItem(i).getCount();
        return total;
    }

    /**
     * Chests at x = 0 and 4 with pipes at 1 and 3 between them. Handlers are taken at both ends as the pipes are
     * placed and kept while the gap at 2 is closed, so the nets form and merge under them.
     */
    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CapabilityInvalidation")
    public static void pipeHandlerFollowsNetTest(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 1, 2), Blocks.CHEST);
        helper.setBlock(new BlockPos(4, 1, 2), Blocks.CHEST);
        var westPipe = pipe(helper, 1);
        pipe(helper, 3);
        var westCache = BlockCapabilityCache.create(Capabilities.Item.BLOCK, helper.getLevel(),
                helper.absolutePos(new BlockPos(1, 1, 2)), Direction.WEST);
        var eastCache = BlockCapabilityCache.create(Capabilities.Item.BLOCK, helper.getLevel(),
                helper.absolutePos(new BlockPos(3, 1, 2)), Direction.EAST);
        // read on the tick the pipes are placed, before their nets form, as a neighbour placed with them would
        var west = westCache.getCapability();
        var east = eastCache.getCapability();
        helper.runAfterDelay(2, () -> {
            TestUtils.assertNotNull(helper, west, "The west pipe has no item handler");
            TestUtils.assertNotNull(helper, east, "The east pipe has no item handler");
            var cobble = ItemResource.of(Items.COBBLESTONE);
            try (var tx = Transaction.openRoot()) {
                helper.assertValueEqual(west.insert(cobble, 4, tx), 0, "No route before the merge");
                tx.commit();
            }
            pipe(helper, 2);
            helper.runAfterDelay(2, () -> {
                try (var probe = Transaction.openRoot()) {
                    helper.assertValueEqual(west.insert(cobble, 4, probe), 4, "Simulated delivery to the east");
                    helper.assertValueEqual(westPipe.getTransferredItemCount(), 4, "Provisional pipe throughput");
                }
                helper.assertValueEqual(westPipe.getTransferredItemCount(), 0, "An aborted delivery used throughput");
                helper.assertValueEqual(chestCount(helper, 4), 0, "An aborted delivery left items in the east chest");
                try (var tx = Transaction.openRoot()) {
                    helper.assertValueEqual(west.insert(cobble, 4, tx), 4, "Delivery from the west after the merge");
                    helper.assertValueEqual(east.insert(ItemResource.of(Items.FLINT), 3, tx), 3,
                            "Delivery from the east after the merge");
                    tx.commit();
                }
                helper.assertValueEqual(westPipe.getTransferredItemCount(), 4, "Committed pipe throughput");
                helper.assertValueEqual(chestCount(helper, 4), 4, "Items in the east chest");
                helper.assertValueEqual(chestCount(helper, 0), 3, "Items in the west chest");
                helper.succeed();
            });
        });
    }

    private static CableBlockEntity cable(GameTestHelper helper, int x) {
        var pos = new BlockPos(x, 1, 2);
        helper.setBlock(pos, GTMaterialBlocks.CABLE_BLOCKS.get(TagPrefix.wireGtSingle.value(),
                GTMaterials.ManganesePhosphide.get()).get());
        var cable = helper.getBlockEntity(pos, CableBlockEntity.class);
        cable.setConnection(Direction.WEST, true, false);
        cable.setConnection(Direction.EAST, true, false);
        return cable;
    }

    /** As {@link #pipeHandlerFollowsNetTest}, with cables between two powered machines. */
    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CapabilityInvalidation")
    public static void cableHandlerFollowsNetTest(GameTestHelper helper) {
        var westFurnace = (TieredEnergyMachine) TestUtils.setMachine(helper, new BlockPos(0, 1, 2),
                GTMachines.ELECTRIC_FURNACE[GTValues.LV]);
        var eastFurnace = (TieredEnergyMachine) TestUtils.setMachine(helper, new BlockPos(4, 1, 2),
                GTMachines.ELECTRIC_FURNACE[GTValues.LV]);
        westFurnace.setFrontFacing(Direction.NORTH);
        eastFurnace.setFrontFacing(Direction.NORTH);
        cable(helper, 1);
        cable(helper, 3);
        var westCache = BlockCapabilityCache.create(GTCapability.CAPABILITY_ENERGY_CONTAINER, helper.getLevel(),
                helper.absolutePos(new BlockPos(1, 1, 2)), Direction.WEST);
        var eastCache = BlockCapabilityCache.create(GTCapability.CAPABILITY_ENERGY_CONTAINER, helper.getLevel(),
                helper.absolutePos(new BlockPos(3, 1, 2)), Direction.EAST);
        long lv = GTValues.V[GTValues.LV];
        // read on the tick the cables are placed, before their nets form
        var west = westCache.getCapability();
        var east = eastCache.getCapability();
        helper.runAfterDelay(2, () -> {
            TestUtils.assertNotNull(helper, west, "The west cable has no energy handler");
            TestUtils.assertNotNull(helper, east, "The east cable has no energy handler");
            helper.assertValueEqual(west.acceptEnergyFromNetwork(Direction.WEST, lv, 1), 0L,
                    "Amps accepted with no route");
            cable(helper, 2);
            helper.runAfterDelay(2, () -> {
                helper.assertValueEqual(west.acceptEnergyFromNetwork(Direction.WEST, lv, 1), 1L,
                        "Amps accepted at the west end after the nets merged");
                helper.assertValueEqual(east.acceptEnergyFromNetwork(Direction.EAST, lv, 1), 1L,
                        "Amps accepted at the east end after the nets merged");
                helper.assertValueEqual(eastFurnace.energyContainer.getEnergyStored(), lv, "Energy in the east");
                helper.assertValueEqual(westFurnace.energyContainer.getEnergyStored(), lv, "Energy in the west");
                helper.succeed();
            });
        });
    }
}
