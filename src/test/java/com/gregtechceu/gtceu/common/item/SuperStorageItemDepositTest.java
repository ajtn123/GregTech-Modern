package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.item.datacomponents.LargeFluidContent;
import com.gregtechceu.gtceu.api.item.datacomponents.LargeItemContent;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.List;

/**
 * The GTO edition's bundle-like super storage items: a filled chest or tank item takes in what it is right-clicked
 * with in an inventory.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class SuperStorageItemDepositTest {

    /** Right-clicks {@code carried} onto the storage item in a slot; returns whether the click was handled. */
    private static boolean clickOnto(ItemStack storage, ItemStack[] carried, ServerPlayer player) {
        var slot = new Slot(new SimpleContainer(storage), 0, 0, 0);
        var access = SlotAccess.of(() -> carried[0], stack -> carried[0] = stack);
        return storage.getItem().overrideOtherStackedOnMe(storage, carried[0], slot, ClickAction.SECONDARY, player,
                access);
    }

    private static long storedItems(ItemStack chest) {
        return chest.getOrDefault(GTDataComponents.LARGE_ITEM_CONTENT, LargeItemContent.EMPTY).amount();
    }

    private static long storedFluid(ItemStack tank) {
        return tank.getOrDefault(GTDataComponents.LARGE_FLUID_CONTENT, LargeFluidContent.EMPTY).amount();
    }

    private static ItemStack chestWith(int tier, ItemStack item, long amount) {
        var chest = GTMachines.SUPER_CHEST[tier].asStack();
        chest.set(GTDataComponents.LARGE_ITEM_CONTENT, new LargeItemContent(item, amount));
        return chest;
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "SuperStorageItemDeposit")
    public static void chestItemDepositTest(GameTestHelper helper) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        var chest = chestWith(GTValues.LV, new ItemStack(Items.COBBLESTONE), 10);

        ItemStack[] carried = { new ItemStack(Items.COBBLESTONE, 32) };
        helper.assertTrue(clickOnto(chest, carried, player), "Matching click was not handled");
        helper.assertValueEqual(storedItems(chest), 42L, "Stored after a matching click");
        helper.assertTrue(carried[0].isEmpty(), "Matching items left in the cursor");

        carried[0] = new ItemStack(Items.DIRT, 32);
        helper.assertTrue(clickOnto(chest, carried, player), "Other click was not handled");
        helper.assertValueEqual(storedItems(chest), 42L, "Stored after clicking another item");
        helper.assertValueEqual(carried[0].getCount(), 32, "Other items taken from the cursor");

        // The chest in the cursor, clicked onto a slot
        var slot = new Slot(new SimpleContainer(new ItemStack(Items.COBBLESTONE, 20)), 0, 0, 0);
        helper.assertTrue(chest.getItem().overrideStackedOnOther(chest, slot, ClickAction.SECONDARY, player),
                "Click onto a slot was not handled");
        helper.assertValueEqual(storedItems(chest), 62L, "Stored after clicking onto a slot");
        helper.assertTrue(slot.getItem().isEmpty(), "Matching items left in the slot");

        // A container item is drained of matching items, and keeps the rest
        var shulker = new ItemStack(Items.SHULKER_BOX);
        shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(
                List.of(new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.DIRT, 8))));
        carried[0] = shulker;
        helper.assertTrue(clickOnto(chest, carried, player), "Container click was not handled");
        helper.assertValueEqual(storedItems(chest), 78L, "Stored after draining a container");
        var left = carried[0].getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyItemCopyStream().toList();
        helper.assertValueEqual(left.size(), 1, "Stacks left in the container");
        helper.assertTrue(left.getFirst().is(Items.DIRT), "The container lost its other items");

        // Capacity is respected
        var full = chestWith(GTValues.ULV, new ItemStack(Items.COBBLESTONE), (1L << 19) - 5);
        carried[0] = new ItemStack(Items.COBBLESTONE, 32);
        clickOnto(full, carried, player);
        helper.assertValueEqual(storedItems(full), 1L << 19, "Stored in a nearly full chest");
        helper.assertValueEqual(carried[0].getCount(), 27, "Items left over a nearly full chest");

        // An empty chest keeps the vanilla behaviour
        var empty = GTMachines.SUPER_CHEST[GTValues.LV].asStack();
        carried[0] = new ItemStack(Items.COBBLESTONE, 32);
        helper.assertFalse(clickOnto(empty, carried, player), "An empty chest handled the click");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "SuperStorageItemDeposit")
    public static void tankItemDepositTest(GameTestHelper helper) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        var tank = GTMachines.SUPER_TANK[GTValues.LV].asStack();
        tank.set(GTDataComponents.LARGE_FLUID_CONTENT, new LargeFluidContent(new FluidStack(Fluids.WATER, 1), 1000));

        ItemStack[] carried = { new ItemStack(Items.WATER_BUCKET) };
        helper.assertTrue(clickOnto(tank, carried, player), "Bucket click was not handled");
        helper.assertValueEqual(storedFluid(tank), 2000L, "Stored after a bucket");
        helper.assertTrue(carried[0].is(Items.BUCKET), "The bucket was not emptied");

        // A stack of buckets gives one up and hands the empty bucket to the player
        carried[0] = new ItemStack(Items.WATER_BUCKET, 2);
        clickOnto(tank, carried, player);
        helper.assertValueEqual(storedFluid(tank), 3000L, "Stored after a stack of buckets");
        helper.assertValueEqual(carried[0].getCount(), 1, "Water buckets left in the cursor");
        helper.assertValueEqual(player.getInventory().countItem(Items.BUCKET), 1, "Empty buckets given back");

        // Lava does not mix in
        carried[0] = new ItemStack(Items.LAVA_BUCKET);
        clickOnto(tank, carried, player);
        helper.assertTrue(carried[0].is(Items.LAVA_BUCKET), "Lava was taken into a water tank");

        var empty = GTMachines.SUPER_TANK[GTValues.LV].asStack();
        carried[0] = new ItemStack(Items.WATER_BUCKET);
        helper.assertFalse(clickOnto(empty, carried, player), "An empty tank handled the click");
        helper.succeed();
    }
}
