package com.gregtechceu.gtceu.core.mixins.client;

import com.gregtechceu.gtceu.core.util.extensions.CuboidFaceExt;

import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = FaceBakery.class, priority = 1500)
public class FaceBakeryMixin {

    // the overload that bakes a model face; cuboid geometry bakes all its faces through it
    @ModifyReturnValue(method = "bakeQuad(Lnet/minecraft/client/resources/model/ModelBaker;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Lnet/minecraft/client/resources/model/cuboid/CuboidFace;Lnet/minecraft/client/resources/model/sprite/Material$Baked;Lnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/cuboid/CuboidRotation;ZI)Lnet/minecraft/client/resources/model/geometry/BakedQuad;",
                       at = @At("RETURN"))
    private static BakedQuad gtceu$addQuadTextureKey(BakedQuad quad, ModelBaker modelBaker, Vector3fc from,
                                                     Vector3fc to, CuboidFace face) {
        return quad.gtceu$setTextureKey(face.texture())
                .gtceu$setFaceLayer(((CuboidFaceExt) (Object) face).gtceu$getFaceLayer());
    }
}
