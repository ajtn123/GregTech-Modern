package com.gregtechceu.gtceu.integration.jade.provider;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.misc.LockableFluidTank;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.storage.CreativeTankMachine;
import com.gregtechceu.gtceu.common.machine.storage.QuantumTankMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEInputHatchPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEOutputHatchPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferProxyPartMachine;
import com.gregtechceu.gtceu.integration.ae2.slot.ExportOnlyAEFluidList;
import com.gregtechceu.gtceu.utils.GTMath;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.fluids.FluidStack;

import appeng.api.stacks.AEFluidKey;
import org.jetbrains.annotations.Nullable;
import snownee.jade.addon.universal.FluidStorageProvider;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.view.ClientViewGroup;
import snownee.jade.api.view.FluidView;
import snownee.jade.api.view.IClientExtensionProvider;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.ViewGroup;
import snownee.jade.impl.WailaClientRegistration;
import snownee.jade.util.FluidTextHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Custom FluidView info provider for any machines that require it
 * Currently: Quantum Tanks, Pattern Buffer Proxies
 * Defaults to Jade's normal FluidView provider
 */
public enum GTFluidStorageProvider implements IServerExtensionProvider<FluidView.Data>,
        IClientExtensionProvider<FluidView.Data, FluidView> {

    INSTANCE;

    @Override
    public Identifier getUid() {
        return GTCEu.id("custom_fluid_storage");
    }

    @Override
    public List<ClientViewGroup<FluidView>> getClientGroups(Accessor<?> accessor,
                                                            List<ViewGroup<FluidView.Data>> groups) {
        return ClientViewGroup.map(groups, GTFluidStorageProvider::readFluid, null);
    }

    @Override
    public @Nullable List<ViewGroup<FluidView.Data>> getGroups(Accessor<?> accessor) {
        if (accessor.getTarget() instanceof QuantumTankMachine qtm) {
            FluidStack stored = qtm.getStored();
            if (stored.isEmpty() && qtm instanceof CreativeTankMachine) return Collections.emptyList();
            if (stored.isEmpty() && qtm.isLocked()) {
                return List.of(new ViewGroup<>(List.of(lockedView(qtm.getLockedFluid(), qtm.getMaxAmount()))));
            }
            if (qtm instanceof CreativeTankMachine) {
                return List.of(new ViewGroup<>(List.of(view(stored, CREATIVE_CAPACITY))));
            }
            return List.of(new ViewGroup<>(List.of(view(stored, qtm.getMaxAmount()))));
        } else if (GTCEu.Mods.isAE2Loaded() && accessor.getTarget() instanceof MEPatternBufferPartMachine buffer) {
            var tank = buffer.getShareTank();
            List<FluidView.Data> list = new ArrayList<>(tank.getTanks());
            for (var storage : tank.getStorages()) {
                FluidStack stack = storage.getFluid();
                if (stack.isEmpty()) continue;
                list.add(view(stack, storage.getCapacity()));
            }
            return list.isEmpty() ? Collections.emptyList() : Collections.singletonList(new ViewGroup<>(list));
        } else if (GTCEu.Mods.isAE2Loaded() && accessor.getTarget() instanceof MEPatternBufferProxyPartMachine proxy) {
            var buffer = proxy.getBuffer();
            if (buffer == null) return Collections.emptyList();

            Accessor<?> accessor1 = WailaClientRegistration.instance().blockAccessor().from((BlockAccessor) accessor)
                    .blockEntity(buffer.self())
                    .build();
            return FluidStorageProvider.Extension.INSTANCE.getGroups(accessor1);
        } else if (GTCEu.Mods.isAE2Loaded() && accessor.getTarget() instanceof MEInputHatchPartMachine buffer) {
            var tanks = ((ExportOnlyAEFluidList) buffer.tank).getInventory();
            List<FluidView.Data> list = new ArrayList<>(tanks.length);
            for (var storage : tanks) {
                var stack = storage.getFluid();
                if (stack.isEmpty()) continue;
                int capacity = storage.getFluidConfig().getAmount();
                capacity = (capacity == 1 ? stack.getAmount() : capacity);
                list.add(view(stack, capacity));
            }
            return list.isEmpty() ? Collections.emptyList() : List.of(new ViewGroup<>(list));
        } else if (GTCEu.Mods.isAE2Loaded() && accessor.getTarget() instanceof MEOutputHatchPartMachine hatch) {
            List<FluidView.Data> list = new ArrayList<>();
            var iterator = hatch.storageIterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                if (entry.getKey() instanceof AEFluidKey fluidKey) {
                    FluidStack stack = fluidKey.toStack(GTMath.saturatedCast(entry.getLongValue()));
                    list.add(view(stack, entry.getLongValue()));
                }
            }
            return list.isEmpty() ? Collections.emptyList() : List.of(new ViewGroup<>(list));
        } else if (accessor.getTarget() instanceof FluidHatchPartMachine hatch &&
                hatch.tank instanceof LockableFluidTank lockableFluidTank) {
                    if (hatch.tank.getTanks() == 1 && hatch.tank.getFluidInTank(0).isEmpty() &&
                            lockableFluidTank.isLocked()) {
                        FluidStack locked = lockableFluidTank.getLockedFluid().getFluid();
                        return List.of(new ViewGroup<>(List.of(lockedView(locked, hatch.tank.getTankCapacity(0)))));
                    }
                }

        return FluidStorageProvider.Extension.INSTANCE.getGroups(accessor);
    }

    /** Sent as a creative tank's capacity, which the client shows as infinite. */
    private static final long CREATIVE_CAPACITY = Long.MAX_VALUE;

    private static FluidView.Data view(FluidStack stack, long capacity) {
        return new FluidView.Data(JadeFluidObject.of(stack.getFluid(), stack.getAmount(), stack.getComponentsPatch()),
                capacity);
    }

    /**
     * A locked but empty tank. Jade can't show a fluid with no amount, so this sends a bucket of it, and a negated
     * capacity that {@link #readFluid} recognizes and shows as empty.
     */
    private static FluidView.Data lockedView(FluidStack locked, long capacity) {
        return new FluidView.Data(JadeFluidObject.of(locked.getFluid(), 1000, locked.getComponentsPatch()),
                -capacity);
    }

    private static @Nullable FluidView readFluid(FluidView.Data data) {
        if (data.capacity() == CREATIVE_CAPACITY) {
            FluidView fluidView = FluidView.readDefault(data);
            if (fluidView == null) return null;
            fluidView.max = Component.literal("∞");
            fluidView.ratio = 1;
            return fluidView;
        }
        if (data.capacity() >= 0) return FluidView.readDefault(data);

        FluidView fluidView = FluidView.readDefault(new FluidView.Data(data.fluids(), -data.capacity()));
        if (fluidView == null) return null;

        fluidView.current = FluidTextHelper.getMillibuckets(0, true);
        fluidView.ratio = 0;
        return fluidView;
    }
}
