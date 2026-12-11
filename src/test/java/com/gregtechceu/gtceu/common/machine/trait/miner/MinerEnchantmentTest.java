package com.gregtechceu.gtceu.common.machine.trait.miner;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.electric.MinerMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.LargeMinerMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * GTO's miner enchantment slot: an enchanted book's Fortune, Efficiency, Unbreaking and Silk Touch.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class MinerEnchantmentTest {

    private static ItemStack book(GameTestHelper helper, ResourceKey<Enchantment> enchantment, int level) {
        var holder = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(enchantment);
        var enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        enchantments.set(holder, level);
        var stack = new ItemStack(Items.ENCHANTED_BOOK);
        stack.set(DataComponents.STORED_ENCHANTMENTS, enchantments.toImmutable());
        return stack;
    }

    private static int pickFortune(GameTestHelper helper, MinerLogic logic) {
        var holder = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FORTUNE);
        return EnchantmentHelper.getItemEnchantmentLevel(holder, logic.getPickaxeTool());
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "MinerEnchantment")
    public static void minerBookTest(GameTestHelper helper) {
        var miner = (MinerMachine) TestUtils.setMachine(helper, new BlockPos(2, 2, 2), GTMachines.MINER[GTValues.LV]);
        var logic = miner.getRecipeLogic();
        var slot = miner.getEnchantmentSlot().getStorage();
        long base = GTValues.V[GTValues.ULV];
        helper.assertTrue(slot.insertItem(0, new ItemStack(Items.BOOK), true).getCount() == 1,
                "The slot took a plain book");

        // No book: the miner's own Fortune I, its own cost and speed
        helper.assertValueEqual(logic.getFortuneLevel(), 1, "Fortune without a book");
        helper.assertValueEqual(logic.resolveEnchantmentCost(base, 1000), base, "Cost without a book");
        helper.assertValueEqual(logic.getActiveSpeed(), logic.getSpeed(), "Speed without a book");

        // Fortune III: the pickaxe gets it, and two levels above the miner's own cost 2x
        slot.setStackInSlot(0, book(helper, Enchantments.FORTUNE, 3));
        helper.assertValueEqual(logic.getFortuneLevel(), 3, "Fortune with a Fortune III book");
        helper.assertValueEqual(pickFortune(helper, logic), 3, "Pickaxe Fortune with a Fortune III book");
        helper.assertValueEqual(logic.resolveEnchantmentCost(base, 1000), base * 2, "Cost with Fortune III");
        helper.assertValueEqual(logic.resolveEnchantmentCost(base, base), base, "Cost on a short supply");

        // Unbreaking III: a quarter of the cost, drained for real
        slot.setStackInSlot(0, book(helper, Enchantments.UNBREAKING, 3));
        helper.assertValueEqual(logic.getFortuneLevel(), 1, "Fortune with an Unbreaking book");
        helper.assertValueEqual(pickFortune(helper, logic), 1, "Pickaxe Fortune with an Unbreaking book");
        miner.energyContainer.setEnergyStored(1000);
        helper.assertTrue(miner.drainInput(false), "The miner did not drain");
        helper.assertValueEqual(miner.energyContainer.getEnergyStored(), 1000 - base / 4, "Drain with Unbreaking III");

        // Efficiency V: faster with power, the base speed without
        slot.setStackInSlot(0, book(helper, Enchantments.EFFICIENCY, 5));
        long cost = logic.resolveEnchantmentCost(base, Long.MAX_VALUE);
        helper.assertTrue(cost > base, "Efficiency cost nothing extra");
        helper.assertTrue(logic.getActiveSpeed() < logic.getSpeed(), "Efficiency did not speed up mining");
        logic.resolveEnchantmentCost(base, base);
        helper.assertValueEqual(logic.getActiveSpeed(), logic.getSpeed(), "Efficiency without the power for it");

        // Silk Touch: blocks drop themselves, without Fortune
        slot.setStackInSlot(0, book(helper, Enchantments.SILK_TOUCH, 1));
        helper.assertTrue(logic.isSilkTouchActive(), "Silk Touch book not used");
        helper.assertValueEqual(logic.getFortuneLevel(), 0, "Fortune with Silk Touch");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "MinerEnchantment")
    public static void largeMinerBookTest(GameTestHelper helper) {
        var miner = (LargeMinerMachine) TestUtils.setMachine(helper, new BlockPos(2, 2, 2),
                GTMultiMachines.LARGE_MINER[GTValues.EV].get());
        var logic = miner.getRecipeLogic();
        var slot = miner.getEnchantmentSlot().getStorage();
        // Crushed ore always gets Fortune 5, so only a higher book costs more
        slot.setStackInSlot(0, book(helper, Enchantments.FORTUNE, 3));
        helper.assertValueEqual(logic.resolveEnchantmentCost(100, 1000), 100L, "Cost of Fortune III");
        slot.setStackInSlot(0, book(helper, Enchantments.FORTUNE, 7));
        helper.assertValueEqual(logic.resolveEnchantmentCost(100, 1000), 200L, "Cost of Fortune VII");
        helper.succeed();
    }
}
