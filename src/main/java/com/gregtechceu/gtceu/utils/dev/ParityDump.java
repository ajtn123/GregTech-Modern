package com.gregtechceu.gtceu.utils.dev;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlag;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Writes GregTech's registries, materials, recipes and config as sorted JSON, so that two builds can be compared.
 * Used to check the GTO gameplay port against the GTO edition, which has a matching dump. Runs when the server
 * starts if the {@code gtceu.parityDump} system property names an output directory, then stops the server if
 * {@code gtceu.parityDump.exit} is set. The {@code parityDump} run sets both.
 * <p>
 * Objects are dumped by reflection, so that the output does not depend on API names. Registry objects, ingredients
 * and stacks are written as IDs.
 */
public final class ParityDump {

    public static final String PROPERTY = "gtceu.parityDump";
    private static final int MAX_DEPTH = 8;

    private final IdentityHashMap<Object, Boolean> path = new IdentityHashMap<>();

    private ParityDump() {}

    public static void onServerStarted(MinecraftServer server) {
        String dir = System.getProperty(PROPERTY);
        if (dir == null) return;
        try {
            new ParityDump().write(server, Path.of(dir));
            GTCEu.LOGGER.info("Parity dump written to {}", dir);
        } catch (Exception e) {
            GTCEu.LOGGER.error("Parity dump failed", e);
        }
        // the test world is thrown away; halting the game test server would exit with -1
        if (System.getProperty(PROPERTY + ".exit") != null) Runtime.getRuntime().halt(0);
    }

    private void write(MinecraftServer server, Path dir) throws IOException {
        Files.createDirectories(dir);

        JsonObject registries = new JsonObject();
        registries.add("item", ids(BuiltInRegistries.ITEM));
        registries.add("block", ids(BuiltInRegistries.BLOCK));
        registries.add("fluid", ids(BuiltInRegistries.FLUID));
        registries.add("block_entity_type", ids(BuiltInRegistries.BLOCK_ENTITY_TYPE));
        registries.add("entity_type", ids(BuiltInRegistries.ENTITY_TYPE));
        registries.add("recipe_type", ids(BuiltInRegistries.RECIPE_TYPE));
        save(dir, "registries", registries);

        JsonObject machines = new JsonObject();
        for (MachineDefinition def : GTRegistries.MACHINES) {
            JsonObject m = new JsonObject();
            m.addProperty("tier", def.getTier());
            JsonArray types = new JsonArray();
            for (GTRecipeType type : def.getRecipeTypes()) types.add(id(type));
            m.add("recipe_types", types);
            machines.add(def.getId().toString(), m);
        }
        save(dir, "machines", machines);

        JsonObject covers = new JsonObject();
        GTRegistries.COVERS.keySet().forEach(k -> covers.add(k.toString(), new JsonObject()));
        save(dir, "covers", covers);

        JsonObject materials = new JsonObject();
        for (Material material : GTRegistries.MATERIALS) {
            materials.add(material.getResourceLocation().toString(), fields(material, 0));
        }
        save(dir, "materials", materials);

        JsonObject types = new JsonObject();
        for (var type : BuiltInRegistries.RECIPE_TYPE) {
            if (type instanceof GTRecipeType gt) types.add(id(gt), fields(gt, 0));
        }
        save(dir, "recipe_types", types);

        JsonObject recipes = new JsonObject();
        for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
            if (holder.value() instanceof GTRecipe recipe) {
                recipes.add(holder.id().identifier().toString(), recipe(recipe));
            }
        }
        save(dir, "recipes", recipes);

