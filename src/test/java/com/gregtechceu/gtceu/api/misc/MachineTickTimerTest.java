package com.gregtechceu.gtceu.api.misc;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The tick time Jade shows: a watched machine's ticks are timed and averaged per game tick.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class MachineTickTimerTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "MachineTickTimer")
    public static void watchedMachineIsTimedTest(GameTestHelper helper) {
        var machine = TestUtils.setMachine(helper, new BlockPos(2, 1, 2), GTMachines.ELECTRIC_FURNACE[GTValues.LV]);
        long start = helper.getLevel().getGameTime();
        var timer = machine.watchTickTime();
        helper.runAfterDelay(20, () -> {
            long now = helper.getLevel().getGameTime();
            helper.assertTrue(timer.ticksCovered(now) >= 19, "The timer covers " + timer.ticksCovered(now) + " ticks");
            helper.assertTrue(timer.averageNanos(now) > 0, "No tick time was recorded");
            helper.assertTrue(timer.maxNanos(now) >= timer.averageNanos(now), "The slowest tick is below the average");
            helper.assertTrue(timer.isWatched(start + MachineTickTimer.WATCH_TICKS), "The watch ended early");
            helper.assertFalse(timer.isWatched(start + MachineTickTimer.WATCH_TICKS + 1), "The watch never ends");
            helper.succeed();
        });
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "MachineTickTimer")
    public static void averageCountsIdleTicksTest(GameTestHelper helper) {
        var timer = new MachineTickTimer();
        timer.watch(100);
        timer.record(101, 4000);
        timer.record(101, 2000);
        timer.record(104, 3000);
        // Ticks 100 to 104 before 105: 9000 ns over 5 ticks
        helper.assertValueEqual(timer.ticksCovered(105), 5, "Ticks covered");
        helper.assertTrue(Math.abs(timer.averageNanos(105) - 1800) < 1e-9, "Average " + timer.averageNanos(105));
        helper.assertValueEqual(timer.maxNanos(105), 6000L, "Slowest tick");
        // While the watch goes on, the window keeps only the last WINDOW ticks
        timer.watch(150);
        long later = 101 + MachineTickTimer.WINDOW + 1;
        helper.assertValueEqual(timer.maxNanos(later), 3000L, "Slowest tick after the window moved");
        // After a gap the watch starts afresh
        timer.watch(400);
        helper.assertValueEqual(timer.ticksCovered(401), 1, "Ticks covered after a gap");
        helper.assertValueEqual(timer.maxNanos(401), 0L, "Old ticks kept after a gap");
        helper.succeed();
    }
}
