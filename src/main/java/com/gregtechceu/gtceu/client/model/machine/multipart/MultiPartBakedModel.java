package com.gregtechceu.gtceu.client.model.machine.multipart;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.client.model.GTBakedModel;
import com.gregtechceu.gtceu.client.model.GTModelProperties;
import com.gregtechceu.gtceu.client.model.machine.MachineRenderState;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.strategy.IdentityStrategy;
import net.neoforged.neoforge.model.data.ModelData;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * A machine model built from parts, each rendered when its condition on the {@link MachineRenderState} holds.
 */
public class MultiPartBakedModel implements GTBakedModel {

    private final List<Pair<Predicate<MachineRenderState>, GTBakedModel>> selectors;
    private final Map<MachineRenderState, BitSet> selectorCache = new Object2ObjectOpenCustomHashMap<>(
            IdentityStrategy.IDENTITY);
    private final GTBakedModel defaultModel;

    public MultiPartBakedModel(List<Pair<Predicate<MachineRenderState>, GTBakedModel>> selectors) {
        this.selectors = selectors;
        this.defaultModel = selectors.getFirst().getRight();
    }

    public synchronized BitSet getSelectors(@Nullable MachineRenderState state) {
        BitSet bitset = this.selectorCache.get(state);
        if (bitset == null) {
            bitset = new BitSet();
            for (int i = 0; i < this.selectors.size(); ++i) {
                if (this.selectors.get(i).getLeft().test(state)) {
                    bitset.set(i);
                }
            }
            this.selectorCache.put(state, bitset);
        }
        return bitset;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                    RandomSource rand, ModelData modelData, @Nullable ChunkSectionLayer layer) {
        return defaultModel.getQuads(state, side, rand, modelData, layer);
    }

    public List<BakedQuad> getMachineQuads(MachineDefinition definition, MachineRenderState renderState,
                                           @Nullable BlockState blockState, @Nullable Direction direction,
                                           RandomSource random, ModelData modelData,
                                           @Nullable ChunkSectionLayer layer) {
        if (blockState == null) blockState = definition.defaultBlockState();

        BitSet bitset = getSelectors(renderState);
        List<BakedQuad> quads = new ArrayList<>();
        long k = random.nextLong();
        for (int j = bitset.nextSetBit(0); j >= 0; j = bitset.nextSetBit(j + 1)) {
            var model = this.selectors.get(j).getRight();
            quads.addAll(model.getQuads(blockState, direction, RandomSource.create(k), modelData, layer));
        }
        return quads;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return modelData.derive()
                .with(GTModelProperties.LEVEL, level)
                .with(GTModelProperties.POS, pos)
                .build();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return defaultModel.useAmbientOcclusion();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return defaultModel.getParticleIcon();
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData modelData) {
        BlockAndTintGetter level = modelData.get(GTModelProperties.LEVEL);
        BlockPos pos = modelData.get(GTModelProperties.POS);

        var machine = (level == null || pos == null) ? null : MetaMachine.getMachine(level, pos);
        if (machine != null) return getParticleIcon(machine.getRenderState(), modelData);
        else return this.defaultModel.getParticleIcon(modelData);
    }

    public TextureAtlasSprite getParticleIcon(MachineRenderState renderState, ModelData modelData) {
        int first = getSelectors(renderState).nextSetBit(0);
        return first >= 0 ? this.selectors.get(first).getRight().getParticleIcon(modelData) :
                this.defaultModel.getParticleIcon(modelData);
    }

    public static class Builder {

        private final List<Pair<Predicate<MachineRenderState>, GTBakedModel>> selectors = new ArrayList<>();

        public void add(Predicate<MachineRenderState> predicate, GTBakedModel model) {
            this.selectors.add(Pair.of(predicate, model));
        }

        public MultiPartBakedModel build() {
            return new MultiPartBakedModel(this.selectors);
        }
    }
}
