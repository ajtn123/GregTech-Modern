package com.gregtechceu.gtceu.common.pipelike.cable;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.List;

/**
 * The GTO edition's energy routing: energy takes the route with the least loss, not the one with the fewest cables.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class EnergyRouteTest {

    private static CableBlockEntity cable(GameTestHelper helper, int x, int z, Material material) {
        var pos = new BlockPos(x, 1, z);
        helper.setBlock(pos, GTMaterialBlocks.CABLE_BLOCKS.get(TagPrefix.wireGtSingle.value(), material).get());
        return (CableBlockEntity) helper.getBlockEntity(pos, CableBlockEntity.class);
    }

    private static void connect(List<CableBlockEntity> chain) {
        for (int i = 0; i + 1 < chain.size(); i++) {
            var a = chain.get(i);
            var b = chain.get(i + 1);
            for (Direction side : Direction.values()) {
                if (a.getBlockPos().relative(side).equals(b.getBlockPos())) {
                    a.setConnection(side, true, false);
                    b.setConnection(side.getOpposite(), true, false);
                }
            }
        }
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "EnergyRoute")
    public static void leastLossRouteTest(GameTestHelper helper) {
        var lossless = GTMaterials.ManganesePhosphide.get();
        var lossy = GTMaterials.Tin.get();
        // receiver at (2, 2), its front to the west where no cable is
        var furnace = (TieredEnergyMachine) TestUtils.setMachine(helper, new BlockPos(2, 1, 2),
                GTMachines.ELECTRIC_FURNACE[GTValues.LV]);
        furnace.setFrontFacing(Direction.WEST);

        var source = cable(helper, 0, 0, lossless);
        // short route: 3 cables, two of them tin, reaching the receiver from the north
        var tin1 = cable(helper, 1, 0, lossy);
        var tin2 = cable(helper, 2, 0, lossy);
        var tin3 = cable(helper, 2, 1, lossy);
        // long route: 6 lossless cables reaching it from the south
        var sc1 = cable(helper, 0, 1, lossless);
        var sc2 = cable(helper, 0, 2, lossless);
        var sc3 = cable(helper, 0, 3, lossless);
        var sc4 = cable(helper, 1, 3, lossless);
        var sc5 = cable(helper, 2, 3, lossless);
        connect(List.of(source, tin1, tin2, tin3));
        connect(List.of(source, sc1, sc2, sc3, sc4, sc5));
        tin3.setConnection(Direction.SOUTH, true, false);
        // the side energy comes in from
        source.setConnection(Direction.WEST, true, false);
        sc5.setConnection(Direction.NORTH, true, false);
        helper.assertTrue(tin3.getNodeData().getLossPerBlock() > 0, "Tin wire is lossless");
        helper.assertValueEqual(sc5.getNodeData().getLossPerBlock(), 0, "Superconductor loss");

        helper.runAfterDelay(2, () -> {
            var handler = source.getEnergyContainer(Direction.WEST);
            TestUtils.assertNotNull(helper, handler, "The cable has no energy handler");
            long amps = handler.acceptEnergyFromNetwork(Direction.WEST, GTValues.V[GTValues.LV], 1);
            helper.assertValueEqual(amps, 1L, "Amps accepted");
            // the lossless route delivers the full 32 EU; the tin route would lose some
            helper.assertValueEqual(furnace.energyContainer.getEnergyStored(), GTValues.V[GTValues.LV],
                    "Energy delivered");
            helper.succeed();
        });
    }
}
