package com.gregtechceu.gtceu.client.model.machine;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.client.model.GTBakedModel;
import com.gregtechceu.gtceu.client.model.GTUnbakedBlockStateModel;
import com.gregtechceu.gtceu.client.model.machine.multipart.MultiPartBakedModel;
import com.gregtechceu.gtceu.client.model.machine.multipart.MultiPartUnbakedModel;
import com.gregtechceu.gtceu.client.model.machine.variant.MachineVariants;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;

import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.model.data.ModelData;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A machine model file ({@code "loader": "gtceu:machine"}). It has no geometry of its own: a {@code gtceu:model}
 * block state model ({@link GTUnbakedBlockStateModel}) refers to it and bakes it into a {@link MachineModel}.
 */
public class UnbakedMachineModel extends AbstractUnbakedModel {

    @Getter
    private final MachineDefinition definition;
    /** The models of each render state; null where a state has no model. */
    @Getter
    private final Map<MachineRenderState, @Nullable MachineVariants> models;
    @Getter
    private final @Nullable MultiPartUnbakedModel multiPart;
    @Getter
    private final List<DynamicRender<?, ?>> dynamicRenders;
    private final Set<String> replaceableTextures;
    private final Map<String, Identifier> textureOverrides;

    public UnbakedMachineModel(StandardModelParameters parameters,
                               MachineDefinition definition,
                               Map<MachineRenderState, @Nullable MachineVariants> models,
                               @Nullable MultiPartUnbakedModel multiPart,
                               List<DynamicRender<?, ?>> dynamicRenders,
                               Set<String> replaceableTextures,
                               Map<String, Identifier> textureOverrides) {
        super(parameters);
        this.definition = definition;
        this.models = models;
        this.multiPart = multiPart;
        this.dynamicRenders = dynamicRenders;
        this.replaceableTextures = replaceableTextures;
        this.textureOverrides = textureOverrides;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
        for (MachineVariants variants : models.values()) {
            if (variants != null) variants.resolveDependencies(resolver);
        }
        if (multiPart != null) {
            multiPart.resolveDependencies(resolver);
        }
    }

    /**
     * The item's geometry: the quads of the machine's default render state, as GT drew machine items before 26.1.
     * Item models that extend a machine model, through {@code minecraft:model}, render these.
     */
    @Override
    public UnbakedGeometry geometry() {
        return (textureSlots, baker, modelState, name) -> {
            MachineModel model = bake(baker, name, textureSlots, Variant.SimpleModelState.DEFAULT,
                    ambientOcclusion() == null || ambientOcclusion());
            RandomSource random = RandomSource.create(42L);
            QuadCollection.Builder quads = new QuadCollection.Builder();
            for (Direction side : Direction.values()) {
                for (BakedQuad quad : model.getQuads(null, side, random, ModelData.EMPTY, null)) {
                    quads.addCulledFace(side, quad);
                }
            }
            for (BakedQuad quad : model.getQuads(null, null, random, ModelData.EMPTY, null)) {
                quads.addUnculledFace(quad);
            }
            return quads.build();
        };
    }

    /**
     * @param self  this model, as resolved with its parents
     * @param state the rotation of the block state using the model
     */
    public MachineModel bake(ModelBaker baker, ResolvedModel self, Variant.SimpleModelState state) {
        MachineModel model = bake(baker, self, self.getTopTextureSlots(), state, self.getTopAmbientOcclusion());
        if (self.getTopTextureSlots().getMaterial(PARTICLE_TEXTURE_REFERENCE) != null) {
            model.setParticleIcon(self.resolveParticleMaterial(self.getTopTextureSlots(), baker).sprite());
        }
        return model;
    }

    private MachineModel bake(ModelBaker baker, ModelDebugName name, TextureSlots textureSlots,
                              Variant.SimpleModelState state, boolean ambientOcclusion) {
        Map<String, TextureAtlasSprite> textureOverrides = new HashMap<>();
        for (var entry : this.textureOverrides.entrySet()) {
            Material.Baked material = baker.materials().get(new Material(entry.getValue()), name);
            textureOverrides.put(entry.getKey(), material.sprite());
        }

        GTBakedModel missing = null;
        Map<MachineRenderState, GTBakedModel> baseModels = new IdentityHashMap<>();
        for (var entry : models.entrySet()) {
            MachineVariants variants = entry.getValue();
            if (variants != null) {
                baseModels.put(entry.getKey(), variants.bake(baker, state));
            } else if (multiPart == null) {
                if (missing == null) missing = GTBakedModel.of(baker.missingBlockModelPart());
                baseModels.put(entry.getKey(), missing);
            }
        }
        MultiPartBakedModel multiPart = this.multiPart == null ? null :
                this.multiPart.bake(definition.getStateDefinition(), baker, state);

        MachineModel model = new MachineModel(this.definition, baseModels, multiPart, this.dynamicRenders,
                ambientOcclusion);
        model.setReplaceableTextures(this.replaceableTextures);
        model.setTextureOverrides(textureOverrides);
        return model;
    }
}
