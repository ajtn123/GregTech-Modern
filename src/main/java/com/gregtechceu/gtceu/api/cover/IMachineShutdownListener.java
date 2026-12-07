package com.gregtechceu.gtceu.api.cover;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

/**
 * A cover that is told when its machine suspends itself, such as a multiblock that ran out of power. From the GTO
 * edition.
 */
public interface IMachineShutdownListener {

    void onMachineShutdown();

    static void notify(MetaMachine machine) {
        for (var cover : machine.getCoverContainer().getCovers()) {
            if (cover instanceof IMachineShutdownListener listener) listener.onMachineShutdown();
        }
    }
}
