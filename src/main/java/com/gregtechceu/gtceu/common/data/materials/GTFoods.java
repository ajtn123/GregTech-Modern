package com.gregtechceu.gtceu.common.data.materials;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/**
 * GT foods. Since Minecraft 1.21.2 a food is two components: {@link FoodProperties} for nutrition and a
 * {@link Consumable} for the eating time, sound, animation and effects. Apply both with
 * {@code Item.Properties#food(FoodProperties, Consumable)}.
 */
public class GTFoods {

    public static final FoodProperties CHOCOLATE = new FoodProperties.Builder()
            .alwaysEdible().nutrition(4).saturationModifier(0.3F).build();
    public static final Consumable CHOCOLATE_CONSUMABLE = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1), 0.1F))
            .build();

    public static final FoodProperties DRINK = new FoodProperties.Builder()
            .alwaysEdible().nutrition(4).saturationModifier(0.3F).build();
    public static final Consumable DRINK_CONSUMABLE = Consumables.defaultDrink()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 800, 1), 0.9F))
            .build();

    public static final FoodProperties ANTIDOTE = new FoodProperties.Builder()
            .alwaysEdible().build();
    /** Fast to eat, like the 1.21.1 {@code FoodProperties.Builder#fast()}. */
    public static final Consumable ANTIDOTE_CONSUMABLE = Consumables.defaultFood().consumeSeconds(0.8F).build();

    public static void init() {}
}
