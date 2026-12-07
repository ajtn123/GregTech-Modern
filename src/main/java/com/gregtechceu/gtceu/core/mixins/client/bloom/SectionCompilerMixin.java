package com.gregtechceu.gtceu.core.mixins.client.bloom;

import com.gregtechceu.gtceu.client.bloom.BloomSectionMeshes;

import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.SectionPos;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.VertexSorting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * Copies the block faces with bloom of a section into GT's bloom mesh of the section while vanilla compiles it.
 */
@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin {

    private static final String COMPILE = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;";

    @WrapMethod(method = COMPILE)
    private SectionCompiler.Results gtceu$collectBloom(SectionPos sectionPos, RenderSectionRegion region,
                                                       VertexSorting vertexSorting, SectionBufferBuilderPack builders,
                                                       List<?> additionalRenderers,
                                                       Operation<SectionCompiler.Results> original) {
        BloomSectionMeshes.begin(sectionPos.asLong());
        boolean completed = false;
        try {
            SectionCompiler.Results results = original.call(sectionPos, region, vertexSorting, builders,
                    additionalRenderers);
            completed = true;
            return results;
        } finally {
            BloomSectionMeshes.end(completed);
        }
    }

    // the outputs of the faces of the section's layers and of its leaves forced opaque
    @ModifyVariable(method = COMPILE, at = @At("STORE"), ordinal = 0)
    private BlockQuadOutput gtceu$copyBloomQuads(BlockQuadOutput output) {
        return BloomSectionMeshes.wrap(output);
    }

    @ModifyVariable(method = COMPILE, at = @At("STORE"), ordinal = 1)
    private BlockQuadOutput gtceu$copyOpaqueBloomQuads(BlockQuadOutput output) {
        return BloomSectionMeshes.wrap(output);
    }
}
