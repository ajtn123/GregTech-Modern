package com.gregtechceu.gtceu.api.recipe.lookup.ingredient.item;

import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.experimental.ExtensionMethod;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@ExtensionMethod(SizedIngredientExtensions.class)
public class ItemDataComponentMapIngredient extends ItemStackMapIngredient {

    protected final DataComponentIngredient componentIngredient;
    private final boolean exhaustive;

    public ItemDataComponentMapIngredient(ItemStack s, DataComponentIngredient ingredient, Ingredient vanilla) {
        super(s, vanilla);
        this.componentIngredient = ingredient;
        this.exhaustive = ingredient.componentsExhaustive();
    }

    // A live stack is a lookup key, not a second recipe. Keep strict and partial branches
    // separate, and let the recipe's own predicate decide which components are relevant.
    private ItemDataComponentMapIngredient(ItemStack stack, boolean exhaustive) {
        super(stack);
        this.componentIngredient = null;
        this.exhaustive = exhaustive;
    }

    @NotNull
    public static List<AbstractMapIngredient> from(@NotNull DataComponentIngredient ingredient) {
        Ingredient vanilla = ingredient.toVanilla();
        ObjectArrayList<AbstractMapIngredient> list = new ObjectArrayList<>();
        for (ItemStack s : vanilla.getItems()) {
            list.add(new ItemDataComponentMapIngredient(s, ingredient, vanilla));
        }
        return list;
    }

    @NotNull
    public static List<AbstractMapIngredient> from(@NotNull ItemStack stack) {
        return List.of(new ItemDataComponentMapIngredient(stack, true),
                new ItemDataComponentMapIngredient(stack, false));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ItemDataComponentMapIngredient other) || exhaustive != other.exhaustive ||
                !ItemStack.isSameItem(stack, other.stack))
            return false;
        if (componentIngredient == null) {
            return other.componentIngredient == null ? ItemStack.isSameItemSameComponents(stack, other.stack) :
                    other.componentIngredient.test(stack);
        }
        if (other.componentIngredient == null) return componentIngredient.test(other.stack);

        // Recipe insertion still compares complete predicates. A partial match must not
        // coalesce two process steps or turn a strict rotor input into a generic one.
        if (componentIngredient == other.componentIngredient) return true;
        if (!componentIngredient.components().equals(other.componentIngredient.components())) return false;
        if (exhaustive) return ItemStack.isSameItemSameComponents(stack, other.stack);
        return componentIngredient.items().allMatch(other.componentIngredient.itemSet()::contains) &&
                other.componentIngredient.items().allMatch(componentIngredient.itemSet()::contains);
    }

    @Override
    public String toString() {
        return "DataComponentItemStackMapIngredient{item=" + BuiltInRegistries.ITEM.getKey(stack.getItem()) + "}";
    }

    @Override
    public boolean isSpecialIngredient() {
        return true;
    }
}
