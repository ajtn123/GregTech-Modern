// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class GTValuesTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "GTValues")
    public static void threadLocalRolls(GameTestHelper helper) throws Exception {
        var main = GTValues.random();
        helper.assertTrue(main == GTValues.random(), "Reuse one GT stream per thread");
        var result = new FutureTask<>(() -> {
            var worker = GTValues.random();
            if (worker == main) return false;
            worker.setSeed(73L);
            var expected = RandomSource.createThreadLocalInstance(73L);
            return GTValues.random().nextInt(100) == expected.nextInt(100) &&
                    GTValues.random().nextLong() == expected.nextLong();
        });
        Thread.ofPlatform().daemon().start(result);
        helper.assertTrue(result.get(5, TimeUnit.SECONDS), "Worker rolls use a distinct reproducible stream");
        helper.succeed();
    }
}
