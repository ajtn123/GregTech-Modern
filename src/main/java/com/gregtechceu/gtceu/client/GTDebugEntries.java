package com.gregtechceu.gtceu.client;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.client.particle.GTParticleManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * GT's lines on the debug screen. Since 1.21.9 the debug screen is built from entries that players can toggle.
 */
public final class GTDebugEntries {

    /** The state of the machine the camera looks at. */
    public static final Identifier MACHINE = GTCEu.id("looking_at_machine");
    /** GT's particle counts. */
    public static final Identifier PARTICLES = GTCEu.id("particles");

    private GTDebugEntries() {}

    public static void register(RegisterDebugEntriesEvent event) {
        event.register(MACHINE, new MachineEntry());
        event.register(PARTICLES, new ParticleEntry());
        event.includeInProfile(MACHINE, DebugScreenProfile.DEFAULT, DebugScreenEntryStatus.IN_OVERLAY);
    }

    private static final class MachineEntry implements DebugScreenEntry {

        @Override
        public void display(DebugScreenDisplayer displayer, @Nullable Level serverOrClientLevel,
                            @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
            Minecraft mc = Minecraft.getInstance();
            Entity cameraEntity = mc.getCameraEntity();
            if (cameraEntity == null || mc.level == null) return;

            BlockHitResult hit = ToolHelper.entityPickBlock(cameraEntity, 20.0, 0, false);
            if (hit.getType() == HitResult.Type.MISS) return;
            if (!(mc.level.getBlockEntity(hit.getBlockPos()) instanceof MetaMachine machine)) return;

            List<String> lines = new ArrayList<>();
            machine.addDebugOverlayText(lines::add);
            if (!lines.isEmpty()) {
                displayer.addToGroup(MACHINE, lines);
            }
        }
    }

    private static final class ParticleEntry implements DebugScreenEntry {

        @Override
        public void display(DebugScreenDisplayer displayer, @Nullable Level serverOrClientLevel,
                            @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
            displayer.addLine(GTParticleManager.INSTANCE.getDebugText());
        }

        @Override
        public boolean isAllowed(boolean reducedDebugInfo) {
            return true;
        }
    }
}
