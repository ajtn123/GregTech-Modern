package com.gregtechceu.gtceu.common.mui;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.neoforged.testframework.annotation.TestHolder;

/**
 * The flowchart lists a formed multiblock's parts by what they do.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class FlowChartTest {

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = "FlowChart")
    public static void lcrFlowChartTest(GameTestHelper helper) {
        var controller = (MultiblockControllerMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        TestUtils.formMultiblock(helper, controller);
        var nodes = FlowChart.build(controller);
        long controllers = nodes.stream().filter(n -> n.kind() == FlowChart.Kind.CONTROLLER).count();
        helper.assertValueEqual(controllers, 1L, "Controller nodes");
        helper.assertTrue(nodes.stream().anyMatch(n -> n.kind() == FlowChart.Kind.INPUT), "No input parts");
        helper.assertTrue(nodes.stream().anyMatch(n -> n.kind() == FlowChart.Kind.OUTPUT), "No output parts");
        helper.assertTrue(nodes.stream().anyMatch(n -> n.kind() == FlowChart.Kind.ENERGY), "No energy parts");
        helper.assertTrue(nodes.stream().allMatch(n -> !n.lines().isEmpty()), "A node has no status");
        // Nodes survive the trip to the client
        for (var node : nodes) {
            var encoded = FlowChart.Node.CODEC.encodeStart(NbtOps.INSTANCE, node).getOrThrow();
            var decoded = FlowChart.Node.CODEC.parse(NbtOps.INSTANCE, encoded).getOrThrow();
            helper.assertValueEqual(decoded.kind(), node.kind(), "Decoded kind");
            helper.assertValueEqual(decoded.icon(), node.icon(), "Decoded icon");
        }
        helper.succeed();
    }
}
