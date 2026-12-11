package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The GTO edition's super storage: super chests and tanks from ULV, and power-of-two capacities.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class SuperStorageCapacityTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "SuperStorageCapacity")
    public static void chestCapacitiesTest(GameTestHelper helper) {
        var ulv = (QuantumChestMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.SUPER_CHEST[GTValues.ULV]);
        var lv = (QuantumChestMachine) TestUtils.setMachine(helper, new BlockPos(3, 1, 1),
                GTMachines.SUPER_CHEST[GTValues.LV]);
        var iv = (QuantumChestMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 3),
                GTMachines.QUANTUM_CHEST[GTValues.IV]);

        helper.assertValueEqual(ulv.getMaxAmount(), 1L << 19, "ULV super chest capacity");
        helper.assertValueEqual(lv.getMaxAmount(), 1L << 22, "LV super chest capacity");
        helper.assertValueEqual(iv.getMaxAmount(), 1L << 26, "IV quantum chest capacity");

        // Fill the ULV chest until it refuses items
        long inserted = 0;
        while (true) {
            ItemStack left = ulv.cache.insertItem(0, new ItemStack(Items.COBBLESTONE, 64), false);
            inserted += 64 - left.getCount();
            if (!left.isEmpty()) break;
        }
        helper.assertValueEqual(inserted, 1L << 19, "Items a ULV super chest accepts");
        helper.succeed();
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "SuperStorageCapacity")
    public static void tankCapacitiesTest(GameTestHelper helper) {
        var ulv = (QuantumTankMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.SUPER_TANK[GTValues.ULV]);
        var lv = (QuantumTankMachine) TestUtils.setMachine(helper, new BlockPos(3, 1, 1),
                GTMachines.SUPER_TANK[GTValues.LV]);
        var iv = (QuantumTankMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 3),
                GTMachines.QUANTUM_TANK[GTValues.IV]);

        helper.assertValueEqual(ulv.getMaxAmount(), 512_000L, "ULV super tank capacity");
        helper.assertValueEqual(lv.getMaxAmount(), 4_096_000L, "LV super tank capacity");
        helper.assertValueEqual(iv.getMaxAmount(), 65_536_000L, "IV quantum tank capacity");

        int filled = ulv.cache.fill(new FluidStack(Fluids.WATER, 1_000_000), IFluidHandler.FluidAction.EXECUTE);
        helper.assertValueEqual(filled, 512_000, "Water a ULV super tank accepts");
        helper.succeed();
    }
}
