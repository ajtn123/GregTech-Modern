package com.gregtechceu.gtceu.api.capability;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.compat.EUToFEProvider;
import com.gregtechceu.gtceu.api.capability.compat.EnergyStorageList;
import com.gregtechceu.gtceu.api.capability.compat.FeCompat;
import com.gregtechceu.gtceu.api.item.capability.ElectricItem;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.InfiniteEnergyHandler;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.List;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ForgeEnergyTransferTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ForgeEnergy")
    public static void aggregateTransfer(GameTestHelper helper) {
        var locked = new SimpleEnergyHandler(20, 20, 0, 4);
        var accessible = new SimpleEnergyHandler(20, 20, 20, 5);
        var source = new EnergyStorageList(List.of(locked, accessible));
        var sink = new SimpleEnergyHandler(20);
        try (var root = Transaction.openRoot()) {
            helper.assertValueEqual(EnergyHandlerUtil.move(source, sink, 8, root), 5,
                    "Skip the locked store and count only the available energy");
            helper.assertValueEqual(source.getAmountAsLong(), 4L, "Only the locked charge remains");
            helper.assertValueEqual(sink.getAmountAsLong(), 5L, "The receiver got the same amount");
        }
        helper.assertValueEqual(source.getAmountAsLong(), 9L, "Both sources roll back with the caller");
        helper.assertValueEqual(sink.getAmountAsLong(), 0L, "The receiver rolls back with the caller");
        var single = new EnergyStorageList(List.of(accessible));
        try (var root = Transaction.openRoot()) {
            helper.assertValueEqual(single.extract(5, root), 5, "Full extraction returns the amount taken");
            helper.assertValueEqual(single.extract(5, root), 0, "Empty storage returns zero");
            helper.assertValueEqual(source.insert(19, root), 19, "Insertion continues into the second store");
            root.commit();
        }
        helper.assertValueEqual(locked.getAmountAsLong(), 20L, "First store filled");
        helper.assertValueEqual(accessible.getAmountAsLong(), 3L, "Only the remainder went into the second store");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ForgeEnergy")
    public static void transactionalItem(GameTestHelper helper) {
        int ratio = FeCompat.ratio(false);
        var stack = Items.IRON_PICKAXE.getDefaultInstance();
        // Use a real integer component and ItemAccess without registering a test battery.
        var handler = new ItemAccessEnergyHandler(ItemAccess.forStack(stack), DataComponents.REPAIR_COST, 4 * ratio - 1);
        try (var root = Transaction.openRoot()) {
            helper.assertValueEqual(FeCompat.insertEu(handler, Long.MAX_VALUE, root), 3L,
                    "Only three whole EU fit");
            helper.assertValueEqual(handler.getAmountAsLong(), 3L * ratio, "No fractional EU left in the item");
            try (var nested = Transaction.open(root)) {
                helper.assertValueEqual(FeCompat.extractEu(handler, 2, nested), 2L, "Nested withdrawal");
            }
            helper.assertValueEqual(handler.getAmountAsLong(), 3L * ratio, "Nested withdrawal rolled back");
        }
        helper.assertValueEqual(handler.getAmountAsLong(), 0L, "Quoting a charge did not alter the item");
        helper.assertValueEqual(FeCompat.insertEu(handler, 3, null), 3L, "Commit three EU");
        helper.assertValueEqual(stack.getOrDefault(DataComponents.REPAIR_COST, 0), 3 * ratio, "The actual stack changed");
        helper.assertValueEqual(FeCompat.insertEu(handler, 1, null), 0L, "Do not charge a fraction of an EU");
        helper.assertValueEqual(handler.getAmountAsLong(), 3L * ratio, "A rejected charge leaves no residue");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ForgeEnergy")
    public static void inconsistentRetry(GameTestHelper helper) {
        int ratio = FeCompat.ratio(false);
        // The receiver always accepts one FE less than requested, even on the rounded retry.
        var handler = new SimpleEnergyHandler(6 * ratio) {

            @Override
            public int insert(int amount, TransactionContext tx) {
                return super.insert(Math.max(0, amount - 1), tx);
            }
        };
        long accepted = FeCompat.insertEu(handler, 6, null);
        helper.assertValueEqual(accepted, ratio == 1 ? 5L : 0L, "Only bill a whole transfer");
        helper.assertValueEqual(handler.getAmountAsLong(), accepted * ratio, "No FE leaked from either attempt");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ForgeEnergy")
    public static void shortDischarge(GameTestHelper helper) {
        var source = new ElectricItem(GTItems.BATTERY_LV_LITHIUM.asStack(), 64, GTValues.LV, true, true) {

            @Override
            public long discharge(long amount, int tier, boolean ignoreLimit, boolean external, boolean simulate) {
                return super.discharge(simulate ? amount : amount - 1, tier, ignoreLimit, external, simulate);
            }
        };
        source.charge(64, GTValues.LV, true, false);
        var target = new SimpleEnergyHandler(8 * FeCompat.ratio(false));
        long moved = IElectricItem.chargeForgeEnergyItem(8, source, target, false, true, false);
        helper.assertValueEqual(moved, 0L, "A partial payment cannot buy the quoted transfer");
        helper.assertValueEqual(source.getCharge(), 64L, "Refund the EU actually taken");
        helper.assertValueEqual(target.getAmountAsLong(), 0L, "Cancel the unpaid FE insertion");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ForgeEnergy")
    public static void networkRemainder(GameTestHelper helper) {
        int ratio = FeCompat.ratio(false);
        var target = new SimpleEnergyHandler(16 * ratio, 5 * ratio, 3 * ratio - 1);
        var bridge = new EUToFEProvider(target);
        bridge.getInputVoltage();
        helper.assertValueEqual(target.getAmountAsLong(), 0L, "Voltage probes do not charge the target");
        for (long amps : new long[] { 1, 1, 0, 0, 0 }) {
            helper.assertValueEqual(bridge.acceptEnergyFromNetwork(Direction.DOWN, 8, 2), amps,
                    "Spend a packet only when the remainder runs out");
        }
        helper.assertValueEqual(bridge.getEnergyStored(), 16L, "Two packets supplied exactly sixteen EU");
        helper.assertValueEqual(bridge.removeEnergy(5), 2L, "Limited extraction returns the positive amount removed");
        helper.assertValueEqual(target.getAmountAsLong(), 14L * ratio, "No fractional extraction");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ForgeEnergy")
    public static void largePackets(GameTestHelper helper) {
        int ratio = FeCompat.ratio(false);
        int limit = Integer.MAX_VALUE;
        long voltage = 2L * limit / ratio + 1;
        int tail = (int) (voltage * ratio - 2L * limit);
        var target = new EnergyStorageList(List.of(new SimpleEnergyHandler(limit), new SimpleEnergyHandler(limit),
                new SimpleEnergyHandler(tail)));
        var bridge = new EUToFEProvider(target);
        helper.assertValueEqual(bridge.getEnergyCapacity(), voltage, "Capacity exceeds a single FE transfer");
        helper.assertValueEqual(bridge.acceptEnergyFromNetwork(Direction.UP, voltage, Long.MAX_VALUE), 1L,
                "Charge one packet against a very large offer");
        for (int i = 0; i < 2; i++) {
            helper.assertValueEqual(bridge.acceptEnergyFromNetwork(Direction.UP, voltage, 1), 0L,
                    "The previous packet still covers this delivery");
        }
        helper.assertValueEqual(target.getAmountAsLong(), voltage * ratio, "The entire packet was delivered");
        var saturated = new EnergyStorageList(List.of(target, InfiniteEnergyHandler.INSTANCE));
        helper.assertValueEqual(saturated.getCapacityAsLong(), Long.MAX_VALUE, "Capacity does not wrap");
        helper.assertValueEqual(saturated.getAmountAsLong(), Long.MAX_VALUE, "Charge does not wrap");
        helper.succeed();
    }
}
