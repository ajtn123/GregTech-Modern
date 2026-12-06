package com.gregtechceu.gtceu.core.mixins;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PrimedTnt.class)
public interface PrimedTntAccessor {

    // 26.1 keeps the owner as an entity reference
    @Accessor
    void setOwner(@Nullable EntityReference<LivingEntity> owner);
}
