package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlag;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.item.behavior.CoatedTurbineRotorBehaviour;
import com.gregtechceu.gtceu.common.item.behavior.TurbineRotorBehaviour;
import com.gregtechceu.gtceu.common.machine.multiblock.part.RotorHolderPartMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.Set;

/**
 * The GTO edition's coated turbine rotors: an ordinary coating absorbs most wear and comes off when worn out, and a
 * magical coating raises efficiency and power and wears along with the rotor.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class CoatedTurbineRotorTest {

    private static ItemStack coated(Material body, Material coating) {
        var stack = GTItems.COATED_TURBINE_ROTOR.asStack();
        var behaviour = CoatedTurbineRotorBehaviour.getCoatedBehaviour(stack);
        behaviour.setPartMaterial(stack, body);
        CoatedTurbineRotorBehaviour.setCoatMaterial(stack, coating);
        return stack;
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CoatedTurbineRotor")
    public static void coatingAbsorbsWearTest(GameTestHelper helper) {
        Material steel = GTMaterials.Steel.value();
        Material titanium = GTMaterials.Titanium.value();
        var stack = coated(steel, titanium);
        var behaviour = CoatedTurbineRotorBehaviour.getCoatedBehaviour(stack);

        int a = behaviour.getPartMaxDurability(stack);
        int b = CoatedTurbineRotorBehaviour.getRotorMaxDurability(titanium);
        helper.assertValueEqual(behaviour.getCoatMaxDamage(stack), 4 * Math.max(Math.min(b - a, b / 2), b / 10),
                "Coating durability");
        helper.assertValueEqual(behaviour.getRotorEfficiency(stack),
                steel.getProperty(PropertyKey.ROTOR).getEfficiency(), "An ordinary coating changed the efficiency");

        for (int i = 0; i < 100; i++) stack = behaviour.applyRotorDamage(stack, 1);
        int body = behaviour.getPartDamage(stack);
        int coating = behaviour.getCoatDamage(stack);
        helper.assertValueEqual(body + coating, 100, "Wear shared between the rotor and the coating");
        // 95% goes to the coating; more than 30 of 100 on the rotor is vanishingly unlikely
        helper.assertTrue(body < 30, "The rotor took " + body + " of 100 wear");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CoatedTurbineRotor")
    public static void wornCoatingComesOffInHolderTest(GameTestHelper helper) {
        var holder = (RotorHolderPartMachine) TestUtils.setMachine(helper, new BlockPos(2, 1, 2),
                GTMachines.ROTOR_HOLDER[GTValues.HV]);
        var stack = coated(GTMaterials.Steel.value(), GTMaterials.Titanium.value());
        var behaviour = CoatedTurbineRotorBehaviour.getCoatedBehaviour(stack);
        behaviour.setCoatDamage(stack, behaviour.getCoatMaxDamage(stack) - 1);
        holder.setRotorStack(stack);

        // The last bit of coating goes on the first hit 95% of the time; allow a few more
        for (int i = 0; i < 20 && holder.getRotorStack().is(GTItems.COATED_TURBINE_ROTOR.asItem()); i++) {
            holder.damageRotor(1);
        }
        var rotor = holder.getRotorStack();
        helper.assertTrue(rotor.is(GTItems.TURBINE_ROTOR.asItem()), "The worn coating did not come off");
        var plain = TurbineRotorBehaviour.getBehaviour(rotor);
        helper.assertValueEqual(plain.getPartMaterial(rotor), GTMaterials.Steel.value(), "Plain rotor material");
        helper.assertTrue(plain.getPartDamage(rotor) < 20, "The plain rotor took too much damage");
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static Set<MaterialFlag> flagsOf(Material material) throws ReflectiveOperationException {
        var flagsField = Material.class.getDeclaredField("flags");
        flagsField.setAccessible(true);
        var flags = flagsField.get(material);
        var setField = MaterialFlags.class.getDeclaredField("flags");
        setField.setAccessible(true);
        return (Set<MaterialFlag>) setField.get(flags);
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "CoatedTurbineRotorMagical")
    public static void magicalCoatingTest(GameTestHelper helper) throws ReflectiveOperationException {
        Material steel = GTMaterials.Steel.value();
        Material titanium = GTMaterials.Titanium.value();
        // No GT material is magical, so mark the coating as one for this test only
        var flags = flagsOf(titanium);
        flags.add(MaterialFlags.MAGICAL);
        try {
            var stack = coated(steel, titanium);
            var behaviour = CoatedTurbineRotorBehaviour.getCoatedBehaviour(stack);
            var steelRotor = steel.getProperty(PropertyKey.ROTOR);
            var titaniumRotor = titanium.getProperty(PropertyKey.ROTOR);
            int bonusEfficiency = (int) ((titaniumRotor.getEfficiency() - 100) * 0.3f);
            int bonusPower = (int) ((titaniumRotor.getPower() - 100) * 0.3f);
            helper.assertValueEqual(behaviour.getRotorEfficiency(stack),
                    steelRotor.getEfficiency() + bonusEfficiency, "Magical efficiency");
            helper.assertValueEqual(behaviour.getRotorPower(stack), steelRotor.getPower() + bonusPower,
                    "Magical power");

            // Wear hits both the rotor and the coating
            stack = behaviour.applyRotorDamage(stack, 4);
            helper.assertValueEqual(behaviour.getPartDamage(stack), 4, "Rotor damage");
            helper.assertValueEqual(behaviour.getCoatDamage(stack), 4, "Coating damage");

            var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            stack.enchant(enchantments.getOrThrow(Enchantments.EFFICIENCY), 3);
            stack.enchant(enchantments.getOrThrow(Enchantments.POWER), 2);
            stack.enchant(enchantments.getOrThrow(Enchantments.UNBREAKING), 3);
            helper.assertValueEqual(behaviour.getRotorEfficiency(stack),
                    (int) ((steelRotor.getEfficiency() + bonusEfficiency) * 1.3), "Efficiency with Efficiency III");
            helper.assertValueEqual(behaviour.getRotorPower(stack),
                    (int) ((steelRotor.getPower() + bonusPower) * 1.1), "Power with Power II");
            // Unbreaking III quarters the wear
            stack = behaviour.applyRotorDamage(stack, 8);
            helper.assertValueEqual(behaviour.getPartDamage(stack), 6, "Rotor damage with Unbreaking III");
            helper.assertValueEqual(behaviour.getCoatDamage(stack), 6, "Coating damage with Unbreaking III");

            // Mending restores up to 10 per level, to both
            helper.assertValueEqual(behaviour.getMendingRepair(stack), 0, "Repair without Mending");
            var mending = enchantments.getOrThrow(Enchantments.MENDING);
            helper.assertTrue(stack.supportsEnchantment(mending) &&
                    !stack.supportsEnchantment(enchantments.getOrThrow(Enchantments.SHARPNESS)),
                    "A magical coating takes Mending but not Sharpness");
            stack.enchant(mending, 1);
            behaviour.setCoatDamage(stack, 25);
            helper.assertValueEqual(behaviour.getMendingRepair(stack), 10, "Repair with Mending I");
            behaviour.repair(stack, 10);
            helper.assertValueEqual(behaviour.getPartDamage(stack), 0, "Repaired rotor damage");
            helper.assertValueEqual(behaviour.getCoatDamage(stack), 15, "Repaired coating damage");
        } finally {
            flags.remove(MaterialFlags.MAGICAL);
        }
        helper.succeed();
    }
}
