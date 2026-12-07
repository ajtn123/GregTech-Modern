package com.gregtechceu.gtceu.core.mixins.client.bloom.sodium;

import com.gregtechceu.gtceu.client.bloom.BloomSectionMeshes;
import com.gregtechceu.gtceu.client.util.TextureMetadataHelper;

import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.texture.SpriteFinderCache;
import net.minecraft.util.ARGB;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Copies the block faces with bloom that Sodium meshes into GT's bloom mesh of the section, as GT's bloom "safe mode"
 * did before 26.1.
 */
@Mixin(value = BlockRenderer.class, remap = false)
public abstract class BlockRendererMixin extends AbstractBlockRenderContext {

    @Shadow
    @Final
    private ChunkVertexEncoder.Vertex[] vertices;

    @Inject(method = "bufferQuad", at = @At("TAIL"))
    private void gtceu$copyBloomQuad(MutableQuadViewImpl quad, float[] brightnesses, Material material,
                                     CallbackInfo ci) {
        BloomSectionMeshes.Builder builder = BloomSectionMeshes.current();
        if (builder == null) return;

        // the quad's lights are its own lights merged with the ambient lights, which are left in quadLightData
        int[] ambientLights = this.quadLightData.lm;
        if (!TextureMetadataHelper.hasBloom(quad.sprite(SpriteFinderCache.forBlockAtlas()),
                () -> TextureMetadataHelper.isBrighterThanAmbient(quad::getLight, ambientLights))) {
            return;
        }

        for (ChunkVertexEncoder.Vertex vertex : this.vertices) {
            // Sodium keeps the color as ABGR and the shading apart from it
            int abgr = vertex.color;
            int color = ARGB.color(ARGB.alpha(abgr), ARGB.blue(abgr), ARGB.green(abgr), ARGB.red(abgr));
            color = ARGB.scaleRGB(color, vertex.ao);
            builder.addVertex(vertex.x, vertex.y, vertex.z, color, vertex.u, vertex.v, vertex.light);
        }
    }
}
