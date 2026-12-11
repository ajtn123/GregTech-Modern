package com.gregtechceu.gtceu.common.pipelike.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.blockentity.ItemPipeBlockEntity;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * An item pipe network keeps its routes when only the contents at their ends change, and still finds an inventory
 * newly placed beside it.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ItemRouteCacheTest {

    private static ItemPipeBlockEntity pipe(GameTestHelper helper, int x) {
        var pos = new BlockPos(x, 1, 2);
        helper.setBlock(pos, GTMaterialBlocks.ITEM_PIPE_BLOCKS.get(TagPrefix.pipeNormalItem.value(),
                GTMaterials.Tin.get()).get());
        return helper.getBlockEntity(pos, ItemPipeBlockEntity.class);
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ItemRouteCache")
    public static void routesSurviveContentChangesTest(GameTestHelper helper) {
        var p0 = pipe(helper, 0);
        var p1 = pipe(helper, 1);
        var p2 = pipe(helper, 2);
        p0.setConnection(Direction.EAST, true, false);
        p1.setConnection(Direction.WEST, true, false);
        p1.setConnection(Direction.EAST, true, false);
        p2.setConnection(Direction.WEST, true, false);
        p2.setConnection(Direction.EAST, true, false);
        p1.setConnection(Direction.NORTH, true, false);
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.CHEST);
        // the network forms on the next tick
        helper.runAfterDelay(2, () -> check(helper, p0));
    }

    private static void check(GameTestHelper helper, ItemPipeBlockEntity p0) {
        var net = (ItemPipeNet) p0.getPipeNet();

        var routes = net.getNetData(p0.getBlockPos(), Direction.WEST, ItemRoutePathSet.FULL);
        helper.assertValueEqual(routes.size(), 1, "Routes to the first chest");

        // a change in the chest's contents leaves the routes as they were
        var chest = helper.getBlockEntity(new BlockPos(3, 1, 2), ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 16));
        chest.setChanged();
        helper.assertTrue(net.getNetData(p0.getBlockPos(), Direction.WEST, ItemRoutePathSet.FULL) == routes,
                "The routes were rebuilt after only the chest's contents changed");

        // a chest placed at the open side of the middle pipe joins them
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.CHEST);
        helper.getBlockEntity(new BlockPos(1, 1, 1), ChestBlockEntity.class).setChanged();
        helper.assertValueEqual(net.getNetData(p0.getBlockPos(), Direction.WEST, ItemRoutePathSet.FULL).size(), 2,
                "Routes after a second chest was placed");
        helper.succeed();
    }
}
