package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A model with the rotation and weight a blockstate variant gives it.
 */
public final class ConfiguredModel {

    public static final int DEFAULT_WEIGHT = 1;

    public final ModelFile model;
    public final int rotationX;
    public final int rotationY;
    public final int rotationZ;
    public final boolean uvLock;
    public final int weight;

    private static boolean isValidRotation(int rotation) {
        return rotation >= 0 && rotation % 90 == 0 && rotation / 90 <= 3;
    }

    public ConfiguredModel(ModelFile model, int rotationX, int rotationY, int rotationZ, boolean uvLock,
                           int weight) {
        Preconditions.checkNotNull(model);
        Preconditions.checkArgument(isValidRotation(rotationX), "Invalid x-rotation: %s", rotationX);
        Preconditions.checkArgument(isValidRotation(rotationY), "Invalid y-rotation: %s", rotationY);
        Preconditions.checkArgument(isValidRotation(rotationZ), "Invalid z-rotation: %s", rotationZ);
        Preconditions.checkArgument(weight >= 1, "Invalid weight: %s", weight);
        this.model = model;
        this.rotationX = rotationX;
        this.rotationY = rotationY;
        this.rotationZ = rotationZ;
        this.uvLock = uvLock;
        this.weight = weight;
    }

    public ConfiguredModel(ModelFile model, int rotationX, int rotationY, boolean uvLock, int weight) {
        this(model, rotationX, rotationY, 0, uvLock, weight);
    }

    public ConfiguredModel(ModelFile model, int rotationX, int rotationY, boolean uvLock) {
        this(model, rotationX, rotationY, uvLock, DEFAULT_WEIGHT);
    }

    public ConfiguredModel(ModelFile model) {
        this(model, 0, 0, false);
    }

    public static ConfiguredModel[] allYRotations(ModelFile model, int x, boolean uvlock) {
        return allYRotations(model, x, uvlock, DEFAULT_WEIGHT);
    }

    public static ConfiguredModel[] allYRotations(ModelFile model, int x, boolean uvlock, int weight) {
        return new ConfiguredModel[] {
                new ConfiguredModel(model, x, 0, uvlock, weight),
                new ConfiguredModel(model, x, 90, uvlock, weight),
                new ConfiguredModel(model, x, 180, uvlock, weight),
                new ConfiguredModel(model, x, 270, uvlock, weight)
        };
    }

    public static ConfiguredModel[] allRotations(ModelFile model, boolean uvlock) {
        return allRotations(model, uvlock, DEFAULT_WEIGHT);
    }

    public static ConfiguredModel[] allRotations(ModelFile model, boolean uvlock, int weight) {
        List<ConfiguredModel> models = new ArrayList<>();
        for (int x = 0; x < 360; x += 90) {
            for (ConfiguredModel model1 : allYRotations(model, x, uvlock, weight)) {
                models.add(model1);
            }
        }
        return models.toArray(ConfiguredModel[]::new);
    }

    /**
     * Writes this model as a vanilla variant. A model using a GT loader gets the {@code gtceu:model} type, unless
     * {@code allowGTType} is false, as for the variants inside GT models.
     */
    public JsonObject toJson(boolean includeWeight, ModelSerializer serializer, Identifier owner, int index,
                             boolean allowGTType) {
        JsonObject json = new JsonObject();
        Identifier location = serializer.locate(model, owner, index);
        if (allowGTType && (ModelSerializer.usesGTLoader(model) || serializer.isGTModel(location))) {
            json.addProperty("type", ModelSerializer.GT_MODEL_TYPE.toString());
        }
        json.addProperty("model", location.toString());
        if (rotationX != 0) json.addProperty("x", rotationX);
        if (rotationY != 0) json.addProperty("y", rotationY);
        if (rotationZ != 0) json.addProperty("z", rotationZ);
        if (uvLock) json.addProperty("uvlock", true);
        if (includeWeight && weight != DEFAULT_WEIGHT) json.addProperty("weight", weight);
        return json;
    }

    public static Builder<?> builder() {
        return new Builder<>(null, List.of());
    }

    public static class Builder<T> {

        private @Nullable ModelFile model;
        private final @Nullable Function<ConfiguredModel[], T> callback;
        private final List<ConfiguredModel> otherModels;
        private int rotationX;
        private int rotationY;
        private int rotationZ;
        private boolean uvLock;
        private int weight = DEFAULT_WEIGHT;

        /**
         * @param callback    what {@link #addModel()} passes the built models to
         * @param otherModels the models built before this one
         */
        public Builder(@Nullable Function<ConfiguredModel[], T> callback, List<ConfiguredModel> otherModels) {
            this.callback = callback;
            this.otherModels = otherModels;
        }

        public Builder<T> modelFile(ModelFile model) {
            this.model = Preconditions.checkNotNull(model, "Model must not be null");
            return this;
        }

        public Builder<T> rotationX(int rot) {
            Preconditions.checkArgument(isValidRotation(rot), "Invalid x-rotation: %s", rot);
            this.rotationX = rot;
            return this;
        }

        public Builder<T> rotationY(int rot) {
            Preconditions.checkArgument(isValidRotation(rot), "Invalid y-rotation: %s", rot);
            this.rotationY = rot;
            return this;
        }

        public Builder<T> rotationZ(int rot) {
            Preconditions.checkArgument(isValidRotation(rot), "Invalid z-rotation: %s", rot);
            this.rotationZ = rot;
            return this;
        }

        public Builder<T> uvLock(boolean value) {
            this.uvLock = value;
            return this;
        }

        public Builder<T> weight(int value) {
            Preconditions.checkArgument(value >= 1, "Invalid weight: %s", value);
            this.weight = value;
            return this;
        }

        public ConfiguredModel buildLast() {
            Preconditions.checkState(model != null, "No model set");
            return new ConfiguredModel(model, rotationX, rotationY, rotationZ, uvLock, weight);
        }

        public ConfiguredModel[] build() {
            List<ConfiguredModel> models = new ArrayList<>(otherModels);
            models.add(buildLast());
            return models.toArray(ConfiguredModel[]::new);
        }

        public T addModel() {
            Preconditions.checkState(callback != null, "Cannot use addModel() without a callback");
            return callback.apply(build());
        }

        public Builder<T> nextModel() {
            List<ConfiguredModel> models = new ArrayList<>(otherModels);
            models.add(buildLast());
            return new Builder<>(callback, models);
        }
    }
}
