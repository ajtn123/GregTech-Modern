package com.gregtechceu.gtceu.client.model.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.renderer.cover.FacadeCoverRenderer;
import com.gregtechceu.gtceu.common.item.behavior.FacadeItemBehaviour;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The facade item's model: its cover plate model, and the facade block's front faces on the plate.
 */
public class FacadeItemModel implements ItemModel {

    public static final Identifier ID = GTCEu.id("facade");

    private final ItemModel plate;
    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;

    public FacadeItemModel(ItemModel plate, ModelRenderProperties properties, Matrix4fc transformation) {
        this.plate = plate;
        this.properties = properties;
        this.transformation = transformation;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
                       ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner,
                       int seed) {
        plate.update(output, item, resolver, displayContext, level, owner, seed);

        BlockState facadeState = FacadeItemBehaviour.getFacadeStateNullable(item);
        if (facadeState == null) return;
        List<BakedQuad> quads = FacadeCoverRenderer.getItemQuads(facadeState);
        if (quads.isEmpty()) return;

        output.appendModelIdentityElement(facadeState);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        Vector3fc[] extents = CuboidItemModelWrapper.computeExtents(quads);
        Supplier<Vector3fc[]> extentsSupplier = () -> extents;
        layer.setExtents(extentsSupplier);
        layer.setLocalTransform(transformation);
        properties.applyToLayer(layer, displayContext);
        layer.prepareQuadList().addAll(quads);
    }

    /**
     * @param model the cover plate's block model, whose display transforms the facade faces share
     */
    public record Unbaked(Identifier model) implements ItemModel.Unbaked {

        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("model").forGetter(Unbaked::model))
                .apply(instance, Unbaked::new));

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(model);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            ItemModel plate = new CuboidItemModelWrapper.Unbaked(model, Optional.empty(), List.of())
                    .bake(context, transformation);
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolvedModel = baker.getModel(model);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolvedModel,
                    resolvedModel.getTopTextureSlots());
            return new FacadeItemModel(plate, properties, transformation);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
