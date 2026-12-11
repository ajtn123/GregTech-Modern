package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.item.behavior.NanoSaberBehavior;
import com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The GTO edition's Nano Saber I to IV: grade stats, the blade switch, main-hand drain, the max-health bonus and
 * 16 A charging.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class NanoSaberTest {

    private static IElectricItem electric(GameTestHelper helper, ItemStack stack) {
        var item = GTCapabilityHelper.getElectricItem(stack);
        TestUtils.assertNotNull(helper, item, "The saber is not electric");
        return item;
    }

    private static ItemStack charged(GameTestHelper helper, ItemStack stack) {
        var item = electric(helper, stack);
        item.charge(item.getMaxCharge(), Integer.MAX_VALUE, true, false);
        return stack;
    }

    private static double modifierSum(ItemStack stack, net.minecraft.core.Holder<?> attribute) {
        double[] sum = { 0 };
        stack.getAttributeModifiers().forEach(EquipmentSlot.MAINHAND, (holder, modifier) -> {
            if (holder.equals(attribute)) sum[0] += modifier.amount();
        });
        return sum[0];
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "NanoSaber")
    public static void gradeStatsTest(GameTestHelper helper) {
        var sabers = new ItemStack[] { null, GTItems.NANO_SABER.asStack(), GTItems.NANO_SABER_II.asStack(),
                GTItems.NANO_SABER_III.asStack(), GTItems.NANO_SABER_IV.asStack() };
        int[] tiers = { 0, GTValues.MV, GTValues.EV, GTValues.LuV, GTValues.UV };
        int[] hours = { 0, 1, 3, 9, 27 };
        double[] damage = { 0, 20, 40, 60, 80 };
        double[] speed = { 0, 2.0, 2.3, 2.6, 3.0 };
        double[] reach = { 0, 0, 0, 1, 2 };
        for (int grade = 1; grade <= 4; grade++) {
            var stack = sabers[grade];
            var item = electric(helper, stack);
            helper.assertValueEqual(item.getTier(), tiers[grade], "Tier of grade " + grade);
            helper.assertValueEqual(item.getMaxCharge(), GTValues.V[tiers[grade]] * 72_000L * hours[grade],
                    "Capacity of grade " + grade);
            helper.assertValueEqual(item.getTransferLimit(), GTValues.V[tiers[grade]] * 16,
                    "Transfer limit of grade " + grade);

            // Off: 30% damage and normal reach; attack speed either way
            helper.assertValueEqual(modifierSum(stack, Attributes.ATTACK_DAMAGE), damage[grade] * 0.3 - 1,
                    "Damage of an inactive grade " + grade);
            helper.assertValueEqual(modifierSum(stack, Attributes.ATTACK_SPEED), speed[grade] - 4,
                    "Speed of grade " + grade);
            helper.assertValueEqual(modifierSum(stack, Attributes.ENTITY_INTERACTION_RANGE), 0.0,
                    "Reach of an inactive grade " + grade);

            // Switched on without energy: still inactive
            NanoSaberBehavior.setItemActive(stack, true);
            helper.assertFalse(NanoSaberBehavior.isPoweredStack(stack), "Grade " + grade + " powered without energy");
            charged(helper, stack);
            helper.assertTrue(NanoSaberBehavior.isPoweredStack(stack), "Charged grade " + grade + " not powered");
            helper.assertValueEqual(modifierSum(stack, Attributes.ATTACK_DAMAGE), damage[grade] - 1,
                    "Damage of an active grade " + grade);
            helper.assertValueEqual(modifierSum(stack, Attributes.ENTITY_INTERACTION_RANGE), reach[grade],
                    "Reach of an active grade " + grade);
        }
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "NanoSaber")
    public static void toggleAndDrainTest(GameTestHelper helper) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        var saber = GTItems.NANO_SABER_II.asStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, saber);

        // The switch works without energy
        player.setShiftKeyDown(true);
        saber.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(NanoSaberBehavior.isItemActive(saber), "Could not switch on without energy");
        saber.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertFalse(NanoSaberBehavior.isItemActive(saber), "Could not switch off");
        NanoSaberBehavior.setItemActive(saber, true);

        var behaviour = NanoSaberBehavior.get(saber);
        TestUtils.assertNotNull(helper, behaviour, "No saber behaviour");
        charged(helper, saber);
        var item = electric(helper, saber);
        long full = item.getCharge();
        helper.assertValueEqual((long) behaviour.getEnergyPerTick(), Math.round(GTValues.V[GTValues.EV] / 20.0),
                "Energy per tick");

        // Away from the main hand it draws nothing
        saber.inventoryTick(helper.getLevel(), player, null);
        helper.assertValueEqual(item.getCharge(), full, "Charge drawn outside the main hand");
        saber.inventoryTick(helper.getLevel(), player, EquipmentSlot.MAINHAND);
        helper.assertValueEqual(item.getCharge(), full - behaviour.getEnergyPerTick(), "Charge drawn in the hand");

        // Empty: stays switched on but inactive
        item.discharge(Long.MAX_VALUE, Integer.MAX_VALUE, true, false, false);
        saber.inventoryTick(helper.getLevel(), player, EquipmentSlot.MAINHAND);
        helper.assertTrue(NanoSaberBehavior.isItemActive(saber), "The empty saber switched off");
        helper.assertFalse(NanoSaberBehavior.isPoweredStack(saber), "The empty saber is powered");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "NanoSaber")
    public static void maxHealthBonusTest(GameTestHelper helper) {
        var attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        var saber = charged(helper, GTItems.NANO_SABER_IV.asStack());
        NanoSaberBehavior.setItemActive(saber, true);
        attacker.setItemSlot(EquipmentSlot.MAINHAND, saber);

        var target = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 1, 3));
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        target.setHealth(1000);
        target.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1);
        // 1 damage plus 0.3% of 1000
        helper.assertValueEqual(target.getHealth(), 996.0f, "Health after an active hit");

        var other = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 1, 1));
        other.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        other.setHealth(1000);
        NanoSaberBehavior.setItemActive(saber, false);
        other.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(attacker), 1);
        helper.assertValueEqual(other.getHealth(), 999.0f, "Health after an inactive hit");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "NanoSaber")
    public static void infiniteChargeTest(GameTestHelper helper) {
        // The saber a zombie spawns with: always full, and drawing from it changes nothing
        var saber = GTItems.NANO_SABER.get().getInfiniteChargedStack();
        var item = electric(helper, saber);
        helper.assertValueEqual(item.getCharge(), item.getMaxCharge(), "Charge of an infinite saber");
        NanoSaberBehavior.setItemActive(saber, true);
        helper.assertTrue(NanoSaberBehavior.isPoweredStack(saber), "An infinite saber is not powered");
        var before = saber.getComponentsPatch();
        helper.assertValueEqual(item.discharge(1000, Integer.MAX_VALUE, true, false, false), 1000L,
                "Energy drawn from an infinite saber");
        helper.assertValueEqual(item.getCharge(), item.getMaxCharge(), "Charge after drawing");
        helper.assertValueEqual(saber.getComponentsPatch(), before, "Data after drawing");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "NanoSaber")
    public static void chargesAtSixteenAmpsTest(GameTestHelper helper) {
        var charger = (BatteryBufferMachine) TestUtils.setMachine(helper, new BlockPos(2, 1, 2),
                GTMachines.CHARGER_4[GTValues.UV]);
        var saber = GTItems.NANO_SABER.asStack();
        charger.getBatteryInventory().setStackInSlot(0, saber);
        // One UV amp is far more than an MV item takes; it takes 16 A of MV, not the charger's usual 4
        charger.energyContainer.acceptEnergyFromNetwork(null, GTValues.V[GTValues.UV], 1);
        var charged = electric(helper, charger.getBatteryInventory().getStackInSlot(0)).getCharge();
        helper.assertValueEqual(charged, GTValues.V[GTValues.MV] * 16, "Charge after one tick");
        helper.succeed();
    }
}
