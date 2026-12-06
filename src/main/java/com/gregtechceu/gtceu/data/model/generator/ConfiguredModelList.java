package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

import com.google.common.base.Preconditions;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.List;

/**
 * The models of one blockstate variant: one model, or a weighted list of them.
 */
public record ConfiguredModelList(List<ConfiguredModel> models) {

    public ConfiguredModelList {
        Preconditions.checkArgument(!models.isEmpty(), "A variant needs at least one model");
        models = List.copyOf(models);
    }

    public ConfiguredModelList(ConfiguredModel... models) {
        this(List.of(models));
    }

    public ConfiguredModelList append(ConfiguredModel... models) {
        return new ConfiguredModelList(com.google.common.collect.ImmutableList.<ConfiguredModel>builder()
                .addAll(this.models).add(models).build());
    }

    /**
     * @param index the index of this list's first model within its owner, to name nested models
     */
    public JsonElement toJson(ModelSerializer serializer, Identifier owner, int index, boolean allowGTType) {
        if (models.size() == 1) {
            return models.getFirst().toJson(false, serializer, owner, index, allowGTType);
        }
        JsonArray ret = new JsonArray();
        for (int i = 0; i < models.size(); i++) {
            ret.add(models.get(i).toJson(true, serializer, owner, index + i, allowGTType));
        }
        return ret;
    }
}
