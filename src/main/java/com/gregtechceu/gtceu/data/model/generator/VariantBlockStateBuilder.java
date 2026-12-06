package com.gregtechceu.gtceu.data.model.generator;

import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Builds a {@code variants} blockstate file.
 */
public class VariantBlockStateBuilder implements IGeneratedBlockState {

    private final Block owner;
    private final Map<PartialBlockstate, ConfiguredModelList> models = new LinkedHashMap<>();
    private final Set<BlockState> coveredStates = new HashSet<>();

    public VariantBlockStateBuilder(Block owner) {
        this.owner = owner;
    }

    public Block getOwner() {
        return owner;
    }

    public Map<PartialBlockstate, ConfiguredModelList> getModels() {
        return models;
    }

    public PartialBlockstate partialState() {
        return new PartialBlockstate(owner, this);
    }

    public VariantBlockStateBuilder addModels(PartialBlockstate state, ConfiguredModel... models) {
        Preconditions.checkNotNull(state, "state must not be null");
        Preconditions.checkArgument(models.length > 0, "Cannot set models to empty array");
        Preconditions.checkArgument(state.getOwner() == owner,
                "Cannot set models for a different block. Found: %s, Current: %s", state.getOwner(), owner);
        ConfiguredModelList existing = this.models.get(state);
        if (existing == null) {
            disjointCheck(state);
            this.models.put(state, new ConfiguredModelList(models));
        } else {
            this.models.put(state, existing.append(models));
        }
        return this;
    }

    public VariantBlockStateBuilder setModels(PartialBlockstate state, ConfiguredModel... model) {
        Preconditions.checkArgument(!this.models.containsKey(state), "Models already set for state: %s", state);
        return addModels(state, model);
    }

    private void disjointCheck(PartialBlockstate state) {
        List<BlockState> matching = owner.getStateDefinition().getPossibleStates().stream()
                .filter(state)
                .toList();
        for (BlockState covered : matching) {
            Preconditions.checkArgument(coveredStates.add(covered),
                    "Partial state %s is not disjoint with the existing states", state);
        }
    }

    public VariantBlockStateBuilder forAllStates(Function<BlockState, ConfiguredModel[]> mapper) {
        return forAllStatesExcept(mapper);
    }

    public VariantBlockStateBuilder forAllStatesExcept(Function<BlockState, ConfiguredModel[]> mapper,
                                                       Property<?>... ignored) {
        Set<PartialBlockstate> seen = new HashSet<>();
        for (BlockState fullState : owner.getStateDefinition().getPossibleStates()) {
            Map<Property<?>, Comparable<?>> propertyValues = GTUtil.stateValues(fullState);
            for (Property<?> p : ignored) {
                propertyValues.remove(p);
            }
            PartialBlockstate partialState = new PartialBlockstate(owner, propertyValues, this);
            if (seen.add(partialState)) {
                setModels(partialState, mapper.apply(fullState));
            }
        }
        return this;
    }

    @Override
    public JsonObject toJson(ModelSerializer serializer, Identifier location) {
        List<BlockState> missingStates = new ArrayList<>(owner.getStateDefinition().getPossibleStates());
        missingStates.removeAll(coveredStates);
        Preconditions.checkState(missingStates.isEmpty(), "Blockstate for block %s does not cover all states. " +
                "Missing: %s", owner, missingStates);

        JsonObject variants = new JsonObject();
        int index = 0;
        for (var entry : models.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(PartialBlockstate.comparingByProperties())).toList()) {
            variants.add(entry.getKey().toString(), entry.getValue().toJson(serializer, location, index, true));
            index += entry.getValue().models().size();
        }
        JsonObject main = new JsonObject();
        main.add("variants", variants);
        return main;
    }

    public static class PartialBlockstate implements Predicate<BlockState> {

        private final Block owner;
        private final SortedMap<Property<?>, Comparable<?>> setStates;
        private final VariantBlockStateBuilder outerBuilder;

        PartialBlockstate(Block owner, VariantBlockStateBuilder outerBuilder) {
            this(owner, Map.of(), outerBuilder);
        }

        PartialBlockstate(Block owner, Map<Property<?>, Comparable<?>> setStates,
                          VariantBlockStateBuilder outerBuilder) {
            for (Map.Entry<Property<?>, Comparable<?>> entry : setStates.entrySet()) {
                Property<?> prop = entry.getKey();
                Comparable<?> value = entry.getValue();
                Preconditions.checkArgument(owner.getStateDefinition().getProperties().contains(prop),
                        "Property %s not found on block %s", prop, owner);
                Preconditions.checkArgument(prop.getPossibleValues().contains(value),
                        "%s is not a valid value for %s", value, prop);
            }
            this.owner = owner;
            this.outerBuilder = outerBuilder;
            this.setStates = new TreeMap<>(Comparator.comparing(Property::getName));
            this.setStates.putAll(setStates);
        }

        public <T extends Comparable<T>> PartialBlockstate with(Property<T> prop, T value) {
            Preconditions.checkArgument(!setStates.containsKey(prop), "Property %s has already been set", prop);
            Map<Property<?>, Comparable<?>> newState = new HashMap<>(setStates);
            newState.put(prop, value);
            return new PartialBlockstate(owner, newState, outerBuilder);
        }

        public ConfiguredModel.Builder<VariantBlockStateBuilder> modelForState() {
            return new ConfiguredModel.Builder<>(this::addModels, List.of());
        }

        public VariantBlockStateBuilder addModels(ConfiguredModel... models) {
            return outerBuilder.addModels(this, models);
        }

        public VariantBlockStateBuilder setModels(ConfiguredModel... models) {
            return outerBuilder.setModels(this, models);
        }

        public PartialBlockstate partialState() {
            return outerBuilder.partialState();
        }

        public Block getOwner() {
            return owner;
        }

        public SortedMap<Property<?>, Comparable<?>> getSetStates() {
            return setStates;
        }

        @Override
        public boolean test(BlockState blockState) {
            if (blockState.getBlock() != owner) return false;
            for (Map.Entry<Property<?>, Comparable<?>> entry : setStates.entrySet()) {
                if (blockState.getValue(entry.getKey()) != entry.getValue()) return false;
            }
            return true;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PartialBlockstate that)) return false;
            return owner.equals(that.owner) && setStates.equals(that.setStates);
        }

        @Override
        public int hashCode() {
            return Objects.hash(owner, setStates);
        }

        @SuppressWarnings({ "unchecked", "rawtypes" })
        @Override
        public String toString() {
            return setStates.entrySet().stream()
                    .map(e -> e.getKey().getName() + "=" + ((Property) e.getKey()).getName(e.getValue()))
                    .collect(Collectors.joining(","));
        }

        public static Comparator<PartialBlockstate> comparingByProperties() {
            return (s1, s2) -> {
                List<Property<?>> props = new ArrayList<>(s1.setStates.keySet());
                props.addAll(s2.setStates.keySet());
                props.sort(Comparator.comparing(Property::getName));
                for (Property<?> prop : props.stream().distinct().toList()) {
                    int cmp = compareValues(prop, s1.setStates.get(prop), s2.setStates.get(prop));
                    if (cmp != 0) return cmp;
                }
                return 0;
            };
        }

        @SuppressWarnings({ "unchecked", "rawtypes" })
        private static int compareValues(Property prop, Comparable<?> v1, Comparable<?> v2) {
            if (v1 == null && v2 == null) return 0;
            if (v1 == null) return 1;
            if (v2 == null) return -1;
            return ((Comparable) v1).compareTo(v2);
        }
    }
}
