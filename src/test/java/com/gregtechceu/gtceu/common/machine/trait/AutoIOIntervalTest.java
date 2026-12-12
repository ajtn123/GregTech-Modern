package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.machine.storage.BufferMachine;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.gametest.framework.AfterBatch;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The {@code autoIOInterval} config: buses and machines with auto-output move their contents to a neighbour once per
 * interval. GregTech Modern 8 uses 5 ticks; the GTO edition uses 20.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class AutoIOIntervalTest {

    private static final int WINDOW = 60;
    // ticks before counting starts, so the machines are ticking when the window opens
    private static final int WARMUP = 20;

    @BeforeBatch(batch = "AutoIOInterval")
    public static void slowAutoIO(ServerLevel level) {
        ConfigHolder.INSTANCE.machines.autoIOInterval = 20;
    }

    @AfterBatch(batch = "AutoIOInterval")
    public static void restoreAutoIO(ServerLevel level) {
        ConfigHolder.INSTANCE.machines.autoIOInterval = 5;
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "AutoIOInterval", timeoutTicks = WARMUP + WINDOW + 20)
    public static void autoIOIntervalOf20Test(GameTestHelper helper) {
        checkTransfers(helper, 20);
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "AutoIOIntervalDefault", timeoutTicks = WARMUP + WINDOW + 20)
    public static void autoIOIntervalDefaultTest(GameTestHelper helper) {
        checkTransfers(helper, 5);
    }

    /**
     * An output bus and a buffer with item auto-output, each in front of a chest and topped up every tick. Over
     * {@link #WINDOW} ticks after a warm-up, each chest must fill exactly once per interval.
     */
    private static void checkTransfers(GameTestHelper helper, int interval) {
        helper.assertValueEqual(ConfigHolder.INSTANCE.machines.autoIOInterval, interval, "autoIOInterval");

        var bus = (ItemBusPartMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.ITEM_EXPORT_BUS[GTValues.LV]);
        var busChest = new BlockPos(1, 1, 1).relative(bus.getFrontFacing());
        helper.setBlock(busChest, Blocks.CHEST);

        var buffer = (BufferMachine) TestUtils.setMachine(helper, new BlockPos(3, 1, 3),
                GTMachines.BUFFER[GTValues.LV]);
        var bufferChest = new BlockPos(3, 2, 3);
        helper.setBlock(bufferChest, Blocks.CHEST);
        buffer.autoOutput.setItemOutputDirection(Direction.UP);
        buffer.autoOutput.setAllowAutoOutputItems(true);

        var sources = new MetaMachine[] { bus, buffer };
        var inventories = new IItemHandlerModifiable[] { bus.getInventory(), buffer.getInventory() };
        var chests = new BlockPos[] { busChest, bufferChest };
        int[] last = new int[2];
        int[] transfers = new int[2];
        int[] ticks = { 0 };

        helper.onEachTick(() -> {
            if (ticks[0] > WARMUP + WINDOW) return;
            for (int i = 0; i < 2; i++) {
                int inChest = count(helper, chests[i]);
                if (ticks[0] > WARMUP && inChest > last[i]) transfers[i]++;
                last[i] = inChest;
                var stack = inventories[i].getStackInSlot(0);
                inventories[i].setStackInSlot(0, new ItemStack(Items.FLINT, stack.getCount() + 1));
            }
            ticks[0]++;
        });
        helper.runAtTickTime(WARMUP + WINDOW + 5, () -> {
            for (int i = 0; i < 2; i++) {
                helper.assertValueEqual(transfers[i], WINDOW / interval,
                        sources[i].getDefinition().getName() + " transfers in " + WINDOW + " ticks");
            }
            helper.succeed();
        });
    }

    private static int count(GameTestHelper helper, BlockPos pos) {
        ChestBlockEntity chest = TestUtils.getBlockEntity(helper, pos);
        int total = 0;
        for (int i = 0; i < chest.getContainerSize(); i++) {
            total += chest.getItem(i).getCount();
        }
        return total;
    }
}
