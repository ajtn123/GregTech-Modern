package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.api.transfer.resource.FluidContainer;
import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.fluid.potion.PotionFluidHelper;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/** Behaviour at the boundary between GT storage and NeoForge automation. */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ResourceTransferTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ResourceTransfer")
    public static void inventoryCommitAndReload(GameTestHelper helper) {
        var items = new CustomItemStackHandler(3);
        items.setUniqueItems(true);
        var updates = new AtomicInteger();
        items.setOnContentsChanged(updates::incrementAndGet);
        var coal = ItemResource.of(Items.COAL);
        try (var root = Transaction.openRoot()) {
            helper.assertValueEqual(items.insert(2, coal, 50, root), 50, "First fill");
            helper.assertValueEqual(items.insert(1, coal, 1, root), 0, "Anti-clog during transfer");
            try (var inner = Transaction.open(root)) {
                helper.assertValueEqual(items.extract(2, coal, 12, inner), 12, "Nested extraction");
            }
            helper.assertValueEqual(items.getAmountAsInt(2), 50, "Nested rollback");
            helper.assertValueEqual(updates.get(), 0, "No changes published before commit");
            root.commit();
        }
        helper.assertValueEqual(updates.get(), 1, "One committed slot change");
        var provider = helper.getLevel().registryAccess();
        var saved = items.serializeNBT(provider);
        helper.assertTrue(saved.contains("Size") && saved.contains("Items") && saved.contains("AntiClog"),
                "Persist the machine's sparse slot format and anti-clog flag");
        var copy = new CustomItemStackHandler(1);
        copy.setStackInSlot(0, new ItemStack(Items.DIRT));
        copy.deserializeNBT(provider, saved);
        helper.assertTrue(copy.size() == 3 && copy.getResource(0).isEmpty() && copy.getResource(2).equals(coal) &&
                copy.getAmountAsInt(2) == 50 && copy.isUniqueItems(), "Reload only the occupied slots");

        var drops = List.of(new ItemStack(Items.DIAMOND, 64), new ItemStack(Items.DIRT, 64),
                new ItemStack(Items.EMERALD));
        helper.assertFalse(GTTransferUtils.addItemsToItemHandler(copy, false, drops), "Last drop has nowhere to go");
        helper.assertTrue(copy.getResource(0).isEmpty() && copy.getResource(1).isEmpty(),
                "A rejected batch must restore every slot");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ResourceTransfer")
    public static void filteredFluidTransactions(GameTestHelper helper) {
        var tank = new CustomFluidTank(2000, stack -> stack.is(Fluids.WATER));
        var water = FluidResource.of(Fluids.WATER);
        var updates = new AtomicInteger();
        tank.setOnContentsChanged(updates::incrementAndGet);
        try (var root = Transaction.openRoot()) {
            helper.assertValueEqual(tank.insert(FluidResource.of(Fluids.LAVA), 1, root), 0, "Fluid filter");
            try (var inner = Transaction.open(root)) {
                helper.assertValueEqual(tank.insert(water, 1200, inner), 1200, "Nested fill");
                inner.commit();
            }
            helper.assertValueEqual(tank.getFluidAmount(), 1200, "Nested changes are visible to the parent");
        }
        helper.assertTrue(tank.isEmpty() && updates.get() == 0, "Outer rollback also discards notifications");
        var amount = water.toStack(1600);
        helper.assertValueEqual(tank.fill(amount, true), 1600, "Simulated fill");
        helper.assertTrue(tank.isEmpty(), "Simulation leaves no fluid");
        tank.fill(amount, false);
        var smaller = new CustomFluidTank(1000);
        helper.assertFalse(GTTransferUtils.transferExactFluidStack(tank, smaller, amount), "Refuse a partial batch");
        helper.assertTrue(tank.getFluidAmount() == 1600 && smaller.isEmpty() && updates.get() == 1,
                "A failed exact transfer must be silent and lossless");
        var provider = helper.getLevel().registryAccess();
        var copy = new CustomFluidTank(2000);
        copy.deserializeNBT(provider, tank.serializeNBT(provider));
        helper.assertTrue(copy.getResource(0).equals(water) && copy.getFluidAmount() == 1600, "Fluid reload");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ResourceTransfer")
    public static void containerReplacement(GameTestHelper helper) {
        var tank = new CustomFluidTank(2000);
        var inventory = new CustomItemStackHandler(1);
        var bucket = new ItemStack(Items.WATER_BUCKET);
        var empty = StorageInteraction.transferContainers(bucket, tank, inventory, null, 1, false);
        helper.assertTrue(empty.is(Items.BUCKET) && tank.getFluidAmount() == 1000 &&
                bucket.is(Items.WATER_BUCKET), "Empty one container without changing the recipe input");
        inventory.setStackInSlot(0, new ItemStack(Items.DIRT, 64));
        var pair = new ItemStack(Items.BUCKET, 2);
        var rest = StorageInteraction.transferContainers(pair, tank, inventory, null, 1, true);
        helper.assertTrue(rest.is(Items.BUCKET) && rest.getCount() == 2 && tank.getFluidAmount() == 1000 &&
                inventory.getStackInSlot(0).is(Items.DIRT), "No space for the returned container");
        inventory.setStackInSlot(0, ItemStack.EMPTY);
        rest = StorageInteraction.transferContainers(pair, tank, inventory, null, 1, true);
        helper.assertTrue(rest.is(Items.BUCKET) && rest.getCount() == 1 && tank.isEmpty() &&
                inventory.getStackInSlot(0).is(Items.WATER_BUCKET), "Stow a filled bucket and consume one empty bucket");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ResourceTransfer")
    public static void largeStorageRollback(GameTestHelper helper) {
        int tier = GTMachines.QUANTUM_CHEST[GTValues.UIV] != null ? GTValues.UIV : GTValues.IV;
        var chest = (QuantumChestMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.QUANTUM_CHEST[tier]);
        var tank = (QuantumTankMachine) TestUtils.setMachine(helper, new BlockPos(3, 1, 1),
                GTMachines.QUANTUM_TANK[tier]);
        var diamond = ItemResource.of(Items.DIAMOND);
        var water = FluidResource.of(Fluids.WATER);
        int first = tier == GTValues.UIV ? Integer.MAX_VALUE : 65536;
        long amount = (long) first + 512;
        try (var fill = Transaction.openRoot()) {
            helper.assertValueEqual(chest.cache.insert(diamond, first, fill), first, "First item batch");
            helper.assertValueEqual(tank.cache.insert(water, first, fill), first, "First fluid batch");
            helper.assertValueEqual(chest.cache.insert(diamond, 512, fill), 512, "Second item batch");
            helper.assertValueEqual(tank.cache.insert(water, 512, fill), 512, "Second fluid batch");
            fill.commit();
        }
        try (var root = Transaction.openRoot()) {
            try (var inner = Transaction.open(root)) {
                helper.assertValueEqual(chest.cache.extract(diamond, 612, inner), 612, "Large chest extraction");
                helper.assertValueEqual(tank.cache.extract(water, 612, inner), 612, "Large tank extraction");
                inner.commit();
            }
            helper.assertTrue(chest.cache.getAmountAsLong(0) == amount - 612 &&
                    tank.cache.getAmountAsLong(0) == amount - 612, "Read after write across the integer boundary");
        }
        helper.assertTrue(chest.cache.getAmountAsLong(0) == amount && tank.cache.getAmountAsLong(0) == amount,
                "Restore full long quantities, including the amount above Integer.MAX_VALUE");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ResourceTransfer")
    public static void networkBufferRollback(GameTestHelper helper) {
        if (GTCEu.Mods.isAE2Loaded()) checkNetworkBuffer(helper);
        helper.succeed();
    }

    private static void checkNetworkBuffer(GameTestHelper helper) {
        var keys = new KeyStorage();
        var item = AEItemKey.of(Items.DIAMOND);
        var water = AEFluidKey.of(Fluids.WATER);
        var updates = new AtomicInteger();
        keys.setOnContentsChanged(updates::incrementAndGet);
        try (var root = Transaction.openRoot()) {
            keys.insert(item, Integer.MAX_VALUE, Long.MAX_VALUE, root);
            try (var child = Transaction.open(root)) {
                keys.insert(item, 34, Long.MAX_VALUE, child);
                keys.insert(water, 1000, Long.MAX_VALUE, child);
                child.commit();
            }
            helper.assertValueEqual(keys.storage.getLong(item), Integer.MAX_VALUE + 34L, "One key across two batches");
        }
        helper.assertTrue(keys.isEmpty() && updates.get() == 0, "Aborted network output cannot leave ghost keys");
        try (var root = Transaction.openRoot()) {
            keys.insert(item, 3, Long.MAX_VALUE, root);
            try (var child = Transaction.open(root)) {
                keys.insert(item, 2, Long.MAX_VALUE, child);
            }
            helper.assertValueEqual(keys.insert(water, 1200, 1000, root), 1000, "ME output cap");
            root.commit();
        }
        helper.assertTrue(keys.storage.getLong(item) == 3 && keys.storage.getLong(water) == 1000 && updates.get() == 1,
                "Publish exactly one buffer update when the transaction commits");
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ResourceTransfer")
    public static void potionBottles(GameTestHelper helper) {
        var bottle = Objects.requireNonNull(FluidContainer.open(new ItemStack(Items.GLASS_BOTTLE)));
        int capacity = PotionFluidHelper.BOTTLE_AMOUNT;
        var potion = PotionFluidHelper.getFluidFromPotion(Potions.SWIFTNESS, capacity);
        var fluid = FluidResource.of(potion);
        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(bottle.handler().insert(fluid, capacity - 1, tx), 0, "Reject a partial bottle");
            helper.assertValueEqual(bottle.handler().insert(fluid, capacity, tx), capacity, "Fill the bottle");
            helper.assertTrue(bottle.result().is(Items.POTION), "New item type is visible in the transaction");
        }
        helper.assertTrue(bottle.result().is(Items.GLASS_BOTTLE), "Roll back the item type change");
        helper.assertValueEqual(StackTransfer.fill(bottle.handler(), potion, false), capacity, "Fill one bottle");
        var filled = Objects.requireNonNull(FluidContainer.open(bottle.result()));
        helper.assertTrue(StackTransfer.drain(filled.handler(), capacity - 1, false).isEmpty(), "No partial drain");
        var drained = StackTransfer.drain(filled.handler(), capacity, false);
        helper.assertTrue(drained.getAmount() == capacity && fluid.matches(drained) &&
                filled.result().is(Items.GLASS_BOTTLE), "Preserve the potion and return one empty bottle");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ResourceTransfer")
    public static void spoilableMerge(GameTestHelper helper) {
        var inventory = new CustomItemStackHandler(1);
        var creation = GTDataComponents.SPOILABLE_CREATION_TIME.get();
        var existing = new ItemStack(Objects.requireNonNull(GTItems.SPOILABLE_4).get(), 60);
        existing.set(creation, 1000L);
        var incoming = existing.copyWithCount(12);
        incoming.set(creation, 680L);
        inventory.setStackInSlot(0, existing);
        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(inventory.insert(ItemResource.of(incoming), 12, tx), 4, "Only four items fit");
            helper.assertTrue(inventory.getStackInSlot(0).get(creation) == 980L, "Only average the accepted items");
        }
        helper.assertTrue(inventory.getAmountAsInt(0) == 60 && inventory.getStackInSlot(0).get(creation) == 1000L &&
                incoming.get(creation) == 680L, "Aborting a merge preserves both original timestamps");
        var remaining = inventory.insertItem(0, incoming, false);
        helper.assertTrue(remaining.getCount() == 8 && remaining.get(creation) == 680L &&
                inventory.getAmountAsInt(0) == 64 && inventory.getStackInSlot(0).get(creation) == 980L,
                "A committed merge must not age the remainder");
        helper.succeed();
    }
}
