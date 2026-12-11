package com.gregtechceu.gtceu.common.machine.multiblock.part;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

/**
 * The machine memory card copies an input bus's distinct mode, as the GTO edition's data stick does.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class DistinctCopyTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "DistinctCopy")
    public static void copyDistinctTest(GameTestHelper helper) {
        var source = (ItemBusPartMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.ITEM_IMPORT_BUS[GTValues.LV]);
        var target = (ItemBusPartMachine) TestUtils.setMachine(helper, new BlockPos(3, 1, 1),
                GTMachines.ITEM_IMPORT_BUS[GTValues.LV]);
        var player = FakePlayerFactory.getMinecraft(helper.getLevel());

        source.setDistinct(true);
        var tag = new CompoundTag();
        source.copyConfig(tag);
        target.pasteConfig(player, tag);
        helper.assertTrue(target.isDistinct(), "Distinct mode was not pasted");

        source.setDistinct(false);
        tag = new CompoundTag();
        source.copyConfig(tag);
        target.pasteConfig(player, tag);
        helper.assertFalse(target.isDistinct(), "Distinct off was not pasted");

        var output = TestUtils.setMachine(helper, new BlockPos(1, 1, 3), GTMachines.ITEM_EXPORT_BUS[GTValues.LV]);
        tag = new CompoundTag();
        output.copyConfig(tag);
        helper.assertFalse(tag.contains("distinct"), "An output bus copied a distinct mode");
        helper.succeed();
    }
}
