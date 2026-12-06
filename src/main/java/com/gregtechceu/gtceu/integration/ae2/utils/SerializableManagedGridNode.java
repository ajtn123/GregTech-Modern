package com.gregtechceu.gtceu.integration.ae2.utils;

import com.gregtechceu.gtceu.api.sync_system.INBTSerializable;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import appeng.api.networking.IGridNodeListener;
import appeng.me.ManagedGridNode;
import org.jetbrains.annotations.NotNull;

public class SerializableManagedGridNode extends ManagedGridNode implements INBTSerializable<CompoundTag> {

    public <T> SerializableManagedGridNode(T nodeOwner, IGridNodeListener<? super T> listener) {
        super(nodeOwner, listener);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.@NotNull Provider provider) {
        return GTUtil.serializeToTag(this, provider);
    }

    @Override
    public void deserializeNBT(HolderLookup.@NotNull Provider provider, @NotNull CompoundTag tag) {
        GTUtil.deserializeFromTag(this, provider, tag);
    }
}
