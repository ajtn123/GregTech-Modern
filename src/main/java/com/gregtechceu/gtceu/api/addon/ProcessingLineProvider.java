// SPDX-License-Identifier: LGPL-3.0-only
package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import org.jetbrains.annotations.Nullable;

/**
 * An installation may add paid layouts to these two controllers before registration. The default
 * factory, modifiers and base pattern are already on the builder. A pack can retain them for the
 * standard layout. Registering two owners would allow the last factory to silently replace the first.
 */
public interface ProcessingLineProvider extends IGTAddon {

    void configureCrackingUnit(MultiblockMachineBuilder<CoilWorkableElectricMultiblockMachine> builder);

    void configureChemicalBath(MultiblockMachineBuilder<WorkableElectricMultiblockMachine> builder);

    static MachineEntry<MultiblockMachineDefinition> registerCrackingUnit(
                                                                          MultiblockMachineBuilder<CoilWorkableElectricMultiblockMachine> builder) {
        var provider = find();
        if (provider != null) provider.configureCrackingUnit(builder);
        return builder.register();
    }

    static MachineEntry<MultiblockMachineDefinition> registerChemicalBath(
                                                                          MultiblockMachineBuilder<WorkableElectricMultiblockMachine> builder) {
        var provider = find();
        if (provider != null) provider.configureChemicalBath(builder);
        return builder.register();
    }

    static int bathItemInputs() {
        return find() == null ? 1 : 2;
    }

    private static @Nullable ProcessingLineProvider find() {
        ProcessingLineProvider owner = null;
        for (var addon : AddonFinder.getAddonList()) {
            if (!(addon instanceof ProcessingLineProvider candidate)) continue;
            if (owner != null) throw new IllegalStateException("Multiple processing line providers: " +
                    owner.getClass().getName() + " and " + candidate.getClass().getName());
            owner = candidate;
        }
        return owner;
    }
}
