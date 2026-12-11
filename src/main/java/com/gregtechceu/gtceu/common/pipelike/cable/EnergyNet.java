package com.gregtechceu.gtceu.common.pipelike.cable;

import com.gregtechceu.gtceu.api.data.chemical.material.properties.WireProperties;
import com.gregtechceu.gtceu.api.pipenet.LevelPipeNet;
import com.gregtechceu.gtceu.api.pipenet.Node;
import com.gregtechceu.gtceu.api.pipenet.PipeNet;
import com.gregtechceu.gtceu.utils.FacingPos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import java.util.*;
import java.util.HashSet;
import java.util.Set;

public class EnergyNet extends PipeNet<WireProperties> {

    private final Map<BlockPos, List<EnergyRoutePath>> NET_DATA = new HashMap<>();
    /**
     * The cable sides the cached routes end at. Routes look up the energy container at their end on each transfer, so
     * a change in a container already at the end of a route keeps them.
     */
    private final Set<FacingPos> endpoints = new HashSet<>();

    private long lastEnergyFluxPerSec;
    private long energyFluxPerSec;
    private long lastTime;

    protected EnergyNet(LevelPipeNet<WireProperties, ? extends EnergyNet> world) {
        super(world);
    }

    public List<EnergyRoutePath> getNetData(BlockPos pipePos) {
        List<EnergyRoutePath> data = NET_DATA.get(pipePos);
        if (data == null) {
            data = EnergyNetWalker.createNetData(this, pipePos);
            if (data == null) {
                // walker failed, don't cache so it tries again on next insertion
                return Collections.emptyList();
            }
            // least loss first, then fewest cables (GTO)
            data.sort(Comparator.comparingLong(EnergyRoutePath::getMaxLoss)
                    .thenComparingInt(EnergyRoutePath::getDistance));
            NET_DATA.put(pipePos, data);
            for (EnergyRoutePath route : data) {
                endpoints.add(new FacingPos(route.getTargetPipePos(), route.getTargetFacing()));
            }
        }
        return data;
    }

    @Override
    public void onNeighbourUpdate(BlockPos fromPos) {
        clearNetData();
    }

    @Override
    public void onNeighbourUpdate(BlockPos pipePos, Direction side, BlockPos fromPos) {
        if (!endpoints.contains(new FacingPos(pipePos, side))) clearNetData();
    }

    @Override
    public void onPipeConnectionsUpdate() {
        clearNetData();
    }

    private void clearNetData() {
        NET_DATA.clear();
        endpoints.clear();
    }

    @Override
    protected void transferNodeData(Map<BlockPos, Node<WireProperties>> transferredNodes,
                                    PipeNet<WireProperties> parentNet) {
        super.transferNodeData(transferredNodes, parentNet);
        clearNetData();
        ((EnergyNet) parentNet).clearNetData();
    }

    @Override
    protected void writeNodeData(WireProperties nodeData, CompoundTag tagCompound) {
        tagCompound.putLong("voltage", nodeData.getVoltage());
        tagCompound.putInt("amperage", nodeData.getAmperage());
        tagCompound.putInt("loss", nodeData.getLossPerBlock());
    }

    @Override
    protected WireProperties readNodeData(CompoundTag tagCompound) {
        long voltage = tagCompound.getLongOr("voltage", 0L);
        int amperage = tagCompound.getIntOr("amperage", 0);
        int lossPerBlock = tagCompound.getIntOr("loss", 0);
        return new WireProperties(voltage, amperage, lossPerBlock);
    }

    //////////////////////////////////////
    // ******* Pipe Status *******//
    //////////////////////////////////////

    public long getEnergyFluxPerSec() {
        Level world = getLevel();
        if (world != null && !world.isClientSide() && (world.getGameTime() - lastTime) >= 20) {
            lastTime = world.getGameTime();
            clearCache();
        }
        return lastEnergyFluxPerSec;
    }

    public void addEnergyFluxPerSec(long energy) {
        energyFluxPerSec += energy;
    }

    public void clearCache() {
        lastEnergyFluxPerSec = energyFluxPerSec;
        energyFluxPerSec = 0;
    }
}
