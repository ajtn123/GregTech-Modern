package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;

import net.minecraft.core.BlockPos;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongArrays;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Where a formed multiblock can take parts such as hatches and buses, from the GTO edition's part position view
 * (c3691a08): positions whose predicate accepts a part but hold something else, and positions holding a part.
 */
public final class PartPositions {

    /** The most positions sent to a player; beyond this the nearest ones are kept. */
    public static final int MAX_POSITIONS = 4096;

    private PartPositions() {}

    /**
     * @param open   positions that accept a part but hold another block
     * @param filled positions holding one of the controller's parts
     * @param total  how many positions there were before the nearest {@link #MAX_POSITIONS} were kept
     */
    public record Result(long[] open, long[] filled, int total) {

        public boolean isTruncated() {
            return open.length + filled.length < total;
        }
    }

    /** Whether {@code predicate} accepts a machine that is not {@code owner} or another multiblock's controller. */
    public static boolean acceptsPart(MultiPredicate predicate, MachineDefinition owner) {
        for (var base : predicate.expand()) {
            for (var candidate : base.getCandidates()) {
                if (candidate.getBlockState().getBlock() instanceof MetaMachineBlock machine &&
                        machine.definition != owner && !(machine.definition instanceof MultiblockMachineDefinition)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The part positions of {@code controller}'s formed structures, or {@code null} if none is formed. */
    public static @Nullable Result find(MultiblockControllerMachine controller, BlockPos viewer) {
        if (!controller.isFormed()) return null;
        var installed = new LongOpenHashSet();
        for (var part : controller.getParts()) installed.add(part.getBlockPos().asLong());
        long self = controller.getBlockPos().asLong();
        Map<MultiPredicate, Boolean> accepts = new IdentityHashMap<>();
        var open = new LongOpenHashSet();
        var filled = new LongOpenHashSet();
        for (String name : controller.getStructureNames()) {
            var state = controller.getPatternState(name);
            if (state == null || !state.isFormed()) continue;
            for (var cell : state.getCellPredicates().long2ObjectEntrySet()) {
                long pos = cell.getLongKey();
                if (pos == self) continue;
                if (installed.contains(pos)) {
                    filled.add(pos);
                } else if (accepts.computeIfAbsent(cell.getValue(),
                        p -> acceptsPart(p, controller.getDefinition()))) {
                            open.add(pos);
                        }
            }
        }
        int total = open.size() + filled.size();
        if (total <= MAX_POSITIONS) return new Result(open.toLongArray(), filled.toLongArray(), total);

        long[] all = new long[total];
        System.arraycopy(open.toLongArray(), 0, all, 0, open.size());
        System.arraycopy(filled.toLongArray(), 0, all, open.size(), filled.size());
        long center = viewer.asLong();
        LongArrays.quickSort(all, (a, b) -> Long.compare(distance(a, center), distance(b, center)));
        var keptOpen = new LongArrayList();
        var keptFilled = new LongArrayList();
        for (int i = 0; i < MAX_POSITIONS; i++) {
            (filled.contains(all[i]) ? keptFilled : keptOpen).add(all[i]);
        }
        return new Result(keptOpen.toLongArray(), keptFilled.toLongArray(), total);
    }

    private static long distance(long pos, long center) {
        long dx = BlockPos.getX(pos) - BlockPos.getX(center);
        long dy = BlockPos.getY(pos) - BlockPos.getY(center);
        long dz = BlockPos.getZ(pos) - BlockPos.getZ(center);
        return dx * dx + dy * dy + dz * dz;
    }
}
