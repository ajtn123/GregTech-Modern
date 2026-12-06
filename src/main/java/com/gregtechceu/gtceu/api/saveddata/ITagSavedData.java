package com.gregtechceu.gtceu.api.saveddata;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
        return new SavedDataType<>(GTCEu.id(path), level -> loadLegacy(level, name, loader, constructor),
                level -> codec(level, loader));
    }

    private static <T extends SavedData & ITagSavedData> Codec<T> codec(@Nullable ServerLevel level,
                                                                         BiFunction<CompoundTag, HolderLookup.Provider, T> loader) {
        return CompoundTag.CODEC.xmap(tag -> loader.apply(tag, registries(level)),
                data -> data.save(new CompoundTag(), registries(level)));
    }

    /**
     * Data that has no 26.1 file yet is read from where it was saved before 26.1: {@code <name>.dat} in the
     * dimension's old data folder, which world upgrades leave in place for modded data.
     */
    private static <T extends SavedData & ITagSavedData> T loadLegacy(@Nullable ServerLevel level, String name,
                                                                      BiFunction<CompoundTag, HolderLookup.Provider, T> loader,
                                                                      Supplier<T> constructor) {
        if (level == null) return constructor.get();
        Path file = legacyDataFolder(level).resolve(name + ".dat");
        if (!Files.isRegularFile(file)) return constructor.get();
        try {
            CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
            T data = loader.apply(tag, level.registryAccess());
            // saves the data at its 26.1 location; the old file is left as it was
            data.setDirty();
            GTCEu.LOGGER.info("Loaded GT saved data {} of {} from {}", name, level.dimension().identifier(), file);
            return data;
        } catch (IOException | RuntimeException e) {
            GTCEu.LOGGER.error("Could not load GT saved data from {}", file, e);
            return constructor.get();
        }
    }

    /**
     * @return a dimension's data folder before 26.1, which kept the vanilla dimensions outside {@code dimensions}
     */
    private static Path legacyDataFolder(ServerLevel level) {
        Path root = level.getServer().getWorldPath(LevelResource.ROOT);
        ResourceKey<Level> dimension = level.dimension();
        Path folder;
        if (dimension == Level.OVERWORLD) folder = root;
        else if (dimension == Level.NETHER) folder = root.resolve("DIM-1");
        else if (dimension == Level.END) folder = root.resolve("DIM1");
        else folder = root.resolve("dimensions").resolve(dimension.identifier().getNamespace())
                .resolve(dimension.identifier().getPath());
        return folder.resolve("data");
    }

    private static HolderLookup.Provider registries(@Nullable ServerLevel level) {
        return level != null ? level.registryAccess() : GTCEu.getMinecraftServer().registryAccess();
    }
}