        save(dir, "config", reflect(ConfigHolder.INSTANCE, 0));
    }

    private JsonObject recipe(GTRecipe recipe) {
        JsonObject r = new JsonObject();
        r.addProperty("type", id(recipe.recipeType));
        r.addProperty("duration", recipe.duration);
        r.add("inputs", contents(recipe.inputs));
        r.add("outputs", contents(recipe.outputs));
        r.add("tick_inputs", contents(recipe.tickInputs));
        r.add("tick_outputs", contents(recipe.tickOutputs));
        r.add("input_chance_logics", reflect(recipe.inputChanceLogics, 0));
        r.add("output_chance_logics", reflect(recipe.outputChanceLogics, 0));
        JsonArray conditions = new JsonArray();
        recipe.conditions.forEach(c -> conditions.add(reflect(c, 0)));
        r.add("conditions", conditions);
        r.addProperty("data", recipe.data.toString());
        return r;
    }

    private JsonObject contents(Map<RecipeCapability<?>, List<Content>> map) {
        JsonObject out = new JsonObject();
        new TreeMap<>(stringKeys(map)).forEach((cap, list) -> {
            JsonArray a = new JsonArray();
            for (Object e : (List<?>) list) {
                Content c = (Content) e;
                JsonObject o = new JsonObject();
                o.add("content", reflect(c.content(), 0));
                if (c.chance() != c.maxChance()) o.addProperty("chance", c.chance() + "/" + c.maxChance());
                a.add(o);
            }
            out.add(cap, a);
        });
        return out;
    }

    private static <T> JsonArray ids(Registry<T> registry) {
        JsonArray a = new JsonArray();
        registry.keySet().stream().filter(k -> k.getNamespace().equals(GTCEu.MOD_ID)).map(Identifier::toString)
                .sorted().forEach(a::add);
        return a;
    }

    /** IDs and display strings for objects that are compared by name, or null for other objects. */
    private String name(Object o) {
        if (o instanceof Identifier id) return id.toString();
        if (o instanceof ResourceKey<?> key) return key.identifier().toString();
        if (o instanceof TagKey<?> tag) return "#" + tag.location();
        if (o instanceof Holder<?> holder) {
            return holder.unwrapKey().map(k -> k.identifier().toString()).orElseGet(() -> String.valueOf(holder));
        }
        if (o instanceof Material material) return "material:" + material.getResourceLocation();
        if (o instanceof GTRecipeType type) return id(type);
        if (o instanceof RecipeCapability<?> cap) return cap.id.toString();
        if (o instanceof MachineDefinition def) return def.getId().toString();
        if (o instanceof GTToolType tool) return "tool:" + tool.name;
        if (o instanceof MaterialFlag flag) return "flag:" + flag;
        if (o instanceof PropertyKey<?> key) return "property:" + key;
        if (o instanceof Component component) return component.getString();
        if (o instanceof ItemStack stack) {
            return stack.isEmpty() ? "empty" : stack.getCount() + "x" + key(stack.getItem()) +
                    (stack.getComponentsPatch().isEmpty() ? "" : stack.getComponentsPatch().toString());
        }
        if (o instanceof FluidStack stack) {
            return stack.isEmpty() ? "empty" : stack.getAmount() + "x" + key(stack.getFluid());
        }
        if (o instanceof SizedIngredient sized) return sized.count() + "x" + ingredient(sized.ingredient());
        if (o instanceof Ingredient ingredient) return ingredient(ingredient);
        if (o instanceof SizedFluidIngredient sized) return sized.amount() + "x" + fluidIngredient(sized.ingredient());
        if (o instanceof FluidIngredient ingredient) return fluidIngredient(ingredient);
        String key = key(o);
        return key;
    }

    private String ingredient(Ingredient ingredient) {
        if (ingredient.isCustom()) return reflect(ingredient.getCustomIngredient(), 0).toString();
        return holderSet(ingredient.getValues());
    }

    private String fluidIngredient(FluidIngredient ingredient) {
        return ingredient.fluids().stream().map(h -> name((Object) h)).sorted().toList().toString();
    }

    private String holderSet(HolderSet<?> set) {
        return set.unwrapKey().map(t -> "#" + t.location())
                .orElseGet(() -> set.stream().map(h -> name((Object) h)).sorted().toList().toString());
    }

    /** The registry ID of a registered game object, or null. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static String key(Object o) {
        for (Registry<?> registry : List.of(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK,
                BuiltInRegistries.FLUID, BuiltInRegistries.ENTITY_TYPE, BuiltInRegistries.MOB_EFFECT,
                BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, BuiltInRegistries.SOUND_EVENT)) {
            Identifier id = ((Registry) registry).getKey(o);
            if (id != null && ((Registry) registry).containsKey(id) && ((Registry) registry).getValue(id) == o) {
                return id.toString();
            }
        }
        return null;
    }

    private static String id(GTRecipeType type) {
        return type.id.toString();
    }

    private JsonElement reflect(Object o, int depth) {
        if (o == null) return JsonNull.INSTANCE;
        if (o instanceof Boolean b) return new JsonPrimitive(b);
        if (o instanceof Number n) return new JsonPrimitive(n);
        if (o instanceof CharSequence || o instanceof Character) return new JsonPrimitive(o.toString());
        if (o instanceof Enum<?> e) return new JsonPrimitive(e.name());
        if (o instanceof Class<?> c) return new JsonPrimitive(c.getSimpleName());
        String name = name(o);
        if (name != null) return new JsonPrimitive(name);
        if (o instanceof HolderSet<?> set) {
            if (set.unwrapKey().isPresent()) return new JsonPrimitive("#" + set.unwrapKey().get().location());
            JsonArray a = new JsonArray();
            set.forEach(h -> a.add(name(h)));
            return a;
        }
        if (o instanceof Supplier<?> supplier && depth <= MAX_DEPTH) {
            try {
                return reflect(supplier.get(), depth + 1);
            } catch (Exception e) {
                return new JsonPrimitive("<supplier " + e.getClass().getSimpleName() + ">");
            }
        }
        if (o instanceof Function<?, ?> || o instanceof Runnable || o.getClass().isSynthetic() ||
                o.getClass().getName().contains("$$Lambda")) {
            return new JsonPrimitive("<function>");
        }
        if (depth > MAX_DEPTH || path.containsKey(o)) return new JsonPrimitive("<" + o.getClass().getSimpleName() + ">");
        path.put(o, true);
        try {
            if (o instanceof Map<?, ?> map) {
                JsonObject out = new JsonObject();
                new TreeMap<>(stringKeys(map)).forEach((k, v) -> out.add(k, reflect(v, depth + 1)));
                return out;
            }
            if (o instanceof Collection<?> || o.getClass().isArray()) {
                List<JsonElement> items = new ArrayList<>();
                Iterable<?> it = o instanceof Collection<?> c ? c : arrayList(o);
                for (Object e : it) items.add(reflect(e, depth + 1));
                if (o instanceof Set<?>) items.sort((a, b) -> a.toString().compareTo(b.toString()));
                JsonArray a = new JsonArray();
                items.forEach(a::add);
                return a;
            }
            return fields(o, depth);
        } finally {
            path.remove(o);
        }
    }

    /** An object's fields, including those of objects that are otherwise written by name. */
    private JsonObject fields(Object o, int depth) {
        path.put(o, true);
        try {
            JsonObject out = new JsonObject();
            out.addProperty("$class", o.getClass().getSimpleName());
            for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                if (c.getName().startsWith("java.") || c.getName().startsWith("net.minecraft.")) break;
                for (Field f : c.getDeclaredFields()) {
                    int mod = f.getModifiers();
                    if (Modifier.isStatic(mod) || Modifier.isTransient(mod) || f.isSynthetic() ||
                            f.getName().equals("hashCode") || f.getName().equals("hash")) {
                        continue;
                    }
                    try {
                        f.setAccessible(true);
                        out.add(f.getName(), reflect(f.get(o), depth + 1));
                    } catch (Exception e) {
                        out.addProperty(f.getName(), "<" + e.getClass().getSimpleName() + ">");
                    }
                }
            }
            return out;
        } finally {
            path.remove(o);
        }
    }

    private Map<String, Object> stringKeys(Map<?, ?> map) {
        Map<String, Object> out = new TreeMap<>();
        map.forEach((k, v) -> {
            String key = name(k);
            out.put(key != null ? key : String.valueOf(k), v);
        });
        return out;
    }

    private static List<Object> arrayList(Object array) {
        int n = java.lang.reflect.Array.getLength(array);
        List<Object> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) list.add(java.lang.reflect.Array.get(array, i));
        return list;
    }

    private static void save(Path dir, String name, JsonElement json) throws IOException {
        Files.writeString(dir.resolve(name + ".json"),
                new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().serializeNulls().create().toJson(json));
    }
}
