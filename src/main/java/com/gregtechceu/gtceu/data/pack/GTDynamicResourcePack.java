package com.gregtechceu.gtceu.data.pack;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.addon.AddonFinder;
import com.gregtechceu.gtceu.client.color.GTItemTints;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.model.generator.BlockModelBuilder;
import com.gregtechceu.gtceu.data.model.generator.ConfiguredModel;
import com.gregtechceu.gtceu.data.model.generator.IGeneratedBlockState;
import com.gregtechceu.gtceu.data.model.generator.ItemModelBuilder;
import com.gregtechceu.gtceu.data.model.generator.ModelBuilder;
import com.gregtechceu.gtceu.data.model.generator.ModelFile;
import com.gregtechceu.gtceu.data.model.generator.ModelSerializer;
import com.gregtechceu.gtceu.data.model.generator.VariantBlockStateBuilder;
import com.gregtechceu.gtceu.integration.kjs.GregTechKubeJSPlugin;

import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.level.block.Block;

import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.data.pack.GTDynamicDataPack.writeJson;

public class GTDynamicResourcePack implements PackResources {

    protected static final ObjectSet<String> CLIENT_DOMAINS = new ObjectOpenHashSet<>();
    protected static final GTDynamicPackContents CONTENTS = new GTDynamicPackContents();

    private static final FileToIdConverter ATLAS_ID_CONVERTER = FileToIdConverter.json("atlases");
    public static final FileToIdConverter TEXTURE_ID_CONVERTER = SpriteSource.TEXTURE_ID_CONVERTER;
    public static final FileToIdConverter BLOCKSTATE_ID_CONVERTER = FileToIdConverter.json("blockstates");
    public static final FileToIdConverter MODEL_ID_CONVERTER = FileToIdConverter.json("models");
    public static final FileToIdConverter CLIENT_ITEM_ID_CONVERTER = FileToIdConverter.json("items");

    private final PackLocationInfo info;

    static {
        CLIENT_DOMAINS.addAll(Sets.newHashSet(GTCEu.MOD_ID, "minecraft", "neoforge", "c", "kubejs"));
    }

    public GTDynamicResourcePack(PackLocationInfo info) {
        this(info, AddonFinder.getAddons().keySet());
    }

    public GTDynamicResourcePack(PackLocationInfo info, Collection<String> domains) {
        this.info = info;
        CLIENT_DOMAINS.addAll(domains);

        if (GTCEu.Mods.isKubeJSLoaded()) {
            GregTechKubeJSPlugin.generateMachineBlockModels();
        }
    }

    public static void addNamespace(String namespace) {
        CLIENT_DOMAINS.add(namespace);
    }

    public static void clearClient() {
        CONTENTS.clearData();
    }

