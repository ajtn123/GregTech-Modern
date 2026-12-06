package com.gregtechceu.gtceu.api.recipe.ingredient;

import com.gregtechceu.gtceu.data.recipe.GTIngredientTypes;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

/**
 * An ingredient that matches nothing. Minecraft 26.1 removed {@code Ingredient.EMPTY} and no longer allows an
 * ingredient without items, but GT recipe contents still use an empty sentinel.
 */
public final class EmptyIngredient implements ICustomIngredient {

    public static final EmptyIngredient INSTANCE = new EmptyIngredient();
    public static final MapCodec<EmptyIngredient> CODEC = MapCodec.unit(INSTANCE);
    public static final Ingredient INGREDIENT = new Ingredient(INSTANCE);

    private EmptyIngredient() {}

    @Override
    public boolean test(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public @NotNull Stream<Holder<Item>> items() {
        return Stream.empty();
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public @NotNull IngredientType<?> getType() {
        return GTIngredientTypes.EMPTY_INGREDIENT.get();
    }

    @Override
    public @NotNull SlotDisplay display() {
        return SlotDisplay.Empty.INSTANCE;
    }

    public static boolean isEmpty(Ingredient ingredient) {
        return ingredient.getCustomIngredient() == INSTANCE;
    }
}
