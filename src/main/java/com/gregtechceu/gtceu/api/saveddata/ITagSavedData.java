package com.gregtechceu.gtceu.api.saveddata;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Saved data that writes itself to a compound tag, as all saved data did before 26.1.
 * <p>
 * 26.1 saves data through a codec named by a {@link SavedDataType}; {@link #type} builds one that wraps the tag
 * methods, so GT's saved data keeps its tag format.
 */
public interface ITagSavedData {

    CompoundTag save(CompoundTag tag, HolderLookup.Provider registries);

    /**
     * @param name        the data's file name; a leading {@code gtceu_} or {@code gtceu.} is dropped, since the data
     *                    now lives in GT's namespace
     * @param constructor makes new, empty data
     * @param loader      loads data from a tag written by {@link #save}
     */
    static <T extends SavedData & ITagSavedData> SavedDataType<T> type(String name, Supplier<T> constructor,
                                                                        BiFunction<CompoundTag, HolderLookup.Provider, T> loader) {
        String path = name.startsWith(GTCEu.MOD_ID + "_") || name.startsWith(GTCEu.MOD_ID + ".") ?
                name.substring(GTCEu.MOD_ID.length() + 1) : name;
        return new SavedDataType<>(GTCEu.id(path), level -> constructor.get(), level -> codec(level, loader));
    }

    private static <T extends SavedData & ITagSavedData> Codec<T> codec(@Nullable ServerLevel level,
                                                                         BiFunction<CompoundTag, HolderLookup.Provider, T> loader) {
        return CompoundTag.CODEC.xmap(tag -> loader.apply(tag, registries(level)),
                data -> data.save(new CompoundTag(), registries(level)));
    }

    private static HolderLookup.Provider registries(@Nullable ServerLevel level) {
        return level != null ? level.registryAccess() : GTCEu.getMinecraftServer().registryAccess();
    }
}
