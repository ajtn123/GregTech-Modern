package com.gregtechceu.gtceu.common.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.misc.forge.QuantumFluidHandlerItemStack;
import com.gregtechceu.gtceu.api.transfer.resource.FluidItemResourceHandler;
import com.gregtechceu.gtceu.common.machine.storage.QuantumTankMachine;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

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

        event.registerItem(Capabilities.Fluid.ITEM, (capStack, capAccess) -> FluidItemResourceHandler.of(capAccess,
                stack -> new QuantumFluidHandlerItemStack(stack, finalCapacity)), this);
    }

    @Override
    protected @Nullable ItemStack deposit(ItemStack stack, ItemStack source, Player player) {
        if (stack == source || !QuantumTankMachine.TANK_CAPACITY.containsKey(getDefinition())) return null;
        var destination = new QuantumFluidHandlerItemStack(stack,
                QuantumTankMachine.TANK_CAPACITY.getLong(getDefinition()));
        if (destination.getFluid().isEmpty()) return null;
        if (source.isEmpty()) return source;
        // Work on one container so stacked buckets cannot duplicate their contents
        var from = FluidUtil.getFluidHandler(source.copyWithCount(1)).orElse(null);
        if (from == null) return source;
        boolean changed = false;
        for (int tank = 0; tank < from.getTanks(); tank++) {
            var fluid = from.getFluidInTank(tank);
            if (!fluid.isEmpty() && !FluidUtil.tryFluidTransfer(destination, from, fluid, true).isEmpty()) {
                changed = true;
            }
        }
        if (!changed) return source;
        var container = from.getContainer();
        if (source.getCount() == 1) return container;
        source.shrink(1);
        ItemHandlerHelper.giveItemToPlayer(player, container);
        return source;
    }
}
