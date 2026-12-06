package com.gregtechceu.gtceu.client.model;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.model.machine.MachineModel;
import com.gregtechceu.gtceu.client.model.machine.UnbakedMachineModel;
import com.gregtechceu.gtceu.client.model.pipe.UnbakedPipeModel;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * The {@code gtceu:model} block state model: a blockstate variant that renders a GT model file (a machine model,
 * {@code "loader": "gtceu:machine"}, or a pipe model, {@code "loader": "gtceu:pipe"}), rotated like a vanilla variant.
 * These models render from their block entity, which vanilla variants cannot do. Any other model is baked as a plain
 * variant.
 *
 * <pre>{@code
 * "facing=north": { "type": "gtceu:model", "model": "gtceu:block/machine/lv_electric_furnace", "y": 180 }
 * }</pre>
 */
public record GTUnbakedBlockStateModel(Identifier model, Variant.SimpleModelState state)
        implements CustomUnbakedBlockStateModel {

    public static final Identifier ID = GTCEu.id("model");
    public static final MapCodec<GTUnbakedBlockStateModel> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Identifier.CODEC.fieldOf("model").forGetter(GTUnbakedBlockStateModel::model),
                    Variant.SimpleModelState.MAP_CODEC.forGetter(GTUnbakedBlockStateModel::state))
            .apply(instance, GTUnbakedBlockStateModel::new));

    @Override
    public MapCodec<GTUnbakedBlockStateModel> codec() {
        return MAP_CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(model);
    }

    @Override
    public BlockStateModel bake(ModelBaker baker) {
        ResolvedModel resolved = baker.getModel(model);
        if (resolved.wrapped() instanceof UnbakedMachineModel machineModel) {
            MachineModel baked = machineModel.bake(baker, resolved, state);
            return new GTBlockStateModel(baked, machineModel.getDefinition().defaultBlockState());
        } else if (resolved.wrapped() instanceof UnbakedPipeModel pipeModel) {
            return new GTBlockStateModel(pipeModel.bake(baker, state), null);
        }
        return new SingleVariant(SimpleModelWrapper.bake(baker, resolved, state.asModelState()));
    }
}
