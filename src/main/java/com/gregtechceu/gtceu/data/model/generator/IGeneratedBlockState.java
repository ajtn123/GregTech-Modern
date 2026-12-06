package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

import com.google.gson.JsonObject;

/**
 * A blockstate file.
 */
public interface IGeneratedBlockState {

    /**
     * @param location the blockstate's block id, to name the nested models it saves
     */
    JsonObject toJson(ModelSerializer serializer, Identifier location);
}
