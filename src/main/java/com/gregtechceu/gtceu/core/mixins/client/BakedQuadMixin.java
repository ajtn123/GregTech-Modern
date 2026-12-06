package com.gregtechceu.gtceu.core.mixins.client;

import com.gregtechceu.gtceu.client.model.FaceLayer;
import com.gregtechceu.gtceu.core.util.extensions.BakedQuadExt;

import net.minecraft.client.resources.model.geometry.BakedQuad;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;


@Mixin(BakedQuad.class)
public class BakedQuadMixin implements BakedQuadExt {

    @Unique
    private String gtceu$textureKey = null;
    @Unique
    private FaceLayer gtceu$faceLayer = FaceLayer.UNCLASSIFIED;

    @Override
    public BakedQuad gtceu$setTextureKey(@Nullable String key) {
        this.gtceu$textureKey = key;
        return (BakedQuad) (Object) this;
    }

    @Override
    public String gtceu$getTextureKey() {
        return gtceu$textureKey;
    }

    @Override
    public BakedQuad gtceu$setFaceLayer(FaceLayer layer) {
        this.gtceu$faceLayer = layer;
        return (BakedQuad) (Object) this;
    }

    @Override
    public FaceLayer gtceu$getFaceLayer() {
        return gtceu$faceLayer;
    }
}
