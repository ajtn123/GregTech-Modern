package com.gregtechceu.gtceu.client.model.pipe;

import com.gregtechceu.gtceu.api.blockentity.PipeBlockEntity;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.pipenet.IPipeNode;
import com.gregtechceu.gtceu.api.pipenet.Node;
import com.gregtechceu.gtceu.client.model.BaseBakedModel;
import com.gregtechceu.gtceu.client.model.GTBakedModel;
import com.gregtechceu.gtceu.client.model.GTModelProperties;
import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.gregtechceu.gtceu.client.renderer.cover.ICoverableRenderer;
import com.gregtechceu.gtceu.client.util.RenderUtil;
import com.gregtechceu.gtceu.client.util.quad.transformers.GTQuadTransformers;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class BakedPipeModel extends BaseBakedModel implements ICoverableRenderer,
                            IBlockEntityRendererBakedModel<PipeBlockEntity<?, ?>> {

    public final static int ITEM_CONNECTIONS = 0b001100;

    private final Map<Direction, GTBakedModel> parts;
    private final Map<Direction, GTBakedModel> restrictors;

    public BakedPipeModel(Map<Direction, GTBakedModel> parts, Map<Direction, GTBakedModel> restrictors) {
        this.parts = parts;
        this.restrictors = restrictors;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                    RandomSource rand, ModelData modelData, @Nullable ChunkSectionLayer renderType) {
        List<BakedQuad> quads = new ArrayList<>();

        BlockAndTintGetter level = modelData.get(GTModelProperties.LEVEL);
        BlockPos pos = modelData.get(GTModelProperties.POS);
        Integer connectionMask = modelData.get(GTModelProperties.PIPE_CONNECTION_MASK);
        Integer blockedMask = modelData.get(GTModelProperties.PIPE_BLOCKED_MASK);

        if (state == null) {
            connectionMask = ITEM_CONNECTIONS;
            blockedMask = Node.ALL_CLOSED;
        }
        if (connectionMask == null || connectionMask != Node.ALL_OPENED) {
            GTBakedModel centerModel = parts.get(null);
            quads.addAll(centerModel.getQuads(state, side, rand, modelData, renderType));
            if (connectionMask == null) {
                // return unconnected base model if the model property isn't set
                return quads;
            }
        }
        for (Direction dir : GTUtil.DIRECTIONS) {
            if (PipeBlockEntity.isConnected(connectionMask, dir)) {
                quads.addAll(parts.get(dir).getQuads(state, side, rand, modelData, renderType));
                if (blockedMask != null && PipeBlockEntity.isFaceBlocked(blockedMask, dir)) {
                    quads.addAll(restrictors.get(dir).getQuads(state, side, rand, modelData, renderType));
                }
            }
        }
        if (level == null || pos == null || !(level.getBlockEntity(pos) instanceof IPipeNode<?, ?> pipeNode)) {
            return quads;
        }
        ICoverableRenderer.super.renderCovers(quads, pipeNode.getCoverContainer(), pos, level, side, rand,
                modelData, renderType);

        if (pipeNode.getFrameMaterial() == null) {
            return quads;
        }
        var frameBlockEntry = ChemicalHelper.getBlock(TagPrefix.frameGt, pipeNode.getFrameMaterial());
        if (frameBlockEntry == null) {
            return quads;
        }
        BlockState frameState = frameBlockEntry.defaultBlockState();
        GTBakedModel frameModel = RenderUtil.getModelForState(frameState);

        modelData = frameModel.getModelData(level, pos, frameState, modelData);

        List<BakedQuad> frameQuads = new ArrayList<>();
        if (side == null || pipeNode.getCoverContainer().getCoverAtSide(side) == null) {
            frameQuads.addAll(frameModel.getQuads(frameState, side, rand, modelData, renderType));
        }

        if (side == null) {
            for (Direction face : GTUtil.DIRECTIONS) {
                if (pipeNode.getCoverContainer().getCoverAtSide(face) != null) {
                    continue;
                }
                frameQuads.addAll(frameModel.getQuads(frameState, face, rand, modelData, renderType));
            }
        }

        // bake all the quads' tint colors into the vertices, as the pipe block's own tint doesn't apply to frames
        for (BakedQuad frameQuad : frameQuads) {
            if (frameQuad.materialInfo().isTinted()) {
                int color = RenderUtil.getTintColor(frameState, level, pos, frameQuad.materialInfo().tintIndex());
                frameQuad = GTQuadTransformers.setColor(frameQuad, color, true);
            }
            quads.add(frameQuad);
        }
        return quads;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        modelData = modelData.derive()
                .with(GTModelProperties.LEVEL, level)
                .with(GTModelProperties.POS, pos)
                .build();

        var builder = modelData.derive();

        if (level.getBlockEntity(pos) instanceof IPipeNode<?, ?> pipeNode) {
            Map<Direction, ModelData> coverModelData = new EnumMap<>(Direction.class);
            for (Direction side : GTUtil.DIRECTIONS) {
                CoverBehavior coverBehavior = pipeNode.getCoverContainer().getCoverAtSide(side);
                if (coverBehavior == null) continue;

                // it won't ever be null on the client
                // noinspection DataFlowIssue
                ModelData data = coverBehavior.getCoverRenderer().get()
                        .getModelData(coverBehavior, pos, level, modelData);

                coverModelData.put(side, data);
            }
            builder.with(GTModelProperties.COVER_MODEL_DATA, coverModelData);
        }

        return builder.build();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return parts.get(null).getParticleIcon();
    }

    @Override
    public @Nullable BlockEntityType<? extends PipeBlockEntity<?, ?>> getBlockEntityType() {
        return null;
    }

    @Override
    public void render(PipeBlockEntity<?, ?> blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {}
}
