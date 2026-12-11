package com.gregtechceu.gtceu.benchmark;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.PipeBlockEntity;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.machine.storage.CreativeEnergyContainerMachine;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.gametest.framework.BeforeBatch;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.gametest.util.TestUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.testframework.annotation.TestHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * A load for profiling, not a test. A 32 by 32 field holds ten rows of 30 powered LV machines, a fifth of them idle
 * with nothing they can make, that auto-output into an item pipe line ending in a chest and draw from a cable line.
 * Sixteen lone controllers keep checking their structure, and six formed Large Chemical Reactors run a recipe. Inputs
 * are topped up and outputs emptied so the load stays the same for {@link #TICKS} ticks.
 * <p>
 * The tests are manual-only. Run them alone, under Java Flight Recorder for a profile, with
 * {@code -Dgtceu.gametest.batch=Benchmark -XX:StartFlightRecording=filename=bench.jfr,settings=profile} in
 * {@code JAVA_TOOL_OPTIONS} and {@code gradlew runGameTestServer}. JaCoCo, which the GameTest run applies, distorts the
 * profile, so turn it off for the run.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class PerformanceBenchmark {

    public static final String BATCH = "Benchmark";
    public static final int TICKS = 12000;

    private static GTRecipeType lcrType;

    @BeforeBatch(batch = BATCH)
    public static void prepare(ServerLevel level) {
        lcrType = TestUtils.createRecipeType("benchmark_lcr", GTRecipeTypes.LARGE_CHEMICAL_RECIPES);
        lcrType.getAdditionHandler().beginStaging();
        lcrType.getAdditionHandler().addStaging(lcrType.recipeBuilder(GTCEu.id("benchmark_lcr"))
                .inputItems(new ItemStack(Items.COBBLESTONE)).outputItems(new ItemStack(Items.STONE))
                .EUt(GTValues.VA[GTValues.LV]).duration(20).build());
        lcrType.getAdditionHandler().completeStaging();
    }

    /** Runs the task every period ticks. Scheduled tasks are keyed by instance, so each needs its own. */
    private static void every(GameTestHelper helper, int period, Runnable task) {
        for (int t = 1; t < TICKS; t += period) {
            helper.runAfterDelay(t, () -> task.run());
        }
    }

    private static void connectRow(List<? extends PipeBlockEntity<?, ?>> row) {
        for (int i = 0; i + 1 < row.size(); i++) {
            row.get(i).setConnection(Direction.EAST, true, false);
            row.get(i + 1).setConnection(Direction.WEST, true, false);
        }
    }

    /** The creative energy source has no setters outside its screen. */
    private static void setField(Object target, String name, Object value) {
        try {
            var field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void lcr(GameTestHelper helper) {
        var controller = (WorkableMultiblockMachine) TestUtils.getBlockEntity(helper, new BlockPos(1, 2, 0));
        TestUtils.formMultiblock(helper, controller);
        controller.setRecipeType(lcrType);
        var input = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, new BlockPos(2, 1, 0));
        var output = (ItemBusPartMachine) TestUtils.getBlockEntity(helper, new BlockPos(0, 1, 0));
        every(helper, 20, () -> {
            input.getInventory().setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 64));
            for (int i = 0; i < output.getInventory().getSlots(); i++) {
                output.getInventory().setStackInSlot(i, ItemStack.EMPTY);
            }
            for (var part : controller.getParts()) {
                if (part instanceof EnergyHatchPartMachine hatch) {
                    hatch.energyContainer.setEnergyStored(hatch.energyContainer.getEnergyCapacity());
                }
            }
        });
        helper.runAfterDelay(TICKS, helper::succeed);
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = BATCH, timeoutTicks = TICKS + 200, manualOnly = true)
    public static void lcrBenchmark0(GameTestHelper helper) {
        lcr(helper);
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = BATCH, timeoutTicks = TICKS + 200, manualOnly = true)
    public static void lcrBenchmark1(GameTestHelper helper) {
        lcr(helper);
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = BATCH, timeoutTicks = TICKS + 200, manualOnly = true)
    public static void lcrBenchmark2(GameTestHelper helper) {
        lcr(helper);
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = BATCH, timeoutTicks = TICKS + 200, manualOnly = true)
    public static void lcrBenchmark3(GameTestHelper helper) {
        lcr(helper);
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = BATCH, timeoutTicks = TICKS + 200, manualOnly = true)
    public static void lcrBenchmark4(GameTestHelper helper) {
        lcr(helper);
    }

    @TestHolder()
    @GameTest(template = "lcr_input_separation", batch = BATCH, timeoutTicks = TICKS + 200, manualOnly = true)
    public static void lcrBenchmark5(GameTestHelper helper) {
        lcr(helper);
    }

    @TestHolder()
    @GameTest(template = "bench_32", batch = BATCH, timeoutTicks = TICKS + 200, manualOnly = true)
    public static void machineFieldBenchmark(GameTestHelper helper) {
        var cableBlock = GTMaterialBlocks.CABLE_BLOCKS.get(TagPrefix.wireGtHex.value(),
                GTMaterials.ManganesePhosphide.get());
        var pipeBlock = GTMaterialBlocks.ITEM_PIPE_BLOCKS.get(TagPrefix.pipeNormalItem.value(), GTMaterials.Tin.get());
        MachineDefinition[] kinds = { GTMachines.ELECTRIC_FURNACE[GTValues.LV].get(),
                GTMachines.MACERATOR[GTValues.LV].get(), GTMachines.ELECTRIC_FURNACE[GTValues.LV].get(),
                GTMachines.FORGE_HAMMER[GTValues.LV].get() };
        List<SimpleTieredMachine> machines = new ArrayList<>();
        for (int row = 0; row < 10; row++) {
            int z = row * 3 + 1;
            List<PipeBlockEntity<?, ?>> cables = new ArrayList<>(), pipes = new ArrayList<>();
            var source = (CreativeEnergyContainerMachine) TestUtils.setMachine(helper, new BlockPos(0, 1, z),
                    GTMachines.CREATIVE_ENERGY.get());
            setField(source, "voltage", GTValues.V[GTValues.LV]);
            // the hex wire carries 32 A
            setField(source, "amps", 16);
            source.setWorkingEnabled(true);
            for (int x = 1; x < 31; x++) {
                helper.setBlock(new BlockPos(x, 1, z), cableBlock.get());
                var cable = helper.getBlockEntity(new BlockPos(x, 1, z), PipeBlockEntity.class);
                cable.setConnection(Direction.UP, true, false);
                cables.add(cable);
                helper.setBlock(new BlockPos(x, 3, z), pipeBlock.get());
                var pipe = helper.getBlockEntity(new BlockPos(x, 3, z), PipeBlockEntity.class);
                pipe.setConnection(Direction.DOWN, true, false);
                pipes.add(pipe);

                var machine = (SimpleTieredMachine) TestUtils.setMachine(helper, new BlockPos(x, 2, z),
                        kinds[(x + row) % kinds.length]);
                machine.setFrontFacing(Direction.NORTH);
                var output = machine.getTraits(AutoOutputTrait.class).getFirst();
                output.setItemOutputDirection(Direction.UP);
                output.setAllowAutoOutputItems(true);
                // every fifth machine is powered but has nothing it can make
                machine.importItems.setStackInSlot(0, new ItemStack(x % 5 == 0 ? Items.DIRT : Items.COBBLESTONE, 64));
                machines.add(machine);
            }
            cables.getFirst().setConnection(Direction.WEST, true, false);
            connectRow(cables);
            connectRow(pipes);
            pipes.getLast().setConnection(Direction.EAST, true, false);
            helper.setBlock(new BlockPos(31, 3, z), Blocks.CHEST);
        }
        for (int x = 0; x < 32; x += 2) {
            TestUtils.setMachine(helper, new BlockPos(x, 5, 31), GTMultiMachines.ELECTRIC_BLAST_FURNACE.get());
        }

        every(helper, 200, () -> {
            for (int row = 0; row < 10; row++) {
                helper.getBlockEntity(new BlockPos(31, 3, row * 3 + 1), ChestBlockEntity.class).clearContent();
            }
            for (var machine : machines) {
                var input = machine.importItems.getStackInSlot(0);
                if (input.getCount() < 32) {
                    var item = input.isEmpty() || input.is(Items.COBBLESTONE) ? Items.COBBLESTONE : Items.DIRT;
                    machine.importItems.setStackInSlot(0, new ItemStack(item, 64));
                }
            }
        });
        var server = helper.getLevel().getServer();
        for (int t = 1200; t <= TICKS; t += 2400) {
            int tick = t;
            helper.runAfterDelay(t, () -> GTCEu.LOGGER.info("benchmark: tick {}: {} of {} machines working, {} ms/t",
                    tick, machines.stream().filter(m -> m.getRecipeLogic().isWorking()).count(), machines.size(),
                    server.getAverageTickTimeNanos() / 1e6));
        }
        helper.runAfterDelay(TICKS, helper::succeed);
    }
}
