package com.gregtechceu.gtceu.common.pipelike.cable;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Finds the route from a source cable to every energy receiver in its net: the route with the least loss, and of
 * those the fewest cables (Dijkstra). Routes come out in that order. From the GTO edition (be6fd3dcb); GregTech's
 * walker took the fewest cables, so a short run of lossy cable could beat a longer, lossless one.
 * <p>
 * Cables connect as in {@link com.gregtechceu.gtceu.api.pipenet.PipeNetWalker}: both sides must be connected and
 * the far side not blocked.
 */
public final class EnergyNetWalker {

    /** At most this many cables are searched from one source, like the old walker's step limit. */
    private static final int MAX_CABLES = 32768;

    private record Entry(long loss, int hops, int node) implements Comparable<Entry> {

        @Override
        public int compareTo(Entry other) {
            int byLoss = Long.compare(loss, other.loss);
            return byLoss != 0 ? byLoss : Integer.compare(hops, other.hops);
        }
    }

    private final List<CableBlockEntity> nodes = new ArrayList<>();
    private final Reference2IntOpenHashMap<CableBlockEntity> index = new Reference2IntOpenHashMap<>();
    private final List<long[]> state = new ArrayList<>(); // loss, hops, parent, settled
    private final PriorityQueue<Entry> queue = new PriorityQueue<>();
    private final List<EnergyRoutePath> routes = new ArrayList<>();

    private EnergyNetWalker() {
        index.defaultReturnValue(-1);
    }

    @Nullable
    public static List<EnergyRoutePath> createNetData(EnergyNet pipeNet, BlockPos sourcePipe) {
        try {
            if (!(pipeNet.getLevel().getBlockEntity(sourcePipe) instanceof CableBlockEntity source)) {
                GTCEu.LOGGER.error("Energy net walker expected a cable at {}", sourcePipe);
                return null;
            }
            var walker = new EnergyNetWalker();
            walker.walk(source);
            return walker.routes;
        } catch (Exception e) {
            GTCEu.LOGGER.error("error while create net data for energynet", e);
        }
        return null;
    }

    private void walk(CableBlockEntity source) {
        visit(source, source.getNodeData().getLossPerBlock(), 1, -1);
        while (!queue.isEmpty()) {
            var entry = queue.poll();
            long[] s = state.get(entry.node());
            if (s[3] != 0 || entry.loss() != s[0] || entry.hops() != s[1]) continue; // settled or outdated
            s[3] = 1;
            expand(entry.node());
        }
    }

    private void expand(int i) {
        CableBlockEntity cable = nodes.get(i);
        BlockPos pos = cable.getBlockPos();
        CableBlockEntity[] path = null;
        for (Direction side : Direction.values()) {
            if (!cable.isConnected(side)) continue;
            if (cable.getNeighbor(side) instanceof CableBlockEntity next) {
                Direction back = side.getOpposite();
                if (next.isConnected(back) && !next.isBlocked(back)) relax(i, next);
                continue;
            }
            if (GTTransferUtils.getAdjacentEnergyContainer(cable.getLevel(), pos, side).isEmpty()) continue;
            if (path == null) path = pathTo(i);
            long[] s = state.get(i);
            routes.add(new EnergyRoutePath(pos.immutable(), side, path, (int) s[1], s[0]));
        }
    }

    private void relax(int from, CableBlockEntity next) {
        long[] f = state.get(from);
        long loss = f[0] + next.getNodeData().getLossPerBlock();
        int hops = (int) f[1] + 1;
        int j = index.getInt(next);
        if (j < 0) {
            visit(next, loss, hops, from);
            return;
        }
        long[] s = state.get(j);
        if (s[3] != 0 || loss > s[0] || (loss == s[0] && hops >= s[1])) return;
        s[0] = loss;
        s[1] = hops;
        s[2] = from;
        queue.add(new Entry(loss, hops, j));
    }

    private void visit(CableBlockEntity cable, long loss, int hops, int from) {
        if (nodes.size() >= MAX_CABLES) return;
        int j = nodes.size();
        nodes.add(cable);
        index.put(cable, j);
        state.add(new long[] { loss, hops, from, 0 });
        queue.add(new Entry(loss, hops, j));
    }

    /** The cables from the source to cable {@code i}, source first. */
    private CableBlockEntity[] pathTo(int i) {
        var path = new CableBlockEntity[(int) state.get(i)[1]];
        for (int k = path.length - 1, n = i; k >= 0; k--, n = (int) state.get(n)[2]) path[k] = nodes.get(n);
        return path;
    }
}
