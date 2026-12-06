package com.gregtechceu.gtceu.api.recipe.lookup.ingredient.item;

import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Collections;

public class ItemTagMapIngredient extends AbstractMapIngredient {

    protected TagKey<Item> tag;

    public ItemTagMapIngredient(TagKey<Item> tag) {
        this.tag = tag;
    }

    @NotNull
    public static List<AbstractMapIngredient> from(Ingredient ingredient) {
        if (ingredient.isCustom()) return Collections.emptyList();
        return ingredient.getValues().unwrapKey()
                .<List<AbstractMapIngredient>>map(tag -> Collections.singletonList(new ItemTagMapIngredient(tag)))
                .orElse(Collections.emptyList());
    }

    @NotNull
    public static List<AbstractMapIngredient> from(ItemStack stack) {
        List<AbstractMapIngredient> ingredients = new ObjectArrayList<>();
        stack.getTags().forEach(tag -> ingredients.add(new ItemTagMapIngredient(tag)));
        return ingredients;
    }

    @Override
    protected int hash() {
        return tag.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            return tag == ((ItemTagMapIngredient) obj).tag;
        }
        return false;
    }

    @Override
    public String toString() {
        return "ItemTagMapIngredient{" + "tag=" + tag.location() + "}";
    }
}
