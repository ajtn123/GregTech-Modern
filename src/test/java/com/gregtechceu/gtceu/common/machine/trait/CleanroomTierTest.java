package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.Set;

/**
 * GTO's tiered cleanrooms: a cleanroom serves recipes of its own tier and below.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class CleanroomTierTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CleanroomTier")
    public static void sterileServesPlainTest(GameTestHelper helper) {
        var receiver = new CleanroomReceiverTrait();
        helper.assertFalse(receiver.hasActiveCleanroom(CleanroomType.CLEANROOM), "No cleanroom served a recipe");

        var sterile = new CleanroomProviderTrait(Set.of(CleanroomType.STERILE_CLEANROOM));
        receiver.setCleanroomProvider(sterile);
        helper.assertFalse(receiver.hasActiveCleanroom(CleanroomType.CLEANROOM), "An unclean cleanroom served");
        sterile.setActive(true);
        helper.assertTrue(receiver.hasActiveCleanroom(CleanroomType.STERILE_CLEANROOM),
                "A sterile cleanroom did not serve sterile recipes");
        helper.assertTrue(receiver.hasActiveCleanroom(CleanroomType.CLEANROOM),
                "A sterile cleanroom did not serve plain cleanroom recipes");

        var plain = new CleanroomProviderTrait(Set.of(CleanroomType.CLEANROOM));
        plain.setActive(true);
        receiver.setCleanroomProvider(plain);
        helper.assertTrue(receiver.hasActiveCleanroom(CleanroomType.CLEANROOM),
                "A plain cleanroom did not serve plain recipes");
        helper.assertFalse(receiver.hasActiveCleanroom(CleanroomType.STERILE_CLEANROOM),
                "A plain cleanroom served sterile recipes");
        helper.succeed();
    }
}
