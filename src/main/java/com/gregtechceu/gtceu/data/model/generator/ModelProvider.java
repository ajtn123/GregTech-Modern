package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

import com.google.common.base.Preconditions;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Keeps the models built for one folder ({@code block} or {@code item}) of a mod.
 *
 * @param <T> the type of the model builders
 */
public abstract class ModelProvider<T extends ModelBuilder<T>> {

    public static final String BLOCK_FOLDER = "block";
    public static final String ITEM_FOLDER = "item";

    protected final String modid;
    protected final String folder;
    protected final BiFunction<Identifier, ExistingFileHelper, T> factory;
    public final Map<Identifier, T> generatedModels = new LinkedHashMap<>();
    public final ExistingFileHelper existingFileHelper;
    protected ModelSerializer serializer = ModelSerializer.SIMPLE;

    protected ModelProvider(String modid, String folder, BiFunction<Identifier, ExistingFileHelper, T> factory,
                            ExistingFileHelper existingFileHelper) {
        Preconditions.checkNotNull(modid);
        Preconditions.checkNotNull(folder);
        Preconditions.checkNotNull(factory);
        Preconditions.checkNotNull(existingFileHelper);
        this.modid = modid;
        this.folder = folder;
        this.factory = factory;
        this.existingFileHelper = existingFileHelper;
    }

    /**
     * @param path a model location, or a path in this mod's model folder
     */
    public T getBuilder(String path) {
        Preconditions.checkNotNull(path, "Path must not be null");
        Identifier outputLoc = extendWithFolder(path.contains(":") ? Identifier.parse(path) : modLoc(path));
        this.existingFileHelper.trackGenerated(outputLoc, ExistingFileHelper.MODEL);
        return generatedModels.computeIfAbsent(outputLoc, this::create);
    }

    private Identifier extendWithFolder(Identifier rl) {
        if (rl.getPath().contains("/")) {
            return rl;
        }
        return rl.withPrefix(folder + "/");
    }

    protected T create(Identifier location) {
        T model = factory.apply(location, existingFileHelper);
        model.serializer = serializer;
        return model;
    }

    /**
     * Sets how the models made from now on refer to the models they use.
     */
    public void setSerializer(ModelSerializer serializer) {
        this.serializer = serializer;
    }

    public Identifier modLoc(String name) {
        return Identifier.fromNamespaceAndPath(modid, name);
    }

    public Identifier mcLoc(String name) {
        return Identifier.withDefaultNamespace(name);
    }

    public T withExistingParent(String name, String parent) {
        return withExistingParent(name, mcLoc(parent));
    }

    public T withExistingParent(String name, Identifier parent) {
        return getBuilder(name).parent(getExistingFile(parent));
    }

    public T cube(String name, Identifier down, Identifier up, Identifier north, Identifier south, Identifier east,
                  Identifier west) {
        return withExistingParent(name, "cube")
                .texture("down", down)
                .texture("up", up)
                .texture("north", north)
                .texture("south", south)
                .texture("east", east)
                .texture("west", west);
    }

    public T singleTexture(String name, Identifier parent, Identifier texture) {
        return singleTexture(name, parent, "texture", texture);
    }

    public T singleTexture(String name, Identifier parent, String textureKey, Identifier texture) {
        return withExistingParent(name, parent).texture(textureKey, texture);
    }

    public T cubeAll(String name, Identifier texture) {
        return singleTexture(name, mcLoc(BLOCK_FOLDER + "/cube_all"), "all", texture);
    }

    public T cubeTop(String name, Identifier side, Identifier top) {
        return withExistingParent(name, BLOCK_FOLDER + "/cube_top")
                .texture("side", side)
                .texture("top", top);
    }

    public T cubeBottomTop(String name, Identifier side, Identifier bottom, Identifier top) {
        return withExistingParent(name, BLOCK_FOLDER + "/cube_bottom_top")
                .texture("side", side)
                .texture("bottom", bottom)
                .texture("top", top);
    }

    public T cubeColumn(String name, Identifier side, Identifier end) {
        return withExistingParent(name, BLOCK_FOLDER + "/cube_column")
                .texture("side", side)
                .texture("end", end);
    }

    public T cubeColumnHorizontal(String name, Identifier side, Identifier end) {
        return withExistingParent(name, BLOCK_FOLDER + "/cube_column_horizontal")
                .texture("side", side)
                .texture("end", end);
    }

    public T orientable(String name, Identifier side, Identifier front, Identifier top) {
        return withExistingParent(name, BLOCK_FOLDER + "/orientable")
                .texture("side", side)
                .texture("front", front)
                .texture("top", top);
    }

    public T cross(String name, Identifier cross) {
        return singleTexture(name, mcLoc(BLOCK_FOLDER + "/cross"), "cross", cross);
    }

    /**
     * @return a model that isn't saved as a file of its own. A blockstate or GT model that uses it saves it next to
     *         itself, as 26.1 has no inline models.
     */
    public T nested() {
        return create(Identifier.fromNamespaceAndPath("dummy", "dummy"));
    }

    public ModelFile.ExistingModelFile getExistingFile(Identifier path) {
        ModelFile.ExistingModelFile ret = new ModelFile.ExistingModelFile(extendWithFolder(path), existingFileHelper);
        ret.assertExistence();
        return ret;
    }

    public boolean isGenerated(Identifier location) {
        return generatedModels.containsKey(location);
    }

    /**
     * Saves a nested model under a location of its own, if it isn't saved yet.
     *
     * @return the model's location
     */
    public Identifier saveNested(T model, Identifier location) {
        if (generatedModels.get(model.getUncheckedLocation()) == model) {
            return model.getUncheckedLocation();
        }
        model.location = location;
        this.existingFileHelper.trackGenerated(location, ExistingFileHelper.MODEL);
        generatedModels.put(location, model);
        return location;
    }

    public void clear() {
        generatedModels.clear();
    }
}
