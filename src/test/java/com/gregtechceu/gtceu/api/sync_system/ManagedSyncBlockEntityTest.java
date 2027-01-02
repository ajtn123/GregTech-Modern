// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.sync_system;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.UUID;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ManagedSyncBlockEntityTest {

    private static WorkableTieredMachine reactor(GameTestHelper helper) {
        return (WorkableTieredMachine) TestUtils.setMachine(helper, new BlockPos(2, 1, 2),
                GTMachines.CHEMICAL_REACTOR[GTValues.LV]);
    }

    private static WorkableTieredMachine newInstance(WorkableTieredMachine source) {
        return (WorkableTieredMachine) source.getType().create(source.getBlockPos(), source.getBlockState());
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ManagedSync")
    public static void loadBeforeLevel(GameTestHelper helper) {
        var source = reactor(helper);
        var access = helper.getLevel().registryAccess();
        var owner = UUID.randomUUID();
        var stack = new ItemStack(Items.IRON_INGOT, 7);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("sample"));
        source.setOwnerUUID(owner);
        source.setPaintingColor(0x376abc);
        source.importItems.setStackInSlot(0, stack);
        source.importFluids.setFluidInTank(0, new FluidStack(Fluids.WATER, 137));
        source.energyContainer.setEnergyStored(733);
        var tag = source.saveWithoutMetadata(access);
        helper.assertTrue(tag.contains("cover") && tag.contains("traitHolder") && tag.contains("paintingColor"),
                "The save uses top-level field keys including custom names");
        tag.putString("unrelated", "ignored");
        var copy = newInstance(source);
        helper.assertFalse(copy.hasLevel(), "The loading machine is not attached to a level");
        copy.loadWithComponents(GTUtil.readFromTag(access, tag));
        helper.assertValueEqual(copy.getOwnerUUID(), owner, "Owner");
        helper.assertValueEqual(copy.getPaintingColor(), 0x376abc, "Color");
        helper.assertTrue(ItemStack.matches(copy.importItems.getStackInSlot(0), stack), "Item count and components");
        var fluid = copy.importFluids.getFluidInTank(0);
        helper.assertTrue(fluid.getFluid() == Fluids.WATER && fluid.getAmount() == 137, "Fluid and amount");
        helper.assertValueEqual(copy.energyContainer.getEnergyStored(), 733L, "Energy");
        helper.assertFalse(copy.saveWithoutMetadata(access).contains("unrelated"), "Unmanaged fields are ignored");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ManagedSync")
    public static void initialAndIncrementalPackets(GameTestHelper helper) {
        var source = reactor(helper);
        var access = helper.getLevel().registryAccess();
        source.setOwnerUUID(UUID.randomUUID());
        source.setPaintingColor(0x366766);
        var copy = newInstance(source);
        copy.handleUpdateTag(GTUtil.readFromTag(access, source.getUpdateTag(access)));
        helper.assertValueEqual(copy.getOwnerUUID(), source.getOwnerUUID(), "Full update owner");
        helper.assertValueEqual(copy.getPaintingColor(), 0x366766, "Full update color");
        source.setPaintingColor(0x224455);
        var packet = (ClientboundBlockEntityDataPacket) source.getUpdatePacket();
        copy.onDataPacket(null, GTUtil.readFromTag(access, packet.getTag()));
        helper.assertValueEqual(copy.getPaintingColor(), 0x224455, "Incremental update");
        helper.assertValueEqual(copy.getOwnerUUID(), source.getOwnerUUID(), "Unchanged fields survive a delta");
        copy.handleUpdateTag(GTUtil.readFromTag(access, new CompoundTag()));
        helper.assertValueEqual(copy.getPaintingColor(), 0x224455, "Empty update is a no-op");
        helper.succeed();
    }
}
