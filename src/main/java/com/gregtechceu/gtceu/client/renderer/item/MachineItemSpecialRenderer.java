package com.gregtechceu.gtceu.client.renderer.item;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.model.GTBlockStateModel;
import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.gregtechceu.gtceu.client.renderer.RecordingBufferSource;
import com.gregtechceu.gtceu.client.util.RenderUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Draws the dynamic renders of a machine's item, such as the stored contents of a quantum chest, with the machine
 * model's {@link IBlockEntityRendererBakedModel#renderByItem}. The machine's client item composes it with its model.
 * As in the world, the renders draw in the block's space, 0 to 1 on each axis.
 */
public class MachineItemSpecialRenderer implements SpecialModelRenderer<ItemStack> {

    public static final Identifier ID = GTCEu.id("machine_item");
    private static final MachineItemSpecialRenderer INSTANCE = new MachineItemSpecialRenderer();

    @Override
    public void submit(@Nullable ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                       int overlayCoords, boolean hasFoil, int outlineColor) {
        if (stack == null || !(stack.getItem() instanceof BlockItem blockItem)) return;
        var model = GTBlockStateModel.unwrap(RenderUtil.getBlockStateModel(blockItem.getBlock().defaultBlockState()));
        if (!(model instanceof IBlockEntityRendererBakedModel<?> machineModel)) return;

        RecordingBufferSource buffer = new RecordingBufferSource();
        // 26.1 special renderers are not told the display context
        machineModel.renderByItem(stack, ItemDisplayContext.NONE, poseStack, buffer,
                lightCoords, overlayCoords);
        buffer.submit(collector);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int i = 0; i < 8; i++) {
            output.accept(new Vector3f(i & 1, (i >> 1) & 1, (i >> 2) & 1));
        }
    }

    @Override
    public ItemStack extractArgument(ItemStack stack) {
        return stack;
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack> {

        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(Unbaked::new);

        @Override
        public SpecialModelRenderer<ItemStack> bake(BakingContext context) {
            return INSTANCE;
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
