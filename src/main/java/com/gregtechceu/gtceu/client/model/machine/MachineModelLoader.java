package com.gregtechceu.gtceu.client.model.machine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.client.model.machine.multipart.MultiPartUnbakedModel;
import com.gregtechceu.gtceu.client.model.machine.variant.MachineVariants;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;

import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

/**
 * Loads machine model files ({@code "loader": "gtceu:machine"}). The {@code variants} and {@code multipart} entries
 * are written like those of a blockstate file, keyed by the machine's render state properties.
 */
public class MachineModelLoader implements UnbakedModelLoader<UnbakedMachineModel> {

    public static final MachineModelLoader INSTANCE = new MachineModelLoader();
    public static final Identifier ID = GTCEu.id("machine");
    private static final Logger LOGGER = LogManager.getLogger("GT MACHINE MODEL LOADER");

    private static final Splitter COMMA_SPLITTER = Splitter.on(',');
    private static final Splitter EQUAL_SPLITTER = Splitter.on('=').limit(2);

    private MachineModelLoader() {}

    @Override
    public UnbakedMachineModel read(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
        StandardModelParameters parameters = StandardModelParameters.parse(json, context);
        Identifier machineId = Identifier.parse(GsonHelper.getAsString(json, "machine"));
        MachineDefinition definition = GTRegistries.MACHINES.getValue(machineId);
        if (definition == null) {
            throw new JsonParseException("Unknown machine " + machineId);
        }

        // load the inner models
        final Map<String, MachineVariants> variants = new LinkedHashMap<>();
        if (json.has("variants")) {
            JsonObject variantsJson = GsonHelper.getAsJsonObject(json, "variants");
            for (Map.Entry<String, JsonElement> entry : variantsJson.entrySet()) {
                variants.put(entry.getKey(), MachineVariants.fromJson(entry.getValue()));
            }
        }
        final @Nullable MultiPartUnbakedModel multiPart;
        if (json.has("multipart")) {
            multiPart = MultiPartUnbakedModel.deserialize(GsonHelper.getAsJsonArray(json, "multipart"));
        } else {
            multiPart = null;
        }
        if (variants.isEmpty() && (multiPart == null || multiPart.selectors().isEmpty())) {
            throw new JsonParseException("Model for machine %s doesn't have 'variants' or 'multipart' defined"
                    .formatted(machineId));
        }

        // resolve the state -> variant map
        StateDefinition<MachineDefinition, MachineRenderState> stateDefinition = definition.getStateDefinition();
        ImmutableList<MachineRenderState> possibleStates = stateDefinition.getPossibleStates();
        Map<MachineRenderState, @Nullable MachineVariants> statesToModels = new IdentityHashMap<>();
        Set<MachineRenderState> overlapping = Collections.newSetFromMap(new IdentityHashMap<>());
        variants.forEach((key, curModel) -> {
            try {
                possibleStates.stream().filter(predicate(stateDefinition, key)).forEach(state -> {
                    MachineVariants prevModel = statesToModels.put(state, curModel);
                    if (prevModel != null) {
                        overlapping.add(state);
                        LOGGER.warn("Overlapping definition for machine '{}' variant '{}' with: '{}'",
                                machineId, key, variants.entrySet().stream()
                                        .filter(entry -> entry.getValue() == prevModel)
                                        .findFirst()
                                        .map(Map.Entry::getKey)
                                        .orElse("Invalid key? This shouldn't happen"));
                    }
                });
            } catch (Exception e) {
                LOGGER.warn("Exception loading model for machine: '{}' for variant: '{}': {}", machineId, key, e);
            }
        });
        for (MachineRenderState state : possibleStates) {
            if (overlapping.contains(state)) {
                statesToModels.put(state, null);
            } else if (!statesToModels.containsKey(state)) {
                if (multiPart == null) {
                    LOGGER.warn("Exception loading model for machine: '{}' missing model for variant: '{}'",
                            machineId, state);
                }
                statesToModels.put(state, null);
            }
        }

        // load dynamic renders
        List<DynamicRender<?, ?>> dynamicRenders = new ArrayList<>();
        JsonArray array = GsonHelper.getAsJsonArray(json, "dynamic_renders", null);
        if (array != null) {
            for (JsonElement entry : array) {
                dynamicRenders.add(DynamicRender.CODEC.parse(JsonOps.INSTANCE, entry).getOrThrow());
            }
        }

        // CTM info etc.
        Set<String> replaceableTextures = new HashSet<>();
        array = GsonHelper.getAsJsonArray(json, "replaceable_textures", null);
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                replaceableTextures.add(GsonHelper.convertToString(array.get(i),
                        "replaceable_textures[%s]".formatted(i)));
            }
        }
        Map<String, Identifier> textureOverrides = new HashMap<>();
        JsonObject overrideJson = GsonHelper.getAsJsonObject(json, "texture_overrides", null);
        if (overrideJson != null) {
            for (var entry : overrideJson.asMap().entrySet()) {
                String value = GsonHelper.convertToString(entry.getValue(), entry.getKey());
                textureOverrides.put(entry.getKey(), Identifier.parse(value));
            }
        }

        return new UnbakedMachineModel(parameters, definition, statesToModels, multiPart, dynamicRenders,
                replaceableTextures, textureOverrides);
    }

    public static Predicate<MachineRenderState> predicate(StateDefinition<MachineDefinition, MachineRenderState> container,
                                                           String variant) {
        Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();

        for (String propertyEntry : COMMA_SPLITTER.split(variant)) {
            Iterator<String> keyValue = EQUAL_SPLITTER.split(propertyEntry).iterator();
            if (keyValue.hasNext()) {
                String key = keyValue.next();
                Property<?> property = container.getProperty(key);
                if (property != null && keyValue.hasNext()) {
                    String value = keyValue.next();
                    Comparable<?> comparable = getValueHelper(property, value);
                    if (comparable == null) {
                        throw new RuntimeException("Unknown value: '" + value +
                                "' for machine model state property: '" + key + "' " + property.getPossibleValues());
                    }

                    properties.put(property, comparable);
                } else if (!key.isEmpty()) {
                    throw new RuntimeException("Unknown machine model state property: '" + key + "'");
                }
            }
        }

        MachineDefinition machine = container.getOwner();
        return (state) -> {
            if (state == null || !state.is(machine)) {
                return false;
            }
            for (var entry : properties.entrySet()) {
                if (!Objects.equals(state.getValue(entry.getKey()), entry.getValue())) {
                    return false;
                }
            }
            return true;
        };
    }

    @Nullable
    static <T extends Comparable<T>> T getValueHelper(Property<T> property, String value) {
        return property.getValue(value).orElse(null);
    }
}
