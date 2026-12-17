// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ManaRecipeCapability;
import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableManaContainer;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import com.mojang.serialization.JsonOps;

import java.util.List;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ManaRecipeTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ManaRecipe")
    public static void manaRecipeChargesPerTick(GameTestHelper helper) {
        var type = TestUtils.createRecipeType("mana_recipe_test", GTRecipeTypes.CHEMICAL_RECIPES);
        type.maxInputs.put(ManaRecipeCapability.CAP, 1);
        type.maxOutputs.put(ManaRecipeCapability.CAP, 1);
        GTRecipe recipe = type.recipeBuilder("mana_transfer")
                .MANAt((1L << 53) + 1).MANAt(-17)
                .inputItems(Items.COBBLESTONE).outputItems(Items.STONE)
                .EUt(GTValues.VA[GTValues.LV]).duration(2).build();
        long rate = (1L << 53) + 1;
        var ops = RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess());
        var decoded = (GTRecipe) Recipe.CODEC.parse(ops, Recipe.CODEC.encodeStart(ops, recipe).getOrThrow()).getOrThrow();
        helper.assertValueEqual(decoded.getTickInputContents(ManaRecipeCapability.CAP).getFirst().content(), rate,
                "mana input after JSON round trip");
        helper.assertValueEqual(decoded.getTickOutputContents(ManaRecipeCapability.CAP).getFirst().content(), 17L,
                "mana output after JSON round trip");
        helper.assertValueEqual(ManaRecipeCapability.CAP.copyWithModifier(rate, ContentModifier.multiplier(2)),
                rate * 2, "scaled amount above double's exact range");
        type.getAdditionHandler().beginStaging();
        type.getAdditionHandler().addStaging(recipe);
        type.getAdditionHandler().completeStaging();

        var machine = (WorkableTieredMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.CHEMICAL_REACTOR[GTValues.LV]);
        helper.runAfterDelay(2, () -> checkMachine(helper, machine, type, recipe, rate));
    }

    private static void checkMachine(GameTestHelper helper, WorkableTieredMachine machine, GTRecipeType type,
                                     GTRecipe recipe, long rate) {
        machine.setRecipeType(type);
        var energyInputs = machine.getCapabilitiesFlat(IO.IN, EURecipeCapability.CAP);
        helper.assertFalse(energyInputs.isEmpty(), "Expected a loaded energy input handler");
        ((NotifiableEnergyContainer) energyInputs.getFirst()).changeEnergy(1024);
        var input = new NotifiableManaContainer(IO.IN, Long.MAX_VALUE);
        var output = new NotifiableManaContainer(IO.OUT, Long.MAX_VALUE);
        machine.addHandlerList(RecipeHandlerList.of(IO.IN, List.of(input)));
        machine.addHandlerList(RecipeHandlerList.of(IO.OUT, List.of(output)));
        var logic = machine.getRecipeLogic();
        machine.importItems.insertItem(0, new ItemStack(Items.COBBLESTONE), false);

        var overclocked = OverclockingLogic.NON_PERFECT_OVERCLOCK_SUBTICK
                .getModifier(machine, recipe, GTValues.V[GTValues.HV]).apply(recipe);
        helper.assertValueEqual(overclocked.duration, recipe.duration, "Voltage overclocking cannot shorten a mana recipe");
        helper.assertValueEqual(overclocked.getTickInputContents(ManaRecipeCapability.CAP),
                recipe.getTickInputContents(ManaRecipeCapability.CAP), "Voltage overclocking preserves the mana rate");
        input.insert(rate - 1, false);
        helper.assertValueEqual(ManaRecipeCapability.CAP.getMaxParallelByInput(machine, recipe, 8, true), 0,
                "no parallels fit before an entire tick's mana is available");
        logic.findAndHandleRecipe();
        helper.assertFalse(logic.isActive(), "A recipe must not start with less than one tick's mana");
        helper.assertValueEqual(input.getStored(), rate - 1, "failed match does not drain its input");

        input.insert(rate + 1, false);
        output.insert(Long.MAX_VALUE, false);
        logic.findAndHandleRecipe();
        helper.assertFalse(logic.isActive(), "A full output must block the recipe");
        helper.assertValueEqual(input.getStored(), rate * 2, "full output does not drain the input");
        output.extract(34, false);
        helper.assertValueEqual(ManaRecipeCapability.CAP.getMaxParallelByInput(machine, recipe, 8, true), 2,
                "mana availability caps input parallel count");
        helper.assertValueEqual(ManaRecipeCapability.CAP.limitMaxParallelByOutput(machine, recipe, 8, true), 2,
                "mana storage caps output parallel count");
        machine.importItems.insertItem(0, new ItemStack(Items.COBBLESTONE, 7), false);
        helper.assertValueEqual(ParallelLogic.getParallelAmountWithoutEU(machine, recipe, 8), 2,
                "parallel recipe matching falls back to the largest mana budget that fits");
        machine.importItems.extractItem(0, 7, false);

        logic.findAndHandleRecipe();
        helper.assertTrue(logic.isActive(), "Mana recipe should start now");
        helper.assertValueEqual(input.getStored(), rate * 2, "mana is not drawn until a working tick");
        logic.serverTick();
        helper.assertValueEqual(input.getStored(), rate, "first tick mana input");
        helper.assertValueEqual(output.getStored(), Long.MAX_VALUE - 17, "first tick mana output");
        logic.serverTick();
        helper.assertValueEqual(input.getStored(), 0L, "second tick mana input");
        helper.assertValueEqual(output.getStored(), Long.MAX_VALUE, "second tick mana output");
        helper.assertTrue(machine.exportItems.getStackInSlot(0).is(Items.STONE), "Recipe produced a stone");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ManaRecipe")
    public static void manaStorageBounds(GameTestHelper helper) {
        var output = new NotifiableManaContainer(IO.OUT, Long.MAX_VALUE);
        helper.assertValueEqual(output.insert(Long.MAX_VALUE - 2, false), Long.MAX_VALUE - 2, "initial insert");
        helper.assertValueEqual(output.handleRecipeInner(IO.OUT, null, List.of(1L, Long.MAX_VALUE), true),
                List.of(Long.MAX_VALUE - 1), "simulation shares one output budget across entries");
        helper.assertValueEqual(output.getStored(), Long.MAX_VALUE - 2, "simulation does not mutate");
        helper.assertFalse(output.handleRecipeInner(IO.OUT, null,
                List.of(ManaRecipeCapability.CAP.copyWithModifier(Long.MAX_VALUE, ContentModifier.multiplier(2))),
                false).isEmpty(), "overflowing recipe amount must not fit");
        helper.assertValueEqual(output.insert(Long.MAX_VALUE, false), 2L, "actual insert is bounded");
        helper.assertValueEqual(output.insert(1, false), 0L, "no room at capacity");
        helper.assertValueEqual(output.extract(Long.MAX_VALUE, true), Long.MAX_VALUE, "simulate extraction");
        helper.assertValueEqual(output.getStored(), Long.MAX_VALUE, "simulate extraction does not mutate");
        helper.assertValueEqual(output.extract(Long.MAX_VALUE, false), Long.MAX_VALUE, "actual extraction");
        helper.assertValueEqual(output.extract(1, false), 0L, "no extraction from empty storage");
        helper.succeed();
    }
}
