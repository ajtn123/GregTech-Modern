package com.gregtechceu.gtceu.api.machine.multiblock;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.UUID;

/**
 * The GTO edition's message to the owner of a multiblock that did not form.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class NotFormedMessageTest {

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "NotFormedMessage")
    public static void offlineOwnerTest(GameTestHelper helper) {
        var controller = (MultiblockControllerMachine) TestUtils.setMachine(helper, new BlockPos(2, 1, 2),
                GTMultiMachines.LARGE_CHEMICAL_REACTOR.get());
        UUID owner = UUID.randomUUID();
        controller.setOwnerUUID(owner);
        boolean option = ConfigHolder.INSTANCE.machines.sendMultiblockErrorMessages;
        try {
            ConfigHolder.INSTANCE.machines.sendMultiblockErrorMessages = false;
            controller.reportNotFormed();
            helper.assertTrue(MultiblockControllerMachine.getPendingMessages(owner).isEmpty(),
                    "A message was queued with the option off");

            ConfigHolder.INSTANCE.machines.sendMultiblockErrorMessages = true;
            controller.reportNotFormed();
            var messages = MultiblockControllerMachine.getPendingMessages(owner);
            helper.assertValueEqual(messages.size(), 1, "Messages queued for the offline owner");
            var contents = messages.getFirst().getContents();
            helper.assertTrue(contents instanceof TranslatableContents t &&
                    t.getKey().equals("gtceu.multiblock.invalid.message") &&
                    t.getArgs()[1].toString().contains(controller.getBlockPos().toShortString()),
                    "Wrong message: " + messages.getFirst());
        } finally {
            ConfigHolder.INSTANCE.machines.sendMultiblockErrorMessages = option;
            MultiblockControllerMachine.clearPendingMessages();
        }
        helper.succeed();
    }
}
