package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.behavior.InfiniteSprayCanBehaviour;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The GTO edition's infinite spray can: it paints in the selected colour, one block at a time, and never runs out.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class InfiniteSprayCanTest {

    private static void spray(GameTestHelper helper, ServerPlayer player, ItemStack can, BlockPos pos) {
        var abs = helper.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        can.getItem().onItemUseFirst(can, new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "InfiniteSprayCan")
    public static void paintsWithoutRunningOutTest(GameTestHelper helper) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        var can = GTItems.INFINITE_SPRAY_CAN.asStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, can);
        InfiniteSprayCanBehaviour.setColorSlot(can, DyeColor.RED.getId());

        // Sneaking does not chain to the neighbours
        player.setShiftKeyDown(true);
        for (int x = 1; x <= 3; x++) helper.setBlock(new BlockPos(x, 1, 2), Blocks.WHITE_WOOL);
        for (int i = 0; i < 50; i++) spray(helper, player, can, new BlockPos(2, 1, 2));
        helper.assertBlockPresent(Blocks.RED_WOOL, new BlockPos(2, 1, 2));
        helper.assertBlockPresent(Blocks.WHITE_WOOL, new BlockPos(1, 1, 2));
        helper.assertBlockPresent(Blocks.WHITE_WOOL, new BlockPos(3, 1, 2));
        helper.assertTrue(player.getMainHandItem().is(GTItems.INFINITE_SPRAY_CAN.asItem()) &&
                player.getMainHandItem().getCount() == 1, "The can was used up");

        InfiniteSprayCanBehaviour.setColorSlot(can, InfiniteSprayCanBehaviour.SOLVENT_SLOT);
        helper.assertTrue(InfiniteSprayCanBehaviour.getColor(can) == null, "The solvent slot has a colour");
        spray(helper, player, can, new BlockPos(2, 1, 2));
        helper.assertBlockPresent(Blocks.WHITE_WOOL, new BlockPos(2, 1, 2));
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "InfiniteSprayCan")
    public static void colorCyclesAroundTest(GameTestHelper helper) {
        var can = GTItems.INFINITE_SPRAY_CAN.asStack();
        helper.assertValueEqual(InfiniteSprayCanBehaviour.getColorSlot(can), 0, "Default slot");
        InfiniteSprayCanBehaviour.cycle(can, -1);
        helper.assertValueEqual(InfiniteSprayCanBehaviour.getColorSlot(can), InfiniteSprayCanBehaviour.SOLVENT_SLOT,
                "Slot before the first");
        InfiniteSprayCanBehaviour.cycle(can, 1);
        helper.assertValueEqual(InfiniteSprayCanBehaviour.getColorSlot(can), 0, "Slot after the last");
        InfiniteSprayCanBehaviour.cycle(can, 1);
        helper.assertValueEqual(InfiniteSprayCanBehaviour.getColor(can), DyeColor.ORANGE, "Colour after white");
        helper.succeed();
    }
}