    public static void addResource(Identifier location, JsonElement obj) {
        addResource(location, obj.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static void addResource(Identifier location, byte[] data) {
        if (ConfigHolder.INSTANCE.dev.dumpAssets) {
            Path parent = GTCEu.GTCEU_FOLDER.resolve("dumped/assets");
            writeJson(location, parent, data);
        }
        CONTENTS.addToData(location, data);
    }

    public static void addBlockModel(Identifier loc, JsonElement obj) {
        if (!loc.getPath().startsWith("block/")) {
            loc = loc.withPrefix("block/");
        }
        addModel(loc, obj);
    }

    public static void addBlockModel(Identifier loc, Supplier<JsonElement> obj) {
        addBlockModel(loc, obj.get());
    }

    public static void addBlockModel(BlockModelBuilder builder) {
        addBlockModel(builder.getLocation(), builder.toJson());
    }

    /**
     * Adds an item model. An item id ({@code gtceu:foo}) also gets a client item definition that renders it.
     */
    public static void addItemModel(Identifier loc, JsonElement obj) {
        if (!loc.getPath().startsWith("item/")) {
            addClientItem(loc, loc.withPrefix("item/"));
            loc = loc.withPrefix("item/");
        }
        addModel(loc, obj);
    }

    /**
     * Adds a client item definition ({@code items/<id>.json}) that renders a model.
     */
    public static void addClientItem(Identifier itemId, Identifier model) {
        JsonObject modelJson = new JsonObject();
        modelJson.addProperty("type", "minecraft:model");
        modelJson.addProperty("model", model.toString());
        addClientItem(itemId, modelJson);
    }

    /**
     * Adds a client item definition ({@code items/<id>.json}).
     *
     * @param itemModel the item model, as in the definition's {@code model} field
     */
    public static void addClientItem(Identifier itemId, JsonObject itemModel) {
        BuiltInRegistries.ITEM.getOptional(itemId).ifPresent(item -> GTItemTints.withTints(item, itemModel));
        JsonObject definition = new JsonObject();
        definition.add("model", itemModel);
        addResource(CLIENT_ITEM_ID_CONVERTER.idToFile(itemId), definition);
    }

    public static void addItemModel(ItemModelBuilder builder) {
        addItemModel(builder.getLocation(), builder.toJson());
    }

    public static void addItemModel(Identifier loc, Supplier<JsonElement> obj) {
        addItemModel(loc, obj.get());
    }

    public static void addModel(Identifier loc, JsonElement obj) {
        loc = MODEL_ID_CONVERTER.idToFile(loc);
        addResource(loc, obj);
    }

    public static void addModel(Identifier loc, Supplier<JsonElement> obj) {
        addModel(loc, obj.get());
    }

    public static <T extends ModelBuilder<T>> void addModel(T builder) {
        addModel(builder.getLocation(), builder.toJson());
    }

    public static void addBlockState(Identifier loc, JsonElement stateJson) {
        loc = BLOCKSTATE_ID_CONVERTER.idToFile(loc);
        addResource(loc, stateJson);
    }

    public static void addBlockState(Identifier loc, Supplier<JsonElement> generator) {
        addBlockState(loc, generator.get());
    }

    public static void addBlockState(Block block, IGeneratedBlockState generator) {
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
        addBlockState(blockId, generator.toJson(ModelSerializer.SIMPLE, blockId));
    }

    /**
     * Adds a blockstate that gives every state of the block the model.
     */
    public static void addSimpleBlockState(Block block, Identifier model) {
        VariantBlockStateBuilder builder = new VariantBlockStateBuilder(block);
        builder.partialState().setModels(new ConfiguredModel(new ModelFile.UncheckedModelFile(model)));
        addBlockState(block, builder);
    }

    public static void addAtlasSpriteSource(Identifier atlasLoc, SpriteSource source) {
        addAtlasSpriteSourceList(atlasLoc, Collections.singletonList(source));
    }

    public static void addAtlasSpriteSourceList(Identifier loc, List<SpriteSource> sources) {
        loc = ATLAS_ID_CONVERTER.idToFile(loc);
        JsonElement sourceJson = SpriteSources.FILE_CODEC.encodeStart(JsonOps.INSTANCE, sources)
                .getOrThrow();
        addResource(loc, sourceJson);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... elements) {
        if (elements.length > 0 && elements[0].equals("pack.png")) {
            return () -> GTCEu.class.getResourceAsStream("/icon.png");
        }
        return null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
        if (type == PackType.CLIENT_RESOURCES) {
            return CONTENTS.getResource(location);
        }
        return null;
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput resourceOutput) {
        if (packType == PackType.CLIENT_RESOURCES) {
            CONTENTS.listResources(namespace, path, resourceOutput);
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? CLIENT_DOMAINS : Set.of();
    }

    @SuppressWarnings("unchecked")
    @Override
    public @Nullable <T> T getMetadataSection(MetadataSectionType<T> metaReader) {
        if (metaReader.name().equals(PackMetadataSection.CLIENT_TYPE.name())) {
            return (T) new PackMetadataSection(Component.translatable("pack.gtceu.dynamic_assets.description"),
                    new InclusiveRange<>(SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES)));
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
