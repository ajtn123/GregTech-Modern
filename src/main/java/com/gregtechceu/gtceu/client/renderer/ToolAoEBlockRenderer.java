package com.gregtechceu.gtceu.client.renderer;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.MaterialBlock;
import com.gregtechceu.gtceu.api.block.MaterialPipeBlock;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.item.datacomponents.AoESymmetrical;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.feature.ITieredMachine;
import com.gregtechceu.gtceu.api.machine.steam.SteamMachine;
import com.gregtechceu.gtceu.api.pipenet.IPipeNode;
import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows the blocks an area-of-effect tool mines: their breaking progress and their outlines. It also colors the
 * outlines of material blocks, tiered machines and pipes, when the client config asks for it.
 */
@EventBusSubscriber(modid = GTCEu.MOD_ID, value = Dist.CLIENT)
public final class ToolAoEBlockRenderer {

    private static final int DEFAULT_OUTLINE_COLOR = ARGB.black(102);
    private static final float COLORED_OUTLINE_ALPHA = 0.4F;

    private ToolAoEBlockRenderer() {}

    /**
     * Gives the other blocks the tool mines the breaking progress of the block being mined.
     */
    @SubscribeEvent
    public static void extractBreakingProgress(ExtractLevelRenderStateEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = event.getLevel();
        if (!(mc.hitResult instanceof BlockHitResult hitResult)) return;
        List<BlockPos> positions = getAoEBlocks(mc.player, level, hitResult);
        if (positions == null) return;

        List<BlockBreakingRenderState> breaking = event.getRenderState().blockBreakingRenderStates;
        BlockPos hitPos = hitResult.getBlockPos();
        BlockBreakingRenderState hitBreaking = null;
        for (BlockBreakingRenderState state : breaking) {
            if (state.blockPos().equals(hitPos)) {
                hitBreaking = state;
                break;
            }
        }
        if (hitBreaking == null) return;

        for (BlockPos pos : positions) {
            if (pos.equals(hitPos)) continue;
            breaking.add(new BlockBreakingRenderState(pos, level.getBlockState(pos), hitBreaking.progress()));
        }
    }

    @SubscribeEvent
    public static void extractOutline(ExtractBlockOutlineRenderStateEvent event) {
        ClientLevel level = event.getLevel();
        BlockHitResult hitResult = event.getHitResult();
        CollisionContext collisionContext = event.getCollisionContext();

        event.addCustomRenderer((renderState, bufferSource, poseStack, translucentPass, levelRenderState) -> {
            if (renderState.isTranslucent() != translucentPass || renderState.highContrast()) return false;

            List<BlockPos> positions = getAoEBlocks(Minecraft.getInstance().player, level, hitResult);
            if (positions == null) {
                // a single block: replace vanilla's outline only to color it
                int color = getOutlineColor(level, renderState.pos(), level.getBlockState(renderState.pos()));
                if (color == DEFAULT_OUTLINE_COLOR) return false;
                positions = List.of(renderState.pos());
            } else {
                // material blocks last, as the old renderer drew them
                positions.sort((first, second) -> Boolean.compare(
                        level.getBlockState(first).getBlock() instanceof MaterialBlock,
                        level.getBlockState(second).getBlock() instanceof MaterialBlock));
            }

            Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
            float lineWidth = Minecraft.getInstance().gameRenderer.getGameRenderState().windowRenderState
                    .appropriateLineWidth;
            VertexConsumer buffer = bufferSource.getBuffer(RenderTypes.lines());
            for (BlockPos pos : positions) {
                BlockState state = level.getBlockState(pos);
                if (state.isAir()) continue;
                VoxelShape shape = pos.equals(renderState.pos()) ? renderState.shape() :
                        state.getShape(level, pos, collisionContext);
                renderOutline(poseStack, buffer, shape, pos, cameraPos, getOutlineColor(level, pos, state),
                        lineWidth);
            }
            bufferSource.endLastBatch();
            return true;
        });
    }

    /**
     * @return the blocks the player's area-of-effect tool would mine at the hit block, or {@code null} if the
     *         player's tool mines one block
     */
    private static @Nullable List<BlockPos> getAoEBlocks(@Nullable LocalPlayer player, ClientLevel level,
                                                         BlockHitResult hitResult) {
        if (player == null || player.isShiftKeyDown()) return null;
        ItemStack mainHandItem = player.getMainHandItem();
        if (!ToolHelper.hasBehaviorsComponent(mainHandItem)) return null;

        AoESymmetrical aoeDefinition = ToolHelper.getAoEDefinition(mainHandItem);
        if (aoeDefinition.isZero()) return null;

        BlockPos hitPos = hitResult.getBlockPos();
        BlockState hitState = level.getBlockState(hitPos);
        if (hitState.isAir() || !level.isInWorldBounds(hitPos) || !mainHandItem.isCorrectToolForDrops(hitState)) {
            return null;
        }

        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND, hitResult);
        return new ArrayList<>(ToolHelper.getHarvestableBlocks(aoeDefinition, context));
    }

    private static void renderOutline(PoseStack poseStack, VertexConsumer buffer, VoxelShape shape, BlockPos pos,
                                      Vec3 cameraPos, int color, float lineWidth) {
        ShapeRenderer.renderShape(poseStack, buffer, shape,
                pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z, color, lineWidth);
    }

    private static int getOutlineColor(ClientLevel level, BlockPos pos, BlockState state) {
        var rendererCfg = ConfigHolder.INSTANCE.client.renderer;
        int rgb;

        MaterialEntry materialEntry = ChemicalHelper.getMaterialEntry(state.getBlock());
        if (rendererCfg.coloredMaterialBlockOutline && materialEntry != null) {
            rgb = materialEntry.material().getMaterialRGB();
        } else if (rendererCfg.coloredTieredMachineOutline) {
            if (level.getBlockEntity(pos) instanceof SteamMachine steam) {
                rgb = steam.isHighPressure() ? GTValues.VC_HP_STEAM : GTValues.VC_LP_STEAM;
            } else if (level.getBlockEntity(pos) instanceof ITieredMachine tiered) {
                rgb = GTValues.VCM[tiered.getTier()];
            } else {
                return DEFAULT_OUTLINE_COLOR;
            }
        } else if (rendererCfg.coloredWireOutline && level.getBlockEntity(pos) instanceof IPipeNode<?, ?> pipe) {
            if (pipe.getFrameMaterial() != null) {
                rgb = pipe.getFrameMaterial().getMaterialRGB();
            } else if (pipe instanceof CableBlockEntity cable) {
                rgb = GTValues.VCM[GTUtil.getTierByVoltage(cable.getNodeData().getVoltage())];
            } else if (state.getBlock() instanceof MaterialPipeBlock<?, ?, ?> materialPipe) {
                rgb = materialPipe.material.getMaterialRGB();
            } else {
                rgb = 0;
            }
        } else {
            return DEFAULT_OUTLINE_COLOR;
        }
        return ARGB.color(ARGB.as8BitChannel(COLORED_OUTLINE_ALPHA), rgb);
    }
}
