package com.gregtechceu.gtceu.api.registry.registrate.provider;

import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.client.color.GTItemTints;
import com.gregtechceu.gtceu.client.item.GTItemProperties;
import com.gregtechceu.gtceu.client.item.GTItemPropertyRange;
import com.gregtechceu.gtceu.client.renderer.item.MachineItemSpecialRenderer;
import com.gregtechceu.gtceu.client.util.ExtendedBlockModelRotation;
import com.gregtechceu.gtceu.client.util.VariantRotationHelpers;
import com.gregtechceu.gtceu.data.GTProviderTypes;
import com.gregtechceu.gtceu.data.model.builder.MachineModelBuilder;
import com.gregtechceu.gtceu.data.model.generator.*;
import com.gregtechceu.gtceu.data.model.generator.ModelBuilder;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.LogicalSide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateProvider;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * GT's blockstate and model provider. It collects blockstates, block and item models and client item definitions
 * from GT's model builders, and writes them for datagen ({@link #run(CachedOutput)}) or GT's runtime resource pack
 * ({@link #collect(BiConsumer)}).
 */
public class GTBlockstateProvider implements RegistrateProvider, ModelSerializer {

    public static final ExistingFileHelper.ResourceType TEXTURE = ExistingFileHelper.TEXTURE;
    public static final ExistingFileHelper.ResourceType MODEL = ExistingFileHelper.MODEL;

    protected final AbstractRegistrate<?> parent;
    protected final @Nullable PackOutput output;
    protected final ExistingFileHelper existingFileHelper;
    protected final BlockModelProvider blockModels;
    protected final ItemModelProvider itemModels;
    protected final Map<Block, IGeneratedBlockState> registeredBlocks = new LinkedHashMap<>();
    /** Client item definitions ({@code items/<id>.json}), by item id. */
    protected final Map<Identifier, JsonObject> itemDefinitions = new LinkedHashMap<>();

    private static @Nullable GTBlockstateProvider CURRENT_PROVIDER = null;

    public GTBlockstateProvider(AbstractRegistrate<?> parent, @Nullable PackOutput output,
                                ExistingFileHelper existingFileHelper) {
        this.parent = parent;
        this.output = output;
        this.existingFileHelper = existingFileHelper;
        this.blockModels = new BlockModelProvider(parent.getModid(), existingFileHelper);
        this.itemModels = new ItemModelProvider(parent.getModid(), existingFileHelper);
        this.blockModels.setSerializer(this);
        this.itemModels.setSerializer(this);
    }

    public static @Nullable GTBlockstateProvider getCurrentProvider() {
        return CURRENT_PROVIDER;
    }

    @Override
    public LogicalSide getSide() {
        return LogicalSide.CLIENT;
    }

    @Override
    public String getName() {
        return "Blockstates and models (GT): " + parent.getModid();
    }

    /**
     * Runs the registered generators of a provider type with this provider.
     */
    protected void registerStatesAndModels(ProviderType<? extends GTBlockstateProvider> type) {
        parent.genData(type, this);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        if (output == null) {
            throw new IllegalStateException("This provider has no output");
        }
        CURRENT_PROVIDER = this;
        try {
            registerStatesAndModels(GTProviderTypes.GT_BLOCKSTATE);
            parent.genData(GTProviderTypes.GT_ITEM_MODEL, this);
            List<CompletableFuture<?>> futures = new ArrayList<>();
            collect((location, json) -> {
                var path = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                        .resolve(location.getNamespace()).resolve(location.getPath());
                futures.add(DataProvider.saveStable(cache, json, path));
            });
            return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
        } finally {
            CURRENT_PROVIDER = null;
        }
    }

    /**
     * Passes every generated file to the consumer, by its location in a resource pack
     * ({@code gtceu:blockstates/foo.json}). Nested models are saved as files of their own first.
     */
    public void collect(BiConsumer<Identifier, JsonElement> consumer) {
        addBlockItemDefinitions();
        for (Map.Entry<Block, IGeneratedBlockState> entry : registeredBlocks.entrySet()) {
            Identifier blockId = BuiltInRegistries.BLOCK.getKey(entry.getKey());
            consumer.accept(blockId.withPath(path -> "blockstates/" + path + ".json"),
                    entry.getValue().toJson(this, blockId));
        }
        writeModels(blockModels, consumer);
        writeModels(itemModels, consumer);
        itemDefinitions.forEach((itemId, json) -> consumer.accept(
                itemId.withPath(path -> "items/" + path + ".json"), json));
    }

    private static <T extends ModelBuilder<T>> void writeModels(ModelProvider<T> provider,
                                                                BiConsumer<Identifier, JsonElement> consumer) {
        // writing a model may save the nested models it uses, so write until no new ones come up
        Set<Identifier> written = new HashSet<>();
        while (written.size() < provider.generatedModels.size()) {
            for (T model : List.copyOf(provider.generatedModels.values())) {
                Identifier location = model.getUncheckedLocation();
                if (written.add(location)) {
                    consumer.accept(location.withPath(path -> "models/" + path + ".json"), model.toJson());
                }
            }
        }
    }

    public void clear() {
        blockModels.clear();
        itemModels.clear();
        registeredBlocks.clear();
        itemDefinitions.clear();
    }

    // region model serialization

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public Identifier locate(ModelFile model, Identifier owner, int index) {
        if (model instanceof BlockModelBuilder builder && !blockModels.isGenerated(builder.getUncheckedLocation())) {
            // a nested model: save it next to its owner
            Identifier base = owner.getPath().contains("/") ? owner : owner.withPrefix(ModelProvider.BLOCK_FOLDER +
                    "/");
            return blockModels.saveNested(builder, base.withSuffix("/part_" + index));
        } else if (model instanceof ItemModelBuilder builder &&
                !itemModels.isGenerated(builder.getUncheckedLocation())) {
                    Identifier base = owner.getPath().contains("/") ? owner : owner.withPrefix(ModelProvider.ITEM_FOLDER +
                            "/");
                    return itemModels.saveNested(builder, base.withSuffix("/part_" + index));
                }
        return model.getLocation();
    }

    @Override
    public boolean isGTModel(Identifier model) {
        return ModelSerializer.usesGTLoader(blockModels.generatedModels.get(model));
    }

    // endregion

    public ExistingFileHelper getExistingFileHelper() {
        return existingFileHelper;
    }

    public BlockModelProvider models() {
        return blockModels;
    }

    public ItemModelProvider itemModels() {
        return itemModels;
    }

    public Identifier modLoc(String name) {
        return Identifier.fromNamespaceAndPath(parent.getModid(), name);
    }

    public Identifier mcLoc(String name) {
        return Identifier.withDefaultNamespace(name);
    }

    public Identifier blockTexture(Block block) {
        Identifier name = BuiltInRegistries.BLOCK.getKey(block);
        return name.withPrefix(ModelProvider.BLOCK_FOLDER + "/");
    }

    // region blockstates

    public VariantBlockStateBuilder getVariantBuilder(Block block) {
        IGeneratedBlockState existing = registeredBlocks.get(block);
        if (existing instanceof VariantBlockStateBuilder builder) {
            return builder;
        }
        VariantBlockStateBuilder builder = new VariantBlockStateBuilder(block);
        registeredBlocks.put(block, builder);
        return builder;
    }

    public <T extends IGeneratedBlockState> T addBlockState(Block block, T generator) {
        registeredBlocks.put(block, generator);
        return generator;
    }

    public Optional<IGeneratedBlockState> getExistingBlockState(Block block) {
        return Optional.ofNullable(registeredBlocks.get(block));
    }

    public void simpleBlock(Block block) {
        simpleBlock(block, models().cubeAll(BuiltInRegistries.BLOCK.getKey(block).getPath(), blockTexture(block)));
    }

    public void simpleBlock(Block block, ModelFile model) {
        simpleBlock(block, new ConfiguredModel(model));
    }

    public void simpleBlock(Block block, ConfiguredModel... models) {
        getVariantBuilder(block).partialState().setModels(models);
    }

    public void simpleBlock(Block block, Function<ModelFile, ConfiguredModel[]> expander) {
        simpleBlock(block, expander.apply(models().cubeAll(BuiltInRegistries.BLOCK.getKey(block).getPath(),
                blockTexture(block))));
    }

    /**
     * Gives each state of a machine block the model, rotated to the machine's facing.
     */
    public VariantBlockStateBuilder machineBlock(Block block, ModelFile model, MachineDefinition definition) {
        return facingBlock(block, model, definition.getRotationState(), definition.isAllowExtendedFacing());
    }

    /**
     * Gives each state of a block the model, rotated to the block's facing.
     */
    public VariantBlockStateBuilder facingBlock(Block block, ModelFile model, RotationState rotationState,
                                                boolean allowExtendedFacing) {
        VariantBlockStateBuilder builder = getVariantBuilder(block);
        if (rotationState == RotationState.NONE) {
            builder.partialState().setModels(new ConfiguredModel(model));
            return builder;
        }
        return builder.forAllStatesExcept(state -> new ConfiguredModel[] {
                rotated(model, orientation(state, rotationState, allowExtendedFacing))
        }, ignoredFacingProperties(block, rotationState, allowExtendedFacing));
    }

    private static net.minecraft.world.level.block.state.properties.Property<?>[] ignoredFacingProperties(
                                                                                                          Block block,
                                                                                                          RotationState rotationState,
                                                                                                          boolean allowExtendedFacing) {
        List<net.minecraft.world.level.block.state.properties.Property<?>> ignored = new ArrayList<>(
                block.getStateDefinition().getProperties());
        ignored.remove(rotationState.property);
        if (allowExtendedFacing) {
            ignored.remove(GTBlockStateProperties.UPWARDS_FACING);
        }
        return ignored.toArray(net.minecraft.world.level.block.state.properties.Property<?>[]::new);
    }

    private static ExtendedBlockModelRotation orientation(BlockState state, RotationState rotationState,
                                                          boolean allowExtendedFacing) {
        Direction front = state.getValue(rotationState.property);
        if (allowExtendedFacing) {
            return ExtendedBlockModelRotation.getExtended(front, state.getValue(GTBlockStateProperties.UPWARDS_FACING));
        }
        return ExtendedBlockModelRotation.get(front);
    }

    /**
     * @return the model rotated to an orientation, in vanilla variant angles
     */
    public static ConfiguredModel rotated(ModelFile model, ExtendedBlockModelRotation orientation) {
        int[] angles = VariantRotationHelpers.toVanillaAngles(orientation.getAngleX(), orientation.getAngleY(),
                orientation.getAngleZ());
        return new ConfiguredModel(model, angles[0], angles[1], angles[2], false, ConfiguredModel.DEFAULT_WEIGHT);
    }

    // endregion

    // region items

    public String name(NonNullSupplier<? extends ItemLike> item) {
        return BuiltInRegistries.ITEM.getKey(item.get().asItem()).getPath();
    }

    public Identifier itemTexture(NonNullSupplier<? extends ItemLike> item) {
        return modLoc(ModelProvider.ITEM_FOLDER + "/" + name(item));
    }

    public ItemModelBuilder withExistingParent(String name, Identifier parent) {
        return itemModels.withExistingParent(name, parent);
    }

    public ItemModelBuilder getBuilder(String path) {
        return itemModels.getBuilder(path);
    }

    /**
     * An {@code item/generated} model for the item, with the given texture layers.
     */
    public ItemModelBuilder generated(NonNullSupplier<? extends ItemLike> item, Identifier... layers) {
        ItemModelBuilder ret = itemModels.getBuilder(ModelProvider.ITEM_FOLDER + "/" + name(item))
                .parent(new ModelFile.UncheckedModelFile("item/generated"));
        for (int i = 0; i < layers.length; i++) {
            ret = ret.texture("layer" + i, layers[i]);
        }
        return ret;
    }

    /**
     * An {@code item/generated} model for the item, with its own texture.
     */
    public ItemModelBuilder generated(NonNullSupplier<? extends ItemLike> item) {
        return generated(item, itemTexture(item));
    }

    /**
     * An item model whose parent is the block's model.
     */
    public ItemModelBuilder blockItem(NonNullSupplier<? extends ItemLike> block) {
        return blockItem(block, "");
    }

    public ItemModelBuilder blockItem(NonNullSupplier<? extends ItemLike> block, String suffix) {
        return itemModels.withExistingParent(name(block),
                modLoc(ModelProvider.BLOCK_FOLDER + "/" + name(block) + suffix));
    }

    /**
     * Adds a client item definition that renders a model.
     */
    public void simpleItem(Item item, Identifier model) {
        itemDefinitions.put(BuiltInRegistries.ITEM.getKey(item),
                clientItem(GTItemTints.withTints(item, plainItemModel(model))));
    }

    /**
     * Gives each block item of a block made here a client item definition, unless it has one. Before 26.1 a block
     * item without a model of its own got {@code item/<name>}, whose parent is the block's model; 26.1 needs an
     * {@code items/<name>.json}. It renders the item model if one was made, otherwise the block's model.
     */
    protected void addBlockItemDefinitions() {
        for (Block block : registeredBlocks.keySet()) {
            Item item = block.asItem();
            if (item == Items.AIR) continue;
            Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
            if (itemDefinitions.containsKey(itemId)) continue;
            Identifier itemModel = itemId.withPrefix(ModelProvider.ITEM_FOLDER + "/");
            if (itemModels.generatedModels.containsKey(itemModel) ||
                    (existingFileHelper.isEnabled() && existingFileHelper.exists(itemModel, ExistingFileHelper.MODEL))) {
                ensureClientItem(item);
                continue;
            }
            Identifier blockModel = BuiltInRegistries.BLOCK.getKey(block).withPrefix(ModelProvider.BLOCK_FOLDER + "/");
            if (!blockModels.generatedModels.containsKey(blockModel) &&
                    !existingFileHelper.exists(blockModel, ExistingFileHelper.MODEL)) {
                continue;
            }
            itemDefinitions.put(itemId, clientItem(GTItemTints.withTints(item, plainItemModel(blockModel))));
        }
    }

    /**
     * Adds a client item definition.
     */
    public void itemDefinition(Item item, JsonObject definition) {
        itemDefinitions.put(BuiltInRegistries.ITEM.getKey(item), definition);
    }

    /**
     * Gives the item a client item definition, unless it has one. It renders the item's model
     * ({@code <namespace>:item/<name>}), switching to the model's overrides by their properties.
     */
    public void ensureClientItem(Item item) {
        Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
        if (itemDefinitions.containsKey(itemId)) return;

        Identifier modelId = itemId.withPrefix(ModelProvider.ITEM_FOLDER + "/");
        ItemModelBuilder model = itemModels.generatedModels.get(modelId);
        JsonObject itemModel = GTItemTints.withTints(item, plainItemModel(modelId));
        if (model != null && !model.getOverrides().isEmpty()) {
            itemModel = rangeDispatch(itemModel, model.getOverrides());
        }
        if (model != null && model.getParent() != null &&
                blockModels.generatedModels.get(model.getParent().getLocation()) instanceof ModelBuilder<?> parent &&
                parent.getCustomLoader() instanceof MachineModelBuilder<?> machine) {
            // the machine model has no textures of its own; items take their particle from its default state
            String particle = machineParticle(parent);
            if (particle != null) model.texture("particle", particle);
            if (machine.rendersItems()) {
                itemModel = withMachineItemRender(itemModel, modelId);
            }
        }
        itemDefinitions.put(itemId, clientItem(itemModel));
    }

    /**
     * The particle texture of a machine model's first variant, following its parents and texture references.
     */
    private @Nullable String machineParticle(ModelBuilder<?> machineModel) {
        JsonObject json = machineModel.toJson();
        JsonElement variant;
        if (json.has("variants") && !json.getAsJsonObject("variants").isEmpty()) {
            variant = json.getAsJsonObject("variants").entrySet().iterator().next().getValue();
        } else if (json.has("multipart") && !json.getAsJsonArray("multipart").isEmpty()) {
            variant = json.getAsJsonArray("multipart").get(0).getAsJsonObject().get("apply");
        } else {
            return null;
        }
        if (variant.isJsonArray()) variant = variant.getAsJsonArray().get(0);
        if (!variant.isJsonObject() || !variant.getAsJsonObject().has("model")) return null;

        Map<String, String> textures = new HashMap<>();
        Identifier current = Identifier.parse(variant.getAsJsonObject().get("model").getAsString());
        for (int depth = 0; current != null && depth < 32; depth++) {
            JsonObject model = modelJson(current);
            if (model == null) break;
            if (model.has("textures")) {
                for (var entry : model.getAsJsonObject("textures").entrySet()) {
                    if (entry.getValue().isJsonPrimitive()) {
                        textures.putIfAbsent(entry.getKey(), entry.getValue().getAsString());
                    }
                }
            }
            current = model.has("parent") ? Identifier.parse(model.get("parent").getAsString()) : null;
        }
        String particle = textures.get("particle");
        for (int i = 0; particle != null && particle.startsWith("#") && i < 16; i++) {
            particle = textures.get(particle.substring(1));
        }
        return particle;
    }

    private @Nullable JsonObject modelJson(Identifier id) {
        ModelBuilder<?> builder = blockModels.generatedModels.get(id);
        if (builder == null) builder = itemModels.generatedModels.get(id);
        if (builder != null) return builder.toJson();
        if (!existingFileHelper.exists(id, ExistingFileHelper.MODEL)) return null;
        try (var reader = existingFileHelper.getResource(id, net.minecraft.server.packs.PackType.CLIENT_RESOURCES,
                ".json", "models").openAsReader()) {
            return com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
        } catch (java.io.IOException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Draws the machine's item renders, such as a quantum chest's contents, over its model.
     */
    private static JsonObject withMachineItemRender(JsonObject itemModel, Identifier model) {
        JsonObject renderer = new JsonObject();
        renderer.addProperty("type", MachineItemSpecialRenderer.ID.toString());
        JsonObject special = new JsonObject();
        special.addProperty("type", "minecraft:special");
        special.addProperty("base", model.toString());
        special.add("model", renderer);
        com.google.gson.JsonArray models = new com.google.gson.JsonArray();
        models.add(itemModel);
        models.add(special);
        JsonObject composite = new JsonObject();
        composite.addProperty("type", "minecraft:composite");
        composite.add("models", models);
        return composite;
    }

    private static JsonObject clientItem(JsonObject itemModel) {
        JsonObject definition = new JsonObject();
        definition.add("model", itemModel);
        return definition;
    }

    /** A copy of an item model, tints included, that renders another model. */
    private static JsonObject copyWithModel(JsonObject itemModel, Identifier model) {
        JsonObject json = itemModel.deepCopy();
        json.addProperty("model", model.toString());
        return json;
    }

    private static JsonObject plainItemModel(Identifier model) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:model");
        json.addProperty("model", model.toString());
        return json;
    }

    /**
     * Turns old-style model overrides on one numeric property into a {@code range_dispatch} item model over the
     * {@link GTItemProperties} property of that name.
     */
    private static JsonObject rangeDispatch(JsonObject fallback, List<ItemModelBuilder.OverrideBuilder> overrides) {
        Identifier property = null;
        List<Map.Entry<Float, Identifier>> entries = new ArrayList<>();
        for (var override : overrides) {
            if (override.getPredicates().size() != 1 || override.getModel() == null) {
                throw new IllegalStateException("Only overrides on one property are supported: " +
                        override.getPredicates());
            }
            var predicate = override.getPredicates().entrySet().iterator().next();
            if (property != null && !property.equals(predicate.getKey())) {
                throw new IllegalStateException("Overrides on more than one property: " + property + ", " +
                        predicate.getKey());
            }
            property = predicate.getKey();
            entries.add(Map.entry(predicate.getValue(), override.getModel().getLocation()));
        }
        // older overrides lose to later ones on the same threshold, as in the old override order
        Map<Float, Identifier> byThreshold = new TreeMap<>();
        entries.forEach(e -> byThreshold.put(e.getKey(), e.getValue()));

        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:range_dispatch");
        json.addProperty("property", GTItemPropertyRange.ID.toString());
        json.addProperty("name", Objects.requireNonNull(property).toString());
        com.google.gson.JsonArray entriesJson = new com.google.gson.JsonArray();
        byThreshold.forEach((threshold, model) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("threshold", threshold);
            entry.add("model", copyWithModel(fallback, model));
            entriesJson.add(entry);
        });
        json.add("entries", entriesJson);
        json.add("fallback", fallback);
        return json;
    }

    // endregion
}
