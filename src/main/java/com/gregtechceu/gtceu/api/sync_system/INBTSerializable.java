package com.gregtechceu.gtceu.api.sync_system;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;

import org.jetbrains.annotations.UnknownNullability;

/**
 * An object that can be saved to and loaded from an NBT tag.
 * <p>
 * NeoForge removed its {@code INBTSerializable} in favour of {@code ValueIOSerializable}. GregTech's sync system and
 * storage classes still exchange NBT tags, so they keep this interface with the same contract.
 */
public interface INBTSerializable<T extends Tag> {

    @UnknownNullability
    T serializeNBT(HolderLookup.Provider provider);

    void deserializeNBT(HolderLookup.Provider provider, T nbt);
}
