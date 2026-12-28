package com.gregtechceu.gtceu.api.recipe.lookup;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@ApiStatus.Internal
final class Branch {

    // Keys on this have *(should)* have unique hashcodes.
    private Map<AbstractMapIngredient, Either<GTRecipe, Branch>> nodes;
    // Keys on this have collisions, and must be differentiated by equality.
    private Map<AbstractMapIngredient, Either<GTRecipe, Branch>> specialNodes;
    // Allocated only for a shared input path in a type which explicitly supports alternatives.
    private @Nullable List<GTRecipe> terminals;

    void addTerminal(GTRecipe recipe) {
        if (terminals == null) terminals = new ArrayList<>(2);
        if (!terminals.contains(recipe)) terminals.add(recipe);
    }

    @Nullable List<GTRecipe> terminals() {
        return terminals;
    }

    public Stream<GTRecipe> getRecipes(boolean filterHidden) {
        Stream<GTRecipe> stream = null;
        if (nodes != null) {
            stream = nodes.values().stream()
                    .flatMap(either -> either.map(Stream::of, right -> right.getRecipes(filterHidden)));
        }
        if (specialNodes != null) {
            if (stream == null) {
                stream = specialNodes.values().stream()
                        .flatMap(either -> either.map(Stream::of, right -> right.getRecipes(filterHidden)));
            } else {
                stream = Stream.concat(stream, specialNodes.values().stream()
                        .flatMap(either -> either.map(Stream::of, right -> right.getRecipes(filterHidden))));
            }
        }
        if (terminals != null) {
            stream = stream == null ? terminals.stream() : Stream.concat(terminals.stream(), stream);
        }
        if (stream == null) {
            return Stream.empty();
        }
        if (filterHidden) {
            // stream = stream.filter(t -> !t.isHidden());
        }
        return stream;
    }

    public boolean isEmptyBranch() {
        return terminals == null && !hasChildren();
    }

    boolean hasChildren() {
        return (nodes != null && !nodes.isEmpty()) || (specialNodes != null && !specialNodes.isEmpty());
    }

    @NotNull
    public Map<AbstractMapIngredient, Either<GTRecipe, Branch>> getNodes() {
        if (nodes == null) {
            nodes = new Object2ObjectOpenHashMap<>(2);
        }
        return nodes;
    }

    @NotNull
    public Map<AbstractMapIngredient, Either<GTRecipe, Branch>> getSpecialNodes() {
        if (specialNodes == null) {
            specialNodes = new Object2ObjectOpenHashMap<>(2);
        }
        return specialNodes;
    }

    /**
     * Removes all nodes in the branch
     */
    public void clear() {
        this.terminals = null;
        this.specialNodes = null;
        this.nodes = null;
    }
}
