package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Adds a custom model loader ({@code "loader"}) and its properties to a model.
 *
 * @param <T> the type of the model builder this belongs to
 */
public abstract class CustomLoaderBuilder<T extends ModelBuilder<T>> {

    protected final Identifier loaderId;
    protected final T parent;
    protected final ExistingFileHelper existingFileHelper;
    protected final Map<String, Boolean> visibility = new LinkedHashMap<>();
    protected final boolean allowInlineElements;

    protected CustomLoaderBuilder(Identifier loaderId, T parent, ExistingFileHelper existingFileHelper,
                                  boolean allowInlineElements) {
        this.loaderId = loaderId;
        this.parent = parent;
        this.existingFileHelper = existingFileHelper;
        this.allowInlineElements = allowInlineElements;
    }

    public CustomLoaderBuilder<T> visibility(String partName, boolean show) {
        Preconditions.checkNotNull(partName, "partName must not be null");
        this.visibility.put(partName, show);
        return this;
    }

    public T end() {
        return parent;
    }

    private int nestedIndex;

    /**
     * Writes the models of a variant inside this model. Nested models are saved next to this model.
     */
    protected com.google.gson.JsonElement modelsToJson(ConfiguredModelList models) {
        var json = models.toJson(parent.getSerializer(), parent.getUncheckedLocation(), nestedIndex, false);
        nestedIndex += models.models().size();
        return json;
    }

    /**
     * Writes one model of a variant inside this model. Nested models are saved next to this model.
     */
    protected JsonObject modelToJson(ConfiguredModel model, boolean includeWeight) {
        return model.toJson(includeWeight, parent.getSerializer(), parent.getUncheckedLocation(), nestedIndex++,
                false);
    }

    public JsonObject toJson(JsonObject json) {
        nestedIndex = 0;
        json.addProperty("loader", loaderId.toString());
        if (!visibility.isEmpty()) {
            JsonObject visibilityObj = new JsonObject();
            visibility.forEach(visibilityObj::addProperty);
            json.add("visibility", visibilityObj);
        }
        return json;
    }

    @Override
    public String toString() {
        return loaderId.toString();
    }
}
