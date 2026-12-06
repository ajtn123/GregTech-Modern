package com.gregtechceu.gtceu.api.recipe.ingredient;

import com.gregtechceu.gtceu.data.recipe.GTIngredientTypes;
import com.gregtechceu.gtceu.utils.TagUtil;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Matches items whose components contain the given ones, or (when strict) whose components are exactly the given
 * ones. Unlike NeoForge's {@code DataComponentIngredient}, the item set is only read when the ingredient is tested,
 * so it can be built from a tag that is not loaded yet.
 */
public class ExDataComponentIngredient implements ICustomIngredient {

    // spotless:off
    public static final MapCodec<ExDataComponentIngredient> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            HolderSetCodec.create(Registries.ITEM, BuiltInRegistries.ITEM.holderByNameCodec(), false).fieldOf("items").forGetter(ExDataComponentIngredient::itemSet),
            DataComponentExactPredicate.CODEC.fieldOf("components").forGetter(ExDataComponentIngredient::components),
            Codec.BOOL.optionalFieldOf("strict", false).forGetter(ExDataComponentIngredient::isStrict)
    ).apply(builder, ExDataComponentIngredient::new));
    // spotless:on

    private final HolderSet<Item> items;
    private final DataComponentExactPredicate components;
    private final boolean strict;
    private final @NotNull List<ItemStack> stacks = new ArrayList<>();

    public ExDataComponentIngredient(HolderSet<Item> items, DataComponentExactPredicate components, boolean strict) {
        this.items = items;
        this.components = components;
        this.strict = strict;
        items.addInvalidationListener(this.stacks::clear);
    }

    private List<ItemStack> regenerateStacksIfEmpty() {
        if (this.stacks.isEmpty()) {
            this.items.stream()
                    .map(i -> new ItemStack(i, 1, components.asPatch()))
                    .forEach(this.stacks::add);
        }
        return this.stacks;
    }

    @Override
    public boolean test(@NotNull ItemStack stack) {
        if (this.strict) {
            for (ItemStack stack2 : this.regenerateStacksIfEmpty()) {
                if (ItemStack.isSameItemSameComponents(stack, stack2)) return true;
            }
            return false;
        } else {
            return this.items.contains(stack.typeHolder()) && this.components.test(stack);
        }
    }

    @Override
    public @NotNull Stream<Holder<Item>> items() {
        return this.items.stream();
    }

    @Override
    public @NotNull SlotDisplay display() {
        return new SlotDisplay.Composite(this.items.stream()
                .<SlotDisplay>map(item -> new SlotDisplay.ItemStackSlotDisplay(
                        new ItemStackTemplate(item, 1, components.asPatch())))
                .toList());
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull IngredientType<?> getType() {
        return GTIngredientTypes.DATA_COMPONENT_INGREDIENT.get();
    }

    public HolderSet<Item> itemSet() {
        return items;
    }

    public DataComponentExactPredicate components() {
        return components;
    }

    public boolean isStrict() {
        return strict;
    }

    @Override
    public int hashCode() {
        return Objects.hash(items, components, strict);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ExDataComponentIngredient other)) return false;
        return other.items.equals(this.items) && other.components.equals(this.components) &&
                other.strict == this.strict;
    }

    /**
     * Creates a new ingredient matching any item from the list, containing the given components
     */
    public static @NotNull Ingredient of(boolean strict, DataComponentMap map, HolderSet<Item> items) {
        return of(strict, DataComponentExactPredicate.allOf(map), items);
    }

    /**
     * Creates a new ingredient matching any item in the tag, containing the given components
     */
    public static @NotNull Ingredient of(boolean strict, DataComponentExactPredicate predicate, TagKey<Item> tag) {
        return of(strict, predicate, TagUtil.holderSet(BuiltInRegistries.ITEM, tag));
    }

    /**
     * Creates a new ingredient matching any item from the list, containing the given components
     */
    public static @NotNull Ingredient of(boolean strict, DataComponentExactPredicate predicate,
                                         HolderSet<Item> items) {
        return new ExDataComponentIngredient(items, predicate, strict).toVanilla();
    }
}
