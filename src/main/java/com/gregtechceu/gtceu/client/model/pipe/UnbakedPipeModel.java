package com.gregtechceu.gtceu.client.model.pipe;

import com.gregtechceu.gtceu.client.model.GTBakedModel;
import com.gregtechceu.gtceu.client.model.GTUnbakedBlockStateModel;
import com.gregtechceu.gtceu.client.model.machine.variant.MachineVariants;

import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * A pipe model file ({@code "loader": "gtceu:pipe"}). It has no geometry of its own: a {@code gtceu:model} block state
 * model ({@link GTUnbakedBlockStateModel}) refers to it and bakes it into a {@link BakedPipeModel}.
 */
public class UnbakedPipeModel extends AbstractUnbakedModel {

    @Getter
    private final Map<@Nullable Direction, MachineVariants> parts;
    @Getter
    private final Map<Direction, MachineVariants> restrictors;

    public UnbakedPipeModel(StandardModelParameters parameters,
                            Map<@Nullable Direction, MachineVariants> parts,
                            Map<Direction, MachineVariants> restrictors) {
        super(parameters);
        this.parts = parts;
        this.restrictors = restrictors;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
        parts.values().forEach(variants -> variants.resolveDependencies(resolver));
        restrictors.values().forEach(variants -> variants.resolveDependencies(resolver));
    }

    public BakedPipeModel bake(ModelBaker baker, Variant.SimpleModelState state) {
        GTBakedModel missing = GTBakedModel.of(baker.missingBlockModelPart());
        Map<@Nullable Direction, GTBakedModel> bakedParts = new HashMap<>();
        Map<Direction, GTBakedModel> bakedRestrictors = new HashMap<>();
        bakedParts.put(null, missing);
        for (Direction side : Direction.values()) {
            bakedParts.put(side, missing);
            bakedRestrictors.put(side, missing);
        }
        this.parts.forEach((side, variants) -> bakedParts.put(side, variants.bake(baker, state)));
        this.restrictors.forEach((side, variants) -> bakedRestrictors.put(side, variants.bake(baker, state)));
        return new BakedPipeModel(bakedParts, bakedRestrictors);
    }
}
