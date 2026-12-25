package com.gregtechceu.gtceu.client.renderer.machine.impl;

import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.client.bloom.*;
import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;
import com.gregtechceu.gtceu.client.renderer.MachineLight;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.gregtechceu.gtceu.client.util.RenderBufferHelper;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import lombok.RequiredArgsConstructor;

import static net.minecraft.util.ARGB.*;

public class FusionRingRender extends DynamicRender<FusionReactorMachine, FusionRingRender> {

    // spotless:off
    public static final MapCodec<FusionRingRender> CODEC = MapCodec.unit(FusionRingRender::new);
    public static final DynamicRenderType<FusionReactorMachine, FusionRingRender> TYPE = new DynamicRenderType<>(FusionRingRender.CODEC);
    // spotless:on

    public static final float FADEOUT = 60;

    public FusionRingRender() {}

    @Override
    public DynamicRenderType<FusionReactorMachine, FusionRingRender> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRender(FusionReactorMachine machine, Vec3 cameraPos) {
        return (machine.recipeLogic.isWorking() || machine.delta > 0) && super.shouldRender(machine, cameraPos);
    }

    @Override
    public void render(FusionReactorMachine machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (!machine.recipeLogic.isWorking() && machine.delta <= 0) {
            return;
        }

        if (machine.getRegisteredBloomTicket().isValid() && !machine.isFormed()) {
            machine.getRegisteredBloomTicket().invalidate();
        }
        if (!machine.getRegisteredBloomTicket().isValid() && BloomShaderManager.isBloomActive()) {
            BloomRenderTicket ticket = BloomHandler.registerBloomRender(FusionBloomEffect.SETUP,
                    new FusionBloomEffect(machine), machine);

            machine.setRegisteredBloomTicket(ticket);
        }

        // Only the main pass advances the fade. Bloom draws the same ring a second time.
        if (machine.recipeLogic.isWorking()) {
            machine.lastColor = machine.getColor();
            machine.delta = FADEOUT;
        } else if (!Minecraft.getInstance().isPaused()) {
            machine.delta = Math.max(0, machine.delta - Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks());
        }
        renderLightRing(machine, partialTick, poseStack, MachineLight.solid(buffer));
    }

    private void renderLightRing(FusionReactorMachine machine, float partialTicks,
                                 PoseStack stack, MachineLight.Strip buffer) {
        if (machine.delta <= 0) return;
        float alpha = machine.delta / FADEOUT;
        // Pulse toward a lighter version of the recipe color without losing its hue.
        float lerpFactor = 0.35F * Math.abs((Math.abs(machine.getOffsetTimer() % 50) + partialTicks) - 25) / 25;
        var front = machine.getFrontFacing();
        var upwards = machine.getUpwardsFacing();
        var flipped = machine.isFlipped();
        var back = RelativeDirection.BACK.getRelativeFacing(front, upwards, flipped);
        var axis = RelativeDirection.UP.getRelativeFacing(front, upwards, flipped).getAxis();
        var r = Mth.lerp(lerpFactor, red(machine.lastColor), 255) / 255f;
        var g = Mth.lerp(lerpFactor, green(machine.lastColor), 255) / 255f;
        var b = Mth.lerp(lerpFactor, blue(machine.lastColor), 255) / 255f;
        RenderBufferHelper.renderRing(stack, buffer,
                back.getStepX() * 7 + 0.5F,
                back.getStepY() * 7 + 0.5F,
                back.getStepZ() * 7 + 0.5F,
                6, 0.2F * alpha, 10, 64,
                r, g, b, alpha, axis);
    }

    @Override
    public boolean shouldRenderOffScreen(FusionReactorMachine machine) {
        return machine.recipeLogic.isWorking() || machine.delta > 0;
    }

    @Override
    public AABB getRenderBoundingBox(FusionReactorMachine machine) {
        return new AABB(machine.getBlockPos()).inflate(getViewDistance() / 2.0D);
    }

    @RequiredArgsConstructor
    private final class FusionBloomEffect implements IBloomEffect {

        private final FusionReactorMachine machine;

        private static final IRenderSetup SETUP = GTRenderTypes::bloomTriangleStrip;

        @Override
        public void renderBloomEffect(PoseStack poseStack, VertexConsumer buffer, EffectRenderContext context) {
            BlockPos pos = machine.getBlockPos();

            poseStack.pushPose();
            poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
            FusionRingRender.this.renderLightRing(machine, context.partialTicks(), poseStack,
                    new MachineLight.Strip(buffer));
            poseStack.popPose();
        }

        @Override
        public boolean shouldRenderBloomEffect(EffectRenderContext context) {
            return FusionRingRender.this.shouldRenderOffScreen(machine) &&
                    context.frustum().isVisible(FusionRingRender.this.getRenderBoundingBox(machine));
        }
    }
}
