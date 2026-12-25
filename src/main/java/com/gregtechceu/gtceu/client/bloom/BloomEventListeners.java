package com.gregtechceu.gtceu.client.bloom;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import lombok.experimental.UtilityClass;

@EventBusSubscriber(modid = GTCEu.MOD_ID, value = Dist.CLIENT)
@UtilityClass
public class BloomEventListeners {

    private static boolean wasActive = false;

    @SubscribeEvent
    public static void afterParticlesRendered(RenderLevelStageEvent.AfterTranslucentParticles event) {
        BloomRenderer.renderBloom(event.getModelViewMatrix());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        // Resolve shader toggles once for the whole tick, before any machine picks a render layer.
        BloomShaderManager.updateAvailability();

        boolean active = BloomShaderManager.isBloomActive();
        if (active != wasActive) {
            wasActive = active;
            BloomSectionMeshes.clear();
            // the faces with bloom are collected while sections compile, so compile them again
            Minecraft minecraft = Minecraft.getInstance();
            if (active && minecraft.level != null) {
                minecraft.levelRenderer.allChanged();
            }
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) return;

        BloomHandler.invalidateLevelData(event.getLevel());
        BloomSectionMeshes.clear();
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        ChunkAccess chunk = event.getChunk();
        LevelAccessor level = chunk.getLevel();
        if (level == null || !level.isClientSide()) return;

        ChunkPos chunkPos = chunk.getPos();
        BloomSectionMeshes.removeChunk(chunkPos.x(), chunkPos.z(), level.getMinSectionY(), level.getMaxSectionY());
    }
}
