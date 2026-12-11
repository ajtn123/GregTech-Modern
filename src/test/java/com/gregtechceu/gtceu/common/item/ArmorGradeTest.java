package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.module.IModularItem;
import com.gregtechceu.gtceu.api.item.module.ItemModule;
import com.gregtechceu.gtceu.api.item.module.ModuleContext;
import com.gregtechceu.gtceu.common.data.GTItemModules;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.module.CleanseModule;
import com.gregtechceu.gtceu.common.module.RegenerationModule;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.List;

/**
 * GT's powered armour with the GTO edition's grade I to III protection, and the cleansing, regeneration and
 * mechanical assist modules taken from GTO's armour.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ArmorGradeTest {

    private static double modifierSum(ItemStack stack, Holder<Attribute> attribute, EquipmentSlot slot) {
        double[] sum = { 0 };
        stack.getAttributeModifiers().forEach(slot, (holder, modifier) -> {
            if (holder.equals(attribute)) sum[0] += modifier.amount();
        });
        return sum[0];
    }

    private static void assertSet(GameTestHelper helper, String name, List<? extends ItemLike> pieces, double armor,
                                  double toughness, double knockback, double health) {
        EquipmentSlot[] slots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
        double[] sums = new double[4];
        for (int i = 0; i < 4; i++) {
            var stack = new ItemStack(pieces.get(i));
            sums[0] += modifierSum(stack, Attributes.ARMOR, slots[i]);
            sums[1] += modifierSum(stack, Attributes.ARMOR_TOUGHNESS, slots[i]);
            sums[2] += modifierSum(stack, Attributes.KNOCKBACK_RESISTANCE, slots[i]);
            sums[3] += modifierSum(stack, Attributes.MAX_HEALTH, slots[i]);
        }
        helper.assertValueEqual(sums[0], armor, name + " armour");
        helper.assertValueEqual(sums[1], toughness, name + " toughness");
        helper.assertTrue(Math.abs(sums[2] - knockback) < 1e-9, name + " knockback resistance was " + sums[2]);
        helper.assertValueEqual(sums[3], health, name + " extra health");
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ArmorGrade")
    public static void setStatsMatchGradesTest(GameTestHelper helper) {
        assertSet(helper, "Hydraulic", List.of(GTItems.HYDRAULIC_HELMET.get(), GTItems.HYDRAULIC_CHESTPLATE.get(),
                GTItems.HYDRAULIC_LEGGINGS.get(), GTItems.HYDRAULIC_BOOTS.get()), 30, 20, 0, 10);
        assertSet(helper, "Nano-Fiber", List.of(GTItems.NANO_HELMET.get(), GTItems.NANO_CHESTPLATE.get(),
                GTItems.NANO_LEGGINGS.get(), GTItems.NANO_BOOTS.get()), 45, 24, 1.0 / 6, 20);
        assertSet(helper, "Quark-Matter", List.of(GTItems.QUANTUM_HELMET.get(), GTItems.QUANTUM_CHESTPLATE.get(),
                GTItems.QUANTUM_LEGGINGS.get(), GTItems.QUANTUM_BOOTS.get()), 60, 28, 1.0 / 3, 30);
        helper.succeed();
    }

    /** Armour with a full battery module and the given module; returns the module's context. */
    private static ModuleContext withModule(GameTestHelper helper, ItemStack armor, ItemModule module,
                                            ItemStack moduleItem) {
        IModularItem modular = GTCapabilityHelper.getModularItem(armor);
        TestUtils.assertNotNull(helper, modular, "The armour is not modular");
        var battery = GTItems.ULTIMATE_BATTERY.asStack();
        var electric = GTCapabilityHelper.getElectricItem(battery);
        TestUtils.assertNotNull(helper, electric, "The battery is not electric");
        electric.charge(electric.getMaxCharge(), electric.getTier(), true, false);
        modular.attach(GTItemModules.BATTERY.value(), battery, false);
        var context = modular.attach(module, moduleItem, false);
        TestUtils.assertNotNull(helper, context, "Could not attach " + module);
        return context;
    }

    private static long charge(GameTestHelper helper, ItemStack armor) {
        var electric = GTCapabilityHelper.getElectricItem(armor);
        TestUtils.assertNotNull(helper, electric, "The armour has no battery");
        return electric.getCharge();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ArmorGrade")
    public static void cleanseModuleTest(GameTestHelper helper) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        var helmet = GTItems.QUANTUM_HELMET.asStack();
        var context = withModule(helper, helmet, GTItemModules.CLEANSE.value(), GTItems.PARACETAMOL_PILL.asStack());
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 600, 1));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, 600));
        long before = charge(helper, helmet);

        CleanseModule.cleanse(context, player);
        helper.assertFalse(player.hasEffect(MobEffects.POISON), "Poison was not removed");
        helper.assertTrue(player.hasEffect(MobEffects.SPEED), "A beneficial effect was removed");
        helper.assertValueEqual(before - charge(helper, helmet), CleanseModule.ENERGY_PER_LEVEL * 2,
                "Energy for poison II");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ArmorGrade")
    public static void regenerationModuleTest(GameTestHelper helper) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        var chest = GTItems.QUANTUM_CHESTPLATE.asStack();
        var context = withModule(helper, chest, GTItemModules.REGENERATION.value(), GTItems.QUANTUM_STAR.asStack());
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        player.setHealth(10);
        long before = charge(helper, chest);

        // Three heals in 80 ticks
        int healed = 0;
        for (int tick = 0; tick < 80; tick++) {
            player.tickCount = tick;
            float health = player.getHealth();
            GTItemModules.REGENERATION.value().onArmorTick(context, player);
            if (player.getHealth() > health) healed++;
        }
        helper.assertValueEqual(healed, 3, "Heals in 80 ticks");
        helper.assertValueEqual(player.getHealth(), 13.0f, "Health after 80 ticks");
        helper.assertValueEqual(before - charge(helper, chest), RegenerationModule.ENERGY_PER_HEALTH * 3,
                "Energy for three heals");

        // Nothing at full health
        player.setHealth(player.getMaxHealth());
        player.tickCount = 0;
        GTItemModules.REGENERATION.value().onArmorTick(context, player);
        helper.assertValueEqual(before - charge(helper, chest), RegenerationModule.ENERGY_PER_HEALTH * 3,
                "Energy used at full health");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ArmorGrade")
    public static void mechanicalAssistModuleTest(GameTestHelper helper) {
        var player = TestUtils.makeMockSurvivalServerPlayer(helper);
        var chest = GTItems.QUANTUM_CHESTPLATE.asStack();
        withModule(helper, chest, GTItemModules.MECHANICAL_ASSIST[GTValues.EV].value(),
                GTItems.FLUID_REGULATORS[GTValues.EV].asStack());
        player.setItemSlot(EquipmentSlot.CHEST, chest);

        var target = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 1, 3));
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        target.setHealth(1000);
        target.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1);
        // 1 damage plus 10 at EV
        helper.assertValueEqual(target.getHealth(), 989.0f, "Health after a bare-handed hit");

        var other = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 1, 1));
        other.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        other.setHealth(1000);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        other.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1);
        helper.assertValueEqual(other.getHealth(), 999.0f, "Health after a hit with an item");
        helper.succeed();
    }
}
