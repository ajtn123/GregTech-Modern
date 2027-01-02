package com.gregtechceu.gtceu.data.pack;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.addon.AddonFinder;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.SharedConstants;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.criterion.ImpossibleTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootTable;

import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class GTDynamicDataPack implements PackResources {

    protected static final ObjectSet<String> SERVER_DOMAINS = new ObjectOpenHashSet<>();
    protected static final GTDynamicPackContents CONTENTS = new GTDynamicPackContents();

    private static final FileToIdConverter RECIPE_ID_CONVERTER = FileToIdConverter.json("recipe");
    private static final FileToIdConverter LOOT_TABLE_ID_CONVERTER = FileToIdConverter.json("loot_table");
    private static final FileToIdConverter ADVANCEMENT_ID_CONVERTER = FileToIdConverter.json("advancement");

    private final PackLocationInfo info;

    static {
        SERVER_DOMAINS.addAll(Sets.newHashSet(GTCEu.MOD_ID, "minecraft", "neoforge", "c", "kubejs"));
    }

    public GTDynamicDataPack(PackLocationInfo info) {
        this(info, AddonFinder.getAddons().keySet());
    }

    public GTDynamicDataPack(PackLocationInfo info, Collection<String> domains) {
        this.info = info;
        SERVER_DOMAINS.addAll(domains);
    }

    public static void addNamespace(String namespace) {
        SERVER_DOMAINS.add(namespace);
    }

    public static void clearServer() {
        CONTENTS.clearData();
    }

    public static void addResource(Identifier location, JsonElement obj) {
        addResource(location, obj.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static void addResource(Identifier location, byte[] data) {
        if (ConfigHolder.INSTANCE.dev.dumpRecipes) {
            Path parent = GTCEu.GTCEU_FOLDER.resolve("dumped/data");
            writeJson(location, parent, data);
        }
        CONTENTS.addToData(location, data);
    }

    // Bind the root only when generating recipes, after the criterion triggers have been registered.
    private static final class RecipeRoot {
        private static final AdvancementHolder HOLDER = Advancement.Builder.recipeAdvancement()
                .addCriterion("impossible",
                        CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                .build(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
    }

    public static Advancement.Builder recipeAdvancement() {
        return Advancement.Builder.recipeAdvancement().parent(RecipeRoot.HOLDER);
    }

    public static void addRecipe(Identifier recipeId, Recipe<?> recipe, @Nullable AdvancementHolder advancement,
                                 HolderLookup.Provider registries) {
        JsonElement recipeJson = Recipe.CODEC
                .encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), recipe)
                .getOrThrow();
        addResource(RECIPE_ID_CONVERTER.idToFile(recipeId), recipeJson);

        if (advancement != null) {
            addAdvancement(advancement, registries);
        }
    }

    public static void addAdvancement(AdvancementHolder advancement, HolderLookup.Provider registries) {
        addAdvancement(advancement.id(), advancement.value(), registries);
    }

    public static void addAdvancement(Identifier loc, Advancement advancement, HolderLookup.Provider registries) {
        JsonElement advancementJson = Advancement.CODEC
                .encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), advancement)
                .getOrThrow();
        addResource(ADVANCEMENT_ID_CONVERTER.idToFile(loc), advancementJson);
    }

    public static void addLootTable(Identifier lootTableId, LootTable table, HolderLookup.Provider registries) {
        JsonElement lootTableJson = LootTable.DIRECT_CODEC
                .encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), table).getOrThrow();

        Identifier fileName = LOOT_TABLE_ID_CONVERTER.idToFile(lootTableId);
        if (CONTENTS.getResource(fileName) != null) {
            GTCEu.LOGGER.error("duplicate loot table: {}", lootTableId);
        }
        addResource(fileName, lootTableJson);
    }

    /**
     * if subdir is null, no file ending is appended.
     *
     * @param id     the resource location of the file to be written.
     * @param parent the parent folder where to write data to.
     * @param json   the json to write.
     */
    @ApiStatus.Internal
    public static void writeJson(Identifier id, Path parent, byte[] json) {
        try {
            Path file = parent.resolve(id.getNamespace()).resolve(id.getPath());

            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                output.write(json);
            }
        } catch (IOException e) {
            GTCEu.LOGGER.error("Failed to write JSON export for file {}", id, e);
        }
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        if (elements.length > 0 && elements[0].equals("pack.png")) {
            return () -> GTCEu.class.getResourceAsStream("/icon.png");
        }
        return null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
        if (type == PackType.SERVER_DATA) {
            return CONTENTS.getResource(location);
        } else {
            return null;
        }
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput resourceOutput) {
        if (packType == PackType.SERVER_DATA) {
            CONTENTS.listResources(namespace, path, resourceOutput);
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.SERVER_DATA ? SERVER_DOMAINS : Set.of();
    }

    @SuppressWarnings("unchecked")
    @Override
    public @Nullable <T> T getMetadataSection(MetadataSectionType<T> metaReader) {
        if (metaReader.name().equals(PackMetadataSection.SERVER_TYPE.name())) {
            return (T) new PackMetadataSection(Component.translatable("pack.gtceu.dynamic_data.description"),
                    new InclusiveRange<>(SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA)));
        }
        return null;
    }

    @Override
    public PackLocationInfo location() {
        return info;
    }

    @Override
    public void close() {
        // NOOP
    }
}
