package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.misc.forge.QuantumFluidHandlerItemStack;
import com.gregtechceu.gtceu.api.transfer.resource.FluidContainer;
import com.gregtechceu.gtceu.common.machine.storage.QuantumTankMachine;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;

import org.jetbrains.annotations.Nullable;

/**
 * A super or quantum tank item. A filled one drains fluid containers it is right-clicked with in an inventory, from
 * the GTO edition (6534928d9).
 */
public class QuantumTankMachineItem extends SuperStorageMachineItem {

    public QuantumTankMachineItem(MetaMachineBlock block, Properties properties) {
        super(block, properties);
    }

    public static QuantumTankMachineItem create(MetaMachineBlock block, Properties props) {
        return new QuantumTankMachineItem(block, props);
    }

    public void attachCapabilities(RegisterCapabilitiesEvent event) {
        long capacity = 0L;

        if (!QuantumTankMachine.TANK_CAPACITY.containsKey(getDefinition())) {
            GTCEu.LOGGER.error(
                    "Quantum tank " + getDefinition().getName() +
                            " does not have a registered TANK_CAPACITY, using capacity 0.");
        } else {
            capacity = QuantumTankMachine.TANK_CAPACITY.getLong(getDefinition());
        }

        final long finalCapacity = capacity;

        event.registerItem(Capabilities.Fluid.ITEM, (capStack, capAccess) -> new QuantumFluidHandlerItemStack(capAccess, finalCapacity), this);
    }

    @Override
    protected @Nullable ItemStack deposit(ItemStack stack, ItemStack source, Player player) {
        if (stack == source || !QuantumTankMachine.TANK_CAPACITY.containsKey(getDefinition())) return null;
        var destination = new QuantumFluidHandlerItemStack(ItemAccess.forStack(stack),
                QuantumTankMachine.TANK_CAPACITY.getLong(getDefinition()));
        if (destination.getResource(0).isEmpty()) return null;
        var from = FluidContainer.open(source);
        if (from == null) return source;
        int moved = ResourceHandlerUtil.move(from.handler(), destination, fluid -> true, Integer.MAX_VALUE, null);
        if (moved == 0) return source;
        var container = from.result();
        if (source.getCount() == 1) return container;
        source.shrink(1);
        player.getInventory().placeItemBackInInventory(container);
        return source;
    }
}
