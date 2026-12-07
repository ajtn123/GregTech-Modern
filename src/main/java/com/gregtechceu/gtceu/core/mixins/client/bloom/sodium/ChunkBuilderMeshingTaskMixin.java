package com.gregtechceu.gtceu.core.mixins.client.bloom.sodium;

import com.gregtechceu.gtceu.client.bloom.BloomSectionMeshes;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildContext;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderTask;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import net.minecraft.core.SectionPos;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Collects the block faces with bloom of a section into GT's bloom mesh of the section while Sodium meshes it; see
 * {@link BlockRendererMixin}.
 */
@Mixin(value = ChunkBuilderMeshingTask.class, remap = false)
public abstract class ChunkBuilderMeshingTaskMixin extends ChunkBuilderTask<ChunkBuildOutput> {

    private ChunkBuilderMeshingTaskMixin(RenderSection section, int time, Vector3dc absoluteCameraPos) {
        super(section, time, absoluteCameraPos);
    }

    @WrapMethod(method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;")
    private ChunkBuildOutput gtceu$collectBloom(ChunkBuildContext buildContext, CancellationToken cancellationToken,
                                                Operation<ChunkBuildOutput> original) {
        BloomSectionMeshes.begin(SectionPos.asLong(this.section.getChunkX(), this.section.getChunkY(),
                this.section.getChunkZ()));
        ChunkBuildOutput output = null;
        try {
            output = original.call(buildContext, cancellationToken);
            return output;
        } finally {
            // a cancelled build returns null
            BloomSectionMeshes.end(output != null);
        }
    }
}
