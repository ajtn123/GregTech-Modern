package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.api.recipe.ingredient.FluidContainerIngredient;
import com.gregtechceu.gtceu.common.data.GTRecipeSerializers;
import com.gregtechceu.gtceu.core.mixins.ShapedRecipeAccessor;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

@NotNullByDefault
public class ShapedFluidContainerRecipe extends ShapedRecipe {

    public static final MapCodec<ShapedFluidContainerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    Recipe.CommonInfo.MAP_CODEC.forGetter(val -> val.commonInfo),
                    CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(val -> val.bookInfo),
                    ShapedRecipePattern.MAP_CODEC.forGetter(val -> val.pattern),
                    ItemStackTemplate.CODEC.fieldOf("result")
                            .forGetter(val -> ((ShapedRecipeAccessor) val).getResult()))
            .apply(instance, ShapedFluidContainerRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapedFluidContainerRecipe> STREAM_CODEC = StreamCodec
            .composite(
                    Recipe.CommonInfo.STREAM_CODEC, val -> val.commonInfo,
                    CraftingRecipe.CraftingBookInfo.STREAM_CODEC, val -> val.bookInfo,
                    ShapedRecipePattern.STREAM_CODEC, val -> val.pattern,
                    ItemStackTemplate.STREAM_CODEC, val -> ((ShapedRecipeAccessor) val).getResult(),
                    ShapedFluidContainerRecipe::new);
    public static final RecipeSerializer<ShapedFluidContainerRecipe> SERIALIZER = new RecipeSerializer<>(CODEC,
            STREAM_CODEC);

    public ShapedFluidContainerRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                      ShapedRecipePattern pattern, ItemStackTemplate result) {
        super(commonInfo, bookInfo, pattern, result);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        NonNullList<ItemStack> items = NonNullList.withSize(inv.size(), ItemStack.EMPTY);

        // figure out all the fluid container ingredients' remainders.
        int replacedSlot = -1;
        OUTER_LOOP:
        for (int x = 0; x <= inv.width() - this.getWidth(); ++x) {
            for (int y = 0; y <= inv.height() - this.getHeight(); ++y) {
                var stack = this.findFluidReplacement(inv, x, y, false);
                if (stack != null) {
                    replacedSlot = stack.firstInt();
                    items.set(replacedSlot, stack.second());
                    break OUTER_LOOP;
                }

                stack = this.findFluidReplacement(inv, x, y, true);
                if (stack != null) {
                    replacedSlot = stack.firstInt();
                    items.set(replacedSlot, stack.second());
                    break OUTER_LOOP;
                }
            }
        }

        for (int i = 0; i < items.size(); ++i) {
            if (i == replacedSlot) {
                continue;
            }
            ItemStackTemplate remainder = inv.getItem(i).getCraftingRemainder();
            if (remainder != null) {
                items.set(i, remainder.create());
            }
        }

        return items;
    }

    /**
     * Checks if the region of a crafting inventory is match for the recipe.
     */
    @Nullable
    private IntObjectPair<ItemStack> findFluidReplacement(CraftingInput inv, int width, int height, boolean mirrored) {
        for (int x = 0; x < inv.width(); ++x) {
            for (int y = 0; y < inv.height(); ++y) {
                int offsetX = x - width;
                int offsetY = y - height;
                Optional<Ingredient> ingredient = Optional.empty();
                if (offsetX >= 0 && offsetY >= 0 && offsetX < this.getWidth() && offsetY < this.getHeight()) {
                    if (mirrored) {
                        ingredient = this.pattern.ingredients()
                                .get(this.getWidth() - offsetX - 1 + offsetY * this.getWidth());
                    } else {
                        ingredient = this.pattern.ingredients().get(offsetX + offsetY * this.getWidth());
                    }
                }

                if (ingredient.isPresent() &&
                        ingredient.get().getCustomIngredient() instanceof FluidContainerIngredient fluidContainerIngredient) {
                    int slot = x + y * inv.width();
                    ItemStack stack = inv.getItem(slot);
                    if (fluidContainerIngredient.test(stack)) {
                        return IntObjectPair.of(slot, fluidContainerIngredient.getExtractedStack(stack));
                    }
                }
            }
        }

        return null;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        // ShapedRecipe pins the serializer's type argument; the codec still receives this subclass
        return (RecipeSerializer) GTRecipeSerializers.CRAFTING_SHAPED_FLUID_CONTAINER.get();
    }
}
