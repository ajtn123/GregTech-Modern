package com.gregtechceu.gtceu.common.machine.electric;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * Without environmental hazards, the Air Scrubber runs its recipes anywhere, as in the GTO edition.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class AirScrubberMachineTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "AirScrubber", timeoutTicks = 260)
    public static void airScrubberMakesCarbonMonoxideTest(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, GTMachines.AIR_SCRUBBER[GTValues.LV].getBlock());
        AirScrubberMachine machine = (AirScrubberMachine) TestUtils.getBlockEntity(helper, pos);
        machine.getTraitOrThrow(ProgrammableCircuitSlotTrait.class).setCurrentCircuit(1);

        // the LV buffer holds less than the recipe's 3,000 EU, so keep it charged
        helper.onEachTick(
                () -> machine.energyContainer.setEnergyStored(machine.energyContainer.getEnergyCapacity()));
        // 200 ticks for the recipe, plus a few to start it
        helper.succeedWhen(() -> helper.assertTrue(
                machine.exportFluids.getFluidInTank(0).getFluid() == GTMaterials.CarbonMonoxide.getFluid() &&
                        machine.exportFluids.getFluidInTank(0).getAmount() == 1000,
                "Air Scrubber didn't make 1000 mB of carbon monoxide"));
    }
}
