package com.gregtechceu.gtceu.common.machine.electric;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;

/**
 * Runs Air Scrubber recipes like any single-block machine. Without environmental hazards it no longer cleans
 * pollution, as in the GTO edition.
 */
public class AirScrubberMachine extends SimpleTieredMachine {

    public AirScrubberMachine(BlockEntityCreationInfo info, int tier) {
        super(info, tier, GTMachineUtils.largeTankSizeFunction);
    }
}
