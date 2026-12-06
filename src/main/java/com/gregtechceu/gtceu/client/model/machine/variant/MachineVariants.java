package com.gregtechceu.gtceu.client.model.machine.variant;

import com.gregtechceu.gtceu.client.model.BlockStateModelView;
import com.gregtechceu.gtceu.client.model.GTBakedModel;

import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import com.mojang.math.OctahedralGroup;
import com.mojang.math.Quadrant;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import java.util.ArrayList;
import java.util.List;

/**
 * The models a machine or pipe state renders: one vanilla {@link Variant}, or a weighted list of them, written as in a
 * blockstate file. They are baked rotated by the block state's own rotation.
 */
public record MachineVariants(List<Weighted<Variant>> entries) {

    public static final Codec<MachineVariants> CODEC = Codec
            .either(BlockStateModel.Unbaked.ELEMENT_CODEC.listOf(), BlockStateModel.Unbaked.ELEMENT_CODEC)
            .xmap(either -> new MachineVariants(either.map(list -> list, List::of)),
                    variants -> Either.left(variants.entries()));

    public static MachineVariants fromJson(JsonElement json) throws JsonParseException {
        MachineVariants variants = CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
        if (variants.entries().isEmpty()) {
            throw new JsonParseException("Empty variant array");
        }
        return variants;
    }

    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        for (Weighted<Variant> entry : entries) {
            entry.value().resolveDependencies(resolver);
        }
    }

    public GTBakedModel bake(ModelBaker baker, Variant.SimpleModelState outer) {
        List<Weighted<BlockStateModel>> baked = new ArrayList<>(entries.size());
        for (Weighted<Variant> entry : entries) {
            Variant variant = entry.value();
            var part = SimpleModelWrapper.bake(baker, variant.modelLocation(), compose(outer, variant.modelState()));
            baked.add(new Weighted<>(new SingleVariant(part), entry.weight()));
        }
        BlockStateModel model = baked.size() == 1 ? baked.getFirst().value() :
                new WeightedVariants(WeightedList.of(baked));
        return BlockStateModelView.of(model);
    }

    /**
     * Rotates a model by its own variant rotation, then by the block state's rotation. UV lock follows the inner
     * variant.
     */
    public static ModelState compose(Variant.SimpleModelState outer, Variant.SimpleModelState inner) {
        OctahedralGroup rotation = toGroup(outer).compose(toGroup(inner));
        BlockModelRotation state = BlockModelRotation.get(rotation);
        return inner.uvLock() ? state.withUvLock() : state;
    }

    public static OctahedralGroup toGroup(Variant.SimpleModelState state) {
        return Quadrant.fromXYZAngles(state.x(), state.y(), state.z());
    }
}
