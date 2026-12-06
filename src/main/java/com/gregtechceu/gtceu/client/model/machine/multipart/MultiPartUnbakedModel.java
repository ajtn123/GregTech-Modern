package com.gregtechceu.gtceu.client.model.machine.multipart;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.client.model.machine.MachineRenderState;

import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.level.block.state.StateDefinition;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.ArrayList;
import java.util.List;

public record MultiPartUnbakedModel(List<MultiPartSelector> selectors) {

    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        for (MultiPartSelector selector : selectors) {
            selector.getVariant().resolveDependencies(resolver);
        }
    }

    public MultiPartBakedModel bake(StateDefinition<MachineDefinition, MachineRenderState> definition,
                                    ModelBaker baker, Variant.SimpleModelState state) {
        MultiPartBakedModel.Builder builder = new MultiPartBakedModel.Builder();
        for (MultiPartSelector selector : selectors) {
            builder.add(selector.getPredicate(definition), selector.getVariant().bake(baker, state));
        }
        return builder.build();
    }

    public static MultiPartUnbakedModel deserialize(JsonArray elements) {
        List<MultiPartSelector> list = new ArrayList<>();
        for (JsonElement e : elements) {
            list.add(MultiPartSelector.fromJson(e));
        }
        return new MultiPartUnbakedModel(list);
    }
}
