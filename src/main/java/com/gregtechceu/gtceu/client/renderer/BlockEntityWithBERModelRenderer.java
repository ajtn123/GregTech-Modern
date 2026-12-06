package com.gregtechceu.gtceu.client.renderer;

import com.gregtechceu.gtceu.client.model.GTBlockStateModel;
import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.gregtechceu.gtceu.client.util.RenderUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

/**
 * Draws block entities whose block model is an {@link IBlockEntityRendererBakedModel}.
 * <p>
 * GT's dynamic renders still draw into a {@code MultiBufferSource}. The block entity is kept in the render state, and
 * {@link #submit} runs the model's renderer against a {@link RecordingBufferSource}, then submits what it drew.
 */
@OnlyIn(Dist.CLIENT)
public class BlockEntityWithBERModelRenderer<T extends BlockEntity>
                                            implements BlockEntityRenderer<T, BlockEntityWithBERModelRenderer.State> {

    public BlockEntityWithBERModelRenderer(BlockEntityRendererProvider.Context context) {}

    public static class State extends BlockEntityRenderState {

        @Nullable
        BlockEntity blockEntity;
        @Nullable
        IBlockEntityRendererBakedModel<?> model;
        float partialTick;
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> @Nullable IBlockEntityRendererBakedModel<T> getModel(T blockEntity) {
        var model = GTBlockStateModel.unwrap(RenderUtil.getBlockStateModel(blockEntity.getBlockState()));
        if (model instanceof IBlockEntityRendererBakedModel<?> berModel &&
                (berModel.getBlockEntityType() == null || berModel.getBlockEntityType() == blockEntity.getType())) {
            return (IBlockEntityRendererBakedModel<T>) berModel;
        }
        return null;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T blockEntity, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.model = getModel(blockEntity);
        state.partialTick = partialTicks;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.model == null || state.blockEntity == null) return;

        RecordingBufferSource buffer = new RecordingBufferSource();
        ((IBlockEntityRendererBakedModel) state.model).render(state.blockEntity, state.partialTick, poseStack,
                buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.submit(collector);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        // the renderer is shared by every GT block entity type, so render the off-screen ones too
        return true;
    }

    @Override
    public boolean shouldRender(T blockEntity, Vec3 cameraPos) {
        var model = getModel(blockEntity);
        return model != null && model.shouldRender(blockEntity, cameraPos);
    }

    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        var model = getModel(blockEntity);
        return model != null ? model.getRenderBoundingBox(blockEntity) :
                BlockEntityRenderer.super.getRenderBoundingBox(blockEntity);
    }
}
