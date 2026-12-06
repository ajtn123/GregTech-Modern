package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.common.data.GTRecipeSerializers;
import com.gregtechceu.gtceu.core.mixins.ShapedRecipeAccessor;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class StrictShapedRecipe extends ShapedRecipe {

    public static final MapCodec<StrictShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(val -> val.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(val -> val.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(val -> val.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(val -> ((ShapedRecipeAccessor) val).getResult()))
            .apply(instance, StrictShapedRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, StrictShapedRecipe> STREAM_CODEC = StreamCodec
            .composite(
                    Recipe.CommonInfo.STREAM_CODEC, val -> val.commonInfo,
                    CraftingRecipe.CraftingBookInfo.STREAM_CODEC, val -> val.bookInfo,
                    ShapedRecipePattern.STREAM_CODEC, val -> val.pattern,
                    ItemStackTemplate.STREAM_CODEC, val -> ((ShapedRecipeAccessor) val).getResult(),
                    StrictShapedRecipe::new);
    public static final RecipeSerializer<StrictShapedRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    public StrictShapedRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                              ShapedRecipePattern pattern, ItemStackTemplate result) {
        super(commonInfo, bookInfo, pattern, result);
    }

    @Override
    public boolean matches(CraftingInput inv, @NotNull Level level) {
        for (int i = 0; i <= inv.width() - this.getWidth(); ++i) {
            for (int j = 0; j <= inv.height() - this.getHeight(); ++j) {
                if (this.matches(inv, i, j)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if the region of a crafting inventory is match for the recipe.
     */
    private boolean matches(CraftingInput craftingInventory, int width, int height) {
        for (int i = 0; i < craftingInventory.width(); ++i) {
            for (int j = 0; j < craftingInventory.height(); ++j) {
                int k = i - width;
                int l = j - height;
                Optional<Ingredient> ingredient = Optional.empty();
                if (k >= 0 && l >= 0 && k < this.getWidth() && l < this.getHeight()) {
                    ingredient = this.pattern.ingredients().get(k + l * this.getWidth());
                }
                var stack = craftingInventory.getItem(i + j * craftingInventory.width());
                if (Ingredient.testOptionalIngredient(ingredient, stack)) continue;
                return false;
            }
        }
        return true;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public @NotNull RecipeSerializer<ShapedRecipe> getSerializer() {
        // ShapedRecipe pins the serializer's type argument; the codec still receives this subclass
        return (RecipeSerializer) GTRecipeSerializers.CRAFTING_SHAPED_STRICT.get();
    }
}
