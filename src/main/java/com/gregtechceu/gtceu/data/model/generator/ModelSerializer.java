package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

/**
 * Decides how blockstates and GT models refer to the models they use.
 */
public interface ModelSerializer {

    /** Loaders whose models render through the {@code gtceu:model} blockstate variant type. */
    java.util.Set<Identifier> GT_LOADERS = java.util.Set.of(
            Identifier.fromNamespaceAndPath("gtceu", "machine"),
            Identifier.fromNamespaceAndPath("gtceu", "pipe"));

    Identifier GT_MODEL_TYPE = Identifier.fromNamespaceAndPath("gtceu", "model");

    /**
     * @param model    a model a blockstate or model refers to
     * @param owner    the location of what refers to it
     * @param index    the reference's index within its owner, to name nested models
     * @return the model's location; a nested model is saved under one derived from its owner
     */
    Identifier locate(ModelFile model, Identifier owner, int index);

    /**
     * @return whether the model at the location uses a GT model loader
     */
    boolean isGTModel(Identifier model);

    /**
     * Refers to models by location, and treats nested models as an error.
     */
    ModelSerializer SIMPLE = new ModelSerializer() {

        @Override
        public Identifier locate(ModelFile model, Identifier owner, int index) {
            if (model instanceof ModelBuilder<?> builder && builder.getUncheckedLocation().getNamespace()
                    .equals("dummy")) {
                throw new IllegalStateException("Nested model in " + owner + " has no provider to save it");
            }
            return model.getLocation();
        }

        @Override
        public boolean isGTModel(Identifier model) {
            return false;
        }
    };

    /**
     * @return whether a model builder uses a GT model loader
     */
    static boolean usesGTLoader(ModelFile model) {
        return model instanceof ModelBuilder<?> builder && builder.customLoader != null &&
                GT_LOADERS.contains(builder.customLoader.loaderId);
    }
}
