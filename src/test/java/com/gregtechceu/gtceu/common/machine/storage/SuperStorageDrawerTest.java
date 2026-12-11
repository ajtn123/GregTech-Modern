package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.gametest.framework.AfterBatch;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The GTO edition's drawer-style super storage interaction, enabled for this batch only.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class SuperStorageDrawerTest {

    private static final BlockPos STORAGE = new BlockPos(2, 1, 2);

    @BeforeBatch(batch = "SuperStorageDrawer")
    public static void enableDrawerMode(ServerLevel level) {
        ConfigHolder.INSTANCE.machines.superStorageInteraction = ConfigHolder.MachineConfigs.SuperStorageInteraction.DRAWER;
    }

    @AfterBatch(batch = "SuperStorageDrawer")
    public static void restoreDefaultMode(ServerLevel level) {
        ConfigHolder.INSTANCE.machines.superStorageInteraction = ConfigHolder.MachineConfigs.SuperStorageInteraction.GTCEU;
    }

    /** The centre of the machine's front face, offset sideways by {@code sideways} blocks. */
    private static Vec3 frontPoint(GameTestHelper helper, MetaMachine machine, double sideways) {
        Direction front = machine.getFrontFacing();
        Direction side = front.getAxis() == Direction.Axis.Y ? Direction.EAST : front.getClockWise();
        return Vec3.atCenterOf(helper.absolutePos(STORAGE))
                .add(Vec3.atLowerCornerOf(front.getUnitVec3i()).scale(0.5))
                .add(Vec3.atLowerCornerOf(side.getUnitVec3i()).scale(sideways));
    }

    private static InteractionResult use(GameTestHelper helper, MetaMachine machine, ServerPlayer player,
                                         double sideways) {
        var hit = new BlockHitResult(frontPoint(helper, machine, sideways), machine.getFrontFacing(),
                helper.absolutePos(STORAGE), false);
        var context = new ExtendedUseOnContext(player, InteractionHand.MAIN_HAND, hit);
        return player.getMainHandItem().isEmpty() ? machine.onUse(context) : machine.onUseWithItem(context);
    }

    /** A survival player standing in front of the machine, looking at the middle of its display. */
    private static ServerPlayer playerFacing(GameTestHelper helper, MetaMachine machine) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        Vec3 target = frontPoint(helper, machine, 0);
        Vec3 eyes = target.add(Vec3.atLowerCornerOf(machine.getFrontFacing().getUnitVec3i()).scale(1.5));
        player.snapTo(eyes.x, eyes.y - player.getEyeHeight(), eyes.z);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, target);
        return player;
    }

    private static int count(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "SuperStorageDrawer")
    public static void chestDrawerInteractionTest(GameTestHelper helper) {
        var chest = (QuantumChestMachine) TestUtils.setMachine(helper, STORAGE, GTMachines.SUPER_CHEST[GTValues.LV]);
        var player = playerFacing(helper, chest);
        var inventory = player.getInventory();

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE, 64));
        helper.assertValueEqual(use(helper, chest, player, 0), InteractionResult.SUCCESS, "Display use result");
        helper.assertValueEqual(chest.getStoredAmount(), 64L, "Stored after one click");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The held stack was not inserted");

        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    // A quick second click also inserts every matching stack, and nothing else
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE));
                    inventory.setItem(5, new ItemStack(Items.COBBLESTONE, 64));
                    inventory.setItem(6, new ItemStack(Items.DIRT, 32));
                    use(helper, chest, player, 0);
                    helper.assertValueEqual(chest.getStoredAmount(), 129L, "Stored after a double click");
                    helper.assertValueEqual(count(player, Items.COBBLESTONE), 0, "Cobblestone left in the inventory");
                    helper.assertValueEqual(count(player, Items.DIRT), 32, "Dirt taken from the inventory");
                })
                .thenExecuteAfter(10, () -> {
                    // The frame around the display is not part of it
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE));
                    helper.assertValueEqual(use(helper, chest, player, 0.47), InteractionResult.PASS,
                            "Frame use result");
                    helper.assertValueEqual(chest.getStoredAmount(), 129L, "Stored after clicking the frame");
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

                    helper.assertTrue(chest.onLeftClick(player, InteractionHand.MAIN_HAND, chest.getFrontFacing()),
                            "Left click on the display was not handled");
                    helper.assertValueEqual(count(player, Items.COBBLESTONE), 1, "Cobblestone after one left click");
                    // Clicks in the same tick are throttled
                    chest.onLeftClick(player, InteractionHand.MAIN_HAND, chest.getFrontFacing());
                    helper.assertValueEqual(count(player, Items.COBBLESTONE), 1,
                            "Cobblestone after a second left click in the same tick");
                })
                .thenExecuteAfter(3, () -> {
                    player.setShiftKeyDown(true);
                    chest.onLeftClick(player, InteractionHand.MAIN_HAND, chest.getFrontFacing());
                    helper.assertValueEqual(count(player, Items.COBBLESTONE), 65,
                            "Cobblestone after a sneaking left click");
                    helper.assertValueEqual(chest.getStoredAmount(), 64L, "Stored after extracting");
                })
                .thenSucceed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "SuperStorageDrawer")
    public static void tankDrawerInteractionTest(GameTestHelper helper) {
        var tank = (QuantumTankMachine) TestUtils.setMachine(helper, STORAGE, GTMachines.SUPER_TANK[GTValues.LV]);
        var player = playerFacing(helper, tank);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.assertValueEqual(use(helper, tank, player, 0), InteractionResult.SUCCESS, "Display use result");
        helper.assertValueEqual(tank.getStoredAmount(), 1000L, "Stored after emptying a bucket");
        helper.assertTrue(tank.getStored().is(Fluids.WATER), "Stored fluid");
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "The bucket was not emptied");

        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    // A quick second click empties every fluid container in the inventory
                    player.getInventory().setItem(5, new ItemStack(Items.WATER_BUCKET));
                    use(helper, tank, player, 0);
                    helper.assertValueEqual(tank.getStoredAmount(), 2000L, "Stored after a double click");
                    helper.assertValueEqual(count(player, Items.WATER_BUCKET), 0, "Water buckets left");
                    helper.assertValueEqual(count(player, Items.BUCKET), 2, "Empty buckets");
                })
                .thenExecuteAfter(10, () -> {
                    // Left-clicking the display with a container fills it
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
                    helper.assertTrue(tank.onLeftClick(player, InteractionHand.MAIN_HAND, tank.getFrontFacing()),
                            "Left click on the display was not handled");
                    helper.assertValueEqual(tank.getStoredAmount(), 1000L, "Stored after filling a bucket");
                    helper.assertValueEqual(count(player, Items.WATER_BUCKET), 1, "Filled buckets");
                })
                .thenSucceed();
    }
}
