package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

import com.google.common.base.Preconditions;

/**
 * A model, referred to by its location.
 */
public abstract class ModelFile {

    protected Identifier location;

    protected ModelFile(Identifier location) {
        this.location = location;
    }

    protected abstract boolean exists();

    public Identifier getLocation() {
        assertExistence();
        return location;
    }

    /**
     * @return the location, without checking that the model exists
     */
    public Identifier getUncheckedLocation() {
        return location;
    }

    public void assertExistence() {
        Preconditions.checkState(exists(), "Model at %s does not exist", location);
    }

    public static class UncheckedModelFile extends ModelFile {

        public UncheckedModelFile(String location) {
            this(Identifier.parse(location));
        }

        public UncheckedModelFile(Identifier location) {
            super(location);
        }

        @Override
        protected boolean exists() {
            return true;
        }
    }

    public static class ExistingModelFile extends ModelFile {

        private final ExistingFileHelper existingHelper;

        public ExistingModelFile(Identifier location, ExistingFileHelper existingHelper) {
            super(location);
            this.existingHelper = existingHelper;
        }

        @Override
        protected boolean exists() {
            if (getUncheckedLocation().getPath().contains(".")) {
                // a full path, as used by obj models
                return existingHelper.exists(getUncheckedLocation(), ExistingFileHelper.MODEL.getPackType(), "",
                        "models");
            }
            return existingHelper.exists(getUncheckedLocation(), ExistingFileHelper.MODEL);
        }
    }
}
