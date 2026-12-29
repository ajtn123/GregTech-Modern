package com.gregtechceu.gtceu.api.data.chemical.material;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.ItemMaterialInfo;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialStack;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.data.recipe.misc.RecyclingRecipes;
import com.gregtechceu.gtceu.data.recipe.misc.StoneMachineRecipes;
import com.gregtechceu.gtceu.data.recipe.misc.WoodMachineRecipes;
import com.gregtechceu.gtceu.utils.ItemStackHashStrategy;
import com.gregtechceu.gtceu.utils.memoization.MemoizedBlockSupplier;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

public class ItemMaterialData {

    /** Used for custom material data for items that do not fall into the normal "prefix, material" pair */
    public static final Map<Item, ItemMaterialInfo> ITEM_MATERIAL_INFO = new Object2ObjectOpenHashMap<>();
    private static @Nullable Map<Item, List<MaterialStack>> registeredItemMaterials;
    /** Mapping of an item to a "prefix, material" pair */
    public static final List<Pair<Supplier<? extends Item>, MaterialEntry>> ITEM_MATERIAL_ENTRY = new ArrayList<>();
    public static final Map<Item, MaterialEntry> ITEM_MATERIAL_ENTRY_COLLECTED = new Object2ObjectOpenHashMap<>();
    /** Mapping of a tag to a "prefix, material" pair */
    public static final Map<TagKey<Item>, MaterialEntry> TAG_MATERIAL_ENTRY = new Object2ObjectLinkedOpenHashMap<>();
    /** Mapping of a fluid to a material */
    public static final Map<Fluid, Material> FLUID_MATERIAL = new Object2ObjectOpenHashMap<>();
    /** Mapping of all items that represent a "prefix, material" pair */
    public static final Map<MaterialEntry, List<Supplier<? extends Item>>> MATERIAL_ENTRY_ITEM_MAP = new Object2ObjectOpenHashMap<>();
    public static final Map<MaterialEntry, List<Supplier<? extends Block>>> MATERIAL_ENTRY_BLOCK_MAP = new Object2ObjectOpenHashMap<>();
    /** Mapping of stone type blockState to "prefix, material" */
    public static final Map<Supplier<BlockState>, TagPrefix> ORES_INVERSE = new Object2ReferenceOpenHashMap<>();

    public static final Map<ItemStack, List<ItemStack>> UNRESOLVED_ITEM_MATERIAL_INFO = new Object2ObjectOpenCustomHashMap<>(
            ItemStackHashStrategy.comparingAllButCount());

    public static void registerMaterialInfo(ItemLike item, ItemMaterialInfo materialInfo) {
        ITEM_MATERIAL_INFO.put(item.asItem(), materialInfo);
    }

    public static @Nullable ItemMaterialInfo getMaterialInfo(ItemLike item) {
        return ITEM_MATERIAL_INFO.get(item.asItem());
    }

    public static void clearMaterialInfo(ItemLike item) {
        ITEM_MATERIAL_INFO.remove(item.asItem());
    }

    /**
     * Register Material Entry for an item
     *
     * @param supplier      a supplier to the item
     * @param materialEntry the entry to register
     */
    public static void registerMaterialEntry(Supplier<? extends ItemLike> supplier,
                                             MaterialEntry materialEntry) {
        registerItemEntry(supplier, materialEntry);
        ITEM_MATERIAL_ENTRY.add(Pair.of(() -> supplier.get().asItem(), materialEntry));
        var blockSupplier = convertToBlock(supplier);
        if (blockSupplier != null) {
            registerBlockEntry(blockSupplier, materialEntry);
        }
    }

    /**
     * @see #registerMaterialEntry(Supplier, MaterialEntry)
     */
    public static void registerMaterialEntries(Collection<Supplier<? extends ItemLike>> items,
                                               TagPrefix tagPrefix, Material material) {
        if (!items.isEmpty()) {
            MaterialEntry entry = new MaterialEntry(tagPrefix, material);
            for (var supplier : items) {
                registerMaterialEntry(supplier, entry);
            }
        }
    }

    /**
     * @see #registerMaterialEntry(Supplier, MaterialEntry)
     */
    public static void registerMaterialEntry(Supplier<? extends ItemLike> item,
                                             TagPrefix tagPrefix, Material material) {
        registerMaterialEntry(item, new MaterialEntry(tagPrefix, material));
    }

    /**
     * @see #registerMaterialEntry(Supplier, MaterialEntry)
     */
    public static void registerMaterialEntry(ItemLike item,
                                             TagPrefix tagPrefix, Material material) {
        registerMaterialEntry(() -> item, new MaterialEntry(tagPrefix, material));
    }

    public static void registerMaterialEntry(ItemLike item,
                                             Holder<TagPrefix> tagPrefix, Material material) {
        registerMaterialEntry(() -> item, new MaterialEntry(tagPrefix, material));
    }

    public static void registerMaterialEntry(ItemLike item,
                                             Holder<TagPrefix> tagPrefix, Holder<Material> material) {
        registerMaterialEntry(() -> item, new MaterialEntry(tagPrefix, material));
    }

