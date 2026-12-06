package com.gregtechceu.gtceu.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public abstract class BaseBakedModel implements GTBakedModel {

    public BaseBakedModel() {}

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return missingSprite();
    }

    public static TextureAtlasSprite missingSprite() {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS)
                .getSprite(MissingTextureAtlasSprite.getLocation());
    }
}
