package com.gregtechceu.gtceu.utils;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import org.joml.Vector3f;

/**
 * The structure preview's free camera moves like creative flight.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class FlyMovementTest {

    private static void near(GameTestHelper helper, Vector3f actual, float x, float y, float z, String what) {
        helper.assertTrue(actual.distance(x, y, z) < 1e-4f, what + ": " + actual);
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "FlyMovement")
    public static void flyMovementTest(GameTestHelper helper) {
        var downward = new Vector3f(0, -1, 1).normalize();
        near(helper, FlyMovement.direction(downward, 1, 0, 0), 0, 0, 1, "Forward while looking down");
        near(helper, FlyMovement.direction(downward, -1, 0, 0), 0, 0, -1, "Backward");
        near(helper, FlyMovement.direction(new Vector3f(1, 0, 0), 0, 1, 0), 0, 0, 1, "Right of +X");
        near(helper, FlyMovement.direction(new Vector3f(0, 0, 1), 0, 1, 0), -1, 0, 0, "Right of +Z");
        near(helper, FlyMovement.direction(new Vector3f(0, -1, 0), 1, 0, 0), 0, 0, 1, "Straight down");
        near(helper, FlyMovement.direction(downward, 0, 0, 1), 0, 1, 0, "Up");
        near(helper, FlyMovement.direction(downward, 0, 0, 0), 0, 0, 0, "Still");
        helper.assertTrue(Math.abs(FlyMovement.direction(downward, 1, 1, 1).length() - 1) < 1e-4f,
                "Diagonal is faster");
        helper.succeed();
    }
}