    private static void registerItemEntry(Supplier<? extends ItemLike> supplier,
                                          MaterialEntry materialEntry) {
        MATERIAL_ENTRY_ITEM_MAP.computeIfAbsent(materialEntry, k -> new ArrayList<>())
                .add(() -> supplier.get().asItem());
        if (TagPrefix.ORES.containsKey(materialEntry.tagPrefix()) &&
                !ORES_INVERSE.containsValue(materialEntry.tagPrefix())) {
            ORES_INVERSE.put(TagPrefix.ORES.get(materialEntry.tagPrefix()).stoneType(), materialEntry.tagPrefix());
        }
        for (TagKey<Item> tag : materialEntry.tagPrefix().getAllItemTags(materialEntry.material())) {
            TAG_MATERIAL_ENTRY.putIfAbsent(tag, materialEntry);
        }
    }

    private static void registerBlockEntry(Supplier<? extends Block> supplier,
                                           MaterialEntry materialEntry) {
        MATERIAL_ENTRY_BLOCK_MAP.computeIfAbsent(materialEntry, k -> new ArrayList<>())
                .add(supplier);
    }

    @SuppressWarnings("unchecked")
    public static @Nullable Supplier<? extends Block> convertToBlock(@Nullable Supplier<? extends ItemLike> supplier) {
        if (supplier instanceof DeferredHolder<?, ?> registryObject) {
            var key = registryObject.getKey();
            if (key.isFor(Registries.BLOCK)) {
                return (Supplier<? extends Block>) registryObject;
            }
        } else if (supplier instanceof MemoizedBlockSupplier<?> blockSupplier) {
            return blockSupplier;
        }
        return null;
    }

    public static void reinitializeMaterialData() {
        // GTItems and addons declare some compositions once, before recipes load. A recipe may
        // replace or extend these in place. Keep those declarations separate from the last
        // pass so early recipes cannot recycle parts learned from later recipes on reload.
        if (registeredItemMaterials == null) {
            registeredItemMaterials = new Object2ObjectOpenHashMap<>();
            ITEM_MATERIAL_INFO.forEach((item, info) -> registeredItemMaterials.put(item, List.copyOf(info.getMaterials())));
        } else {
            ITEM_MATERIAL_INFO.clear();
            registeredItemMaterials.forEach((item, stacks) -> ITEM_MATERIAL_INFO.put(item, new ItemMaterialInfo(stacks)));
        }
        UNRESOLVED_ITEM_MATERIAL_INFO.clear();

        // Clear old data
        MATERIAL_ENTRY_ITEM_MAP.clear();
        MATERIAL_ENTRY_BLOCK_MAP.clear();
        ITEM_MATERIAL_ENTRY.clear();
        FLUID_MATERIAL.clear();

        // Load new data
        GTRegistries.TAG_PREFIXES.listElements()
                .filter(h -> h != null && h.isBound())
                .map(Holder::value)
                .forEach(prefix -> prefix.getIgnored()
                        .forEach((material, item) -> registerMaterialEntries(item, prefix, material)));
        GTMaterialItems.toUnify
                .forEach((materialEntry, supplier) -> registerMaterialEntry(supplier, materialEntry));
        WoodMachineRecipes.registerMaterialInfo();
        StoneMachineRecipes.registerMaterialInfo();
    }

    @ApiStatus.Internal
    public static void resolveItemMaterialInfos(RecipeOutput provider) {
        // Resolve component recipes before their consumers, regardless of hash iteration order.
        // The map deliberately ignores count when matching an input to its producing recipe.
        var pending = UNRESOLVED_ITEM_MATERIAL_INFO;
        while (!pending.isEmpty()) {
            int remaining = pending.size();
            for (var iter = pending.entrySet().iterator(); iter.hasNext();) {
                var entry = iter.next();
                if (entry.getValue().stream().anyMatch(pending::containsKey)) continue;

                var output = entry.getKey();
                var info = resolveMaterialInfo(output, entry.getValue());
                if (info != null) {
                    RecyclingRecipes.registerRecyclingRecipes(provider, output.copyWithCount(1),
                            info.getMaterials(), false, null);
                }
                iter.remove();
            }
            if (pending.size() == remaining) {
                // A circular recipe cannot supply a finite additional material amount.
                // Preserve any directly declared composition and avoid feeding it back into itself.
                GTCEu.LOGGER.warn("Skipping circular recycling dependencies for {} items", remaining);
                pending.clear();
            }
        }
    }

    private static @Nullable ItemMaterialInfo resolveMaterialInfo(ItemStack output, List<ItemStack> inputs) {
        var materials = new ArrayList<MaterialStack>();
        for (var input : inputs) {
            var info = getMaterialInfo(input.getItem());
            if (info == null) continue;
            for (var material : info.getMaterials()) {
                materials.add(material.multiply(input.getCount()).divide(output.getCount()));
            }
        }

        var existing = getMaterialInfo(output.getItem());
        if (materials.isEmpty()) return existing;
        if (existing != null) materials.addAll(existing.getMaterials());
        var resolved = new ItemMaterialInfo(materials);
        registerMaterialInfo(output.getItem(), resolved);
        return resolved;
    }
}
