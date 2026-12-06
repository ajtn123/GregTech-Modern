package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ItemModelBuilder extends ModelBuilder<ItemModelBuilder> {

    protected final List<OverrideBuilder> overrides = new ArrayList<>();

    public ItemModelBuilder(Identifier outputLocation, ExistingFileHelper existingFileHelper) {
        super(outputLocation, existingFileHelper);
    }

    /**
     * Adds a model to use when the item's numeric properties reach values. 26.1 item models have no overrides: the
     * item's client item definition becomes a {@code range_dispatch} over them instead.
     */
    public OverrideBuilder override() {
        OverrideBuilder ret = new OverrideBuilder();
        overrides.add(ret);
        return ret;
    }

    public List<OverrideBuilder> getOverrides() {
        return overrides;
    }

    public class OverrideBuilder {

        private @Nullable ModelFile model;
        private final Map<Identifier, Float> predicates = new LinkedHashMap<>();

        public OverrideBuilder model(ModelFile model) {
            this.model = model;
            model.assertExistence();
            return this;
        }

        public OverrideBuilder predicate(Identifier key, float value) {
            this.predicates.put(key, value);
            return this;
        }

        public @Nullable ModelFile getModel() {
            return model;
        }

        public Map<Identifier, Float> getPredicates() {
            return predicates;
        }

        public ItemModelBuilder end() {
            Preconditions.checkState(model != null, "Override has no model");
            return ItemModelBuilder.this;
        }
    }
}
