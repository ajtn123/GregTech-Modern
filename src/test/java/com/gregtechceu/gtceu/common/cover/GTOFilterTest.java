package com.gregtechceu.gtceu.common.cover;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.filter.ComponentItemFilter;
import com.gregtechceu.gtceu.api.cover.filter.DurabilityItemFilter;
import com.gregtechceu.gtceu.api.cover.filter.Filters;
import com.gregtechceu.gtceu.api.cover.filter.IdFilter;
import com.gregtechceu.gtceu.common.cover.data.FilterMode;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.storage.BufferMachine;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.Objects;

/**
 * The GTO edition's ID, NBT (data component) and durability filters.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
@ForEachTest(groups = "coverTests")
public class GTOFilterTest {

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "coverTests")
    public static void idFilterMatchesPrefixesTest(GameTestHelper helper) {
        var filter = new IdFilter<ItemStack, net.minecraft.world.item.Item>(ItemStack::getItem,
                BuiltInRegistries.ITEM::getKey);
        check(helper, !filter.test(new ItemStack(Items.DIAMOND)), "a blank ID filter matches nothing");

        filter.setIds("minecraft:diamond");
        check(helper, filter.test(new ItemStack(Items.DIAMOND)), "full ID");
        check(helper, filter.test(new ItemStack(Items.DIAMOND_SWORD)), "an ID is a prefix");
        check(helper, !filter.test(new ItemStack(Items.IRON_INGOT)), "other item");

        filter.setIds("Iron; gtceu");
        check(helper, filter.test(new ItemStack(Items.IRON_INGOT)), "path prefix without a colon");
        check(helper, filter.test(GTItems.ITEM_FILTER.asStack()), "namespace without a colon");
        check(helper, !filter.test(new ItemStack(Items.GOLD_INGOT)), "neither prefix");

        var fluids = new IdFilter<FluidStack, net.minecraft.world.level.material.Fluid>(FluidStack::getFluid,
                BuiltInRegistries.FLUID::getKey);
        fluids.setIds("minecraft:lava");
        check(helper, fluids.test(new FluidStack(Fluids.LAVA, 1000)), "fluid ID");
        check(helper, !fluids.test(new FluidStack(Fluids.WATER, 1000)), "other fluid");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "coverTests")
    public static void durabilityFilterRangeTest(GameTestHelper helper) {
        var filter = new DurabilityItemFilter();
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        int max = sword.getMaxDamage();
        check(helper, filter.test(sword), "the default range matches full durability");
        check(helper, !filter.test(new ItemStack(Items.DIAMOND)), "items without durability never match");

        filter.setMinPercent(50);
        sword.setDamageValue(max * 3 / 4);
        check(helper, !filter.test(sword), "25% left is below 50%");
        filter.setReverse(true);
        check(helper, filter.test(sword), "reversed matches outside the range");

        filter.setMaxPercent(10);
        TestUtils.assertEqual(helper, filter.getMinPercent(), 10, "lowering max pulls min down");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "coverTests")
    public static void componentFilterContainsAndStrictTest(GameTestHelper helper) {
        ItemStack named = new ItemStack(Items.DIAMOND);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("x"));
        named.set(DataComponents.REPAIR_COST, 3);
        ItemStack plain = new ItemStack(Items.DIAMOND);

        var filter = new ComponentItemFilter();
        filter.setComponentText("{\"minecraft:repair_cost\":3}");
        check(helper, filter.test(named), "contains the written component");
        check(helper, !filter.test(plain), "no component changes");

        filter.setStrict(true);
        check(helper, !filter.test(named), "strict needs every component to be equal");

        var copied = new ComponentItemFilter("", true);
        copied.copyFrom(named);
        check(helper, copied.test(named), "a copied item matches strictly");
        check(helper, !copied.test(plain), "copied data does not match a plain item");

        filter.setComponentText("{not snbt");
        check(helper, !filter.test(named), "unparsable text matches nothing");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "coverTests")
    public static void filterItemsKeepSettingsTest(GameTestHelper helper) {
        ItemStack stack = GTItems.ID_ITEM_FILTER.asStack();
        var filter = Filters.loadItemFilter(stack);
        ((IdFilter<?, ?>) filter).setIds("minecraft:diamond");
        var reloaded = Filters.loadItemFilter(stack);
        check(helper, reloaded.test(new ItemStack(Items.DIAMOND)), "the filter item stores its IDs");

        ItemStack durability = GTItems.DURABILITY_ITEM_FILTER.asStack();
        ((DurabilityItemFilter) Filters.loadItemFilter(durability)).setMinPercent(40);
        TestUtils.assertEqual(helper, Objects.requireNonNull(durability.get(GTDataComponents.ITEM_DURABILITY_FILTER))
                .getMinPercent(), 40, "the filter item stores its range");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "coverTests")
    public static void conveyorUsesIdFilterTest(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 1, 0), GTMachines.BUFFER[GTValues.LV].getBlock());
        helper.setBlock(new BlockPos(0, 2, 0), GTMachines.BUFFER[GTValues.LV].getBlock());
        BufferMachine from = (BufferMachine) TestUtils.getBlockEntity(helper, new BlockPos(0, 1, 0));
        BufferMachine to = (BufferMachine) TestUtils.getBlockEntity(helper, new BlockPos(0, 2, 0));
        from.getInventory().setStackInSlot(0, new ItemStack(Items.FLINT, 8));
        from.getInventory().setStackInSlot(1, new ItemStack(Items.DIAMOND, 16));

        ConveyorCover conveyor = (ConveyorCover) TestUtils.placeCover(helper, to,
                GTItems.CONVEYOR_MODULE_LV.asStack(), Direction.DOWN);
        conveyor.setIo(IO.IN);
        ItemStack filterItem = GTItems.ID_ITEM_FILTER.asStack();
        filterItem.set(GTDataComponents.ITEM_ID_FILTER, new IdFilter<>("minecraft:diamond", ItemStack::getItem,
                BuiltInRegistries.ITEM::getKey));
        ItemFilterCover filterCover = (ItemFilterCover) TestUtils.placeCover(helper, from, filterItem, Direction.UP);
        filterCover.setFilterMode(FilterMode.FILTER_EXTRACT);

        helper.succeedWhen(() -> {
            TestUtils.assertEqual(helper, to.getInventory().getStackInSlot(0), new ItemStack(Items.DIAMOND, 8));
            TestUtils.assertEqual(helper, to.getInventory().getStackInSlot(1), ItemStack.EMPTY);
        });
    }
}
