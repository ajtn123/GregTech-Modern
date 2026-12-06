package com.gregtechceu.gtceu.common.item.datacomponents;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.util.*;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import javax.annotation.Nullable;

public class ResolvableItemEnchantments implements TooltipProvider {

    // spotless:off
    public static final ResolvableItemEnchantments EMPTY = new ResolvableItemEnchantments(createLevelMap(), true);

    private static final Codec<Integer> LEVEL_CODEC = Codec.intRange(0, 255);
    private static final Codec<ResourceKey<Enchantment>> ENCHANTMENT_CODEC = ResourceKey.codec(Registries.ENCHANTMENT);
    private static final Codec<Object2IntOpenHashMap<ResourceKey<Enchantment>>> LEVELS_CODEC = Codec.unboundedMap(ENCHANTMENT_CODEC, LEVEL_CODEC)
            .xmap(ResolvableItemEnchantments::createLevelMap, Function.identity());
    private static final Codec<ResolvableItemEnchantments> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            LEVELS_CODEC.fieldOf("levels").forGetter(enchantments -> enchantments.enchantments),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(enchantments -> enchantments.showInTooltip)
    ).apply(instance, ResolvableItemEnchantments::new));
    public static final Codec<ResolvableItemEnchantments> CODEC = Codec.withAlternative(FULL_CODEC, LEVELS_CODEC, enchants -> new ResolvableItemEnchantments(enchants, true));

    private static final StreamCodec<RegistryFriendlyByteBuf, Object2IntOpenHashMap<ResourceKey<Enchantment>>> LEVELS_STREAM_CODEC = ByteBufCodecs.map(
            ResolvableItemEnchantments::createLevelMap,
            ResourceKey.streamCodec(Registries.ENCHANTMENT),
            ByteBufCodecs.VAR_INT
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ResolvableItemEnchantments> STREAM_CODEC = StreamCodec.composite(
            LEVELS_STREAM_CODEC, enchantments -> enchantments.enchantments,
            ByteBufCodecs.BOOL, enchantments -> enchantments.showInTooltip,
            ResolvableItemEnchantments::new
    );
    // spotless:on

    private final Object2IntOpenHashMap<ResourceKey<Enchantment>> enchantments;
    private final boolean showInTooltip;

    ResolvableItemEnchantments(Object2IntOpenHashMap<ResourceKey<Enchantment>> enchantments,
                               boolean showInTooltip) {
        this.enchantments = enchantments;
        this.showInTooltip = showInTooltip;

        for (Object2IntMap.Entry<ResourceKey<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            int i = entry.getIntValue();
            if (i < 0 || i > 255) {
                throw new IllegalArgumentException("Enchantment " + entry.getKey() + " has invalid level " + i);
            }
        }
    }

    public int getLevel(Holder<Enchantment> enchantment) {
        return this.enchantments.getInt(keyOf(enchantment));
    }

    public int getLevel(ResourceKey<Enchantment> enchantment) {
        return this.enchantments.getInt(enchantment);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag,
                             DataComponentGetter components) {
        if (!this.showInTooltip) {
            return;
        }
        HolderLookup.Provider registries = context.registries();
        HolderSet<Enchantment> tooltipOrder = getTooltipOrderOrEmpty(registries);

        for (Holder<Enchantment> enchantment : tooltipOrder) {
            int i = this.enchantments.getInt(keyOf(enchantment));
            if (i > 0) {
                tooltipAdder.accept(Enchantment.getFullname(enchantment, i));
            }
        }

        for (Object2IntMap.Entry<ResourceKey<Enchantment>> entry : this.enchantments.object2IntEntrySet()) {
            var optional = registries != null ? registries.holder(entry.getKey()) :
                    Optional.<Holder.Reference<Enchantment>>empty();
            if (optional.isEmpty()) {
                continue;
            }
            Holder<Enchantment> enchantment = optional.get();

            if (!tooltipOrder.contains(enchantment)) {
                tooltipAdder.accept(Enchantment.getFullname(enchantment, entry.getIntValue()));
            }
        }
    }

    private static HolderSet<Enchantment> getTooltipOrderOrEmpty(@Nullable HolderLookup.Provider registries) {
        if (registries != null) {
            var tag = registries.lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.TOOLTIP_ORDER);
            if (tag.isPresent()) return tag.get();
        }
        return HolderSet.direct();
    }

    public ResolvableItemEnchantments withTooltip(boolean showInTooltip) {
        return new ResolvableItemEnchantments(this.enchantments, showInTooltip);
    }

    public int size() {
        return this.enchantments.size();
    }

    public boolean isEmpty() {
        return this.enchantments.isEmpty();
    }

    public ItemEnchantments resolve(HolderLookup.Provider registries) {
        return resolve(registries.lookupOrThrow(Registries.ENCHANTMENT));
    }

    public ItemEnchantments resolve(HolderLookup.RegistryLookup<Enchantment> registry) {
        ItemEnchantments.Mutable resolvedEnchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        Object2IntMaps.fastForEach(this.enchantments, entry -> {
            var enchantmentOptional = registry.get(entry.getKey());
            if (enchantmentOptional.isEmpty()) return;

            Holder<Enchantment> enchantment = enchantmentOptional.get();
            int level = entry.getIntValue();
            resolvedEnchantments.set(enchantment, level);
        });

        return resolvedEnchantments.toImmutable();
    }

    private Object2IntOpenHashMap<Holder<Enchantment>> resolveToMap(@Nullable HolderLookup.Provider registries) {
        Object2IntOpenHashMap<Holder<Enchantment>> resolvedEnchantments = new Object2IntOpenHashMap<>();
        Object2IntMaps.fastForEach(this.enchantments, entry -> {
            var enchantmentOptional = Optional.ofNullable(registries)
                    .flatMap(reg -> reg.holder(entry.getKey()));
            if (enchantmentOptional.isEmpty()) return;

            Holder<Enchantment> enchantment = enchantmentOptional.get();
            int level = entry.getIntValue();
            resolvedEnchantments.put(enchantment, level);
        });

        return resolvedEnchantments;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;

        return other instanceof ResolvableItemEnchantments resolvableEnchantments &&
                this.showInTooltip == resolvableEnchantments.showInTooltip &&
                this.enchantments.equals(resolvableEnchantments.enchantments);
    }

    @Override
    public int hashCode() {
        int i = this.enchantments.hashCode();
        return 31 * i + Boolean.hashCode(this.showInTooltip);
    }

    @Override
    public String toString() {
        return "ResolvableItemEnchantments{enchantments=" + this.enchantments + ", showInTooltip=" +
                this.showInTooltip + "}";
    }

    public static class Mutable {

        private final Object2IntOpenHashMap<ResourceKey<Enchantment>> enchantments = createLevelMap();
        private final boolean showInTooltip;

        public Mutable(ResolvableItemEnchantments enchantments) {
            this.enchantments.putAll(enchantments.enchantments);
            this.showInTooltip = enchantments.showInTooltip;
        }

        public Mutable() {
            this(ResolvableItemEnchantments.EMPTY);
        }

        public void set(Holder<Enchantment> enchantment, int level) {
            set(keyOf(enchantment), level);
        }


        public void set(ResourceKey<Enchantment> enchantment, int level) {
            if (level <= 0) {
                this.enchantments.removeInt(enchantment);
            } else {
                this.enchantments.put(enchantment, Math.min(level, 255));
            }
        }

        public void upgrade(Holder<Enchantment> enchantment, int level) {
            upgrade(keyOf(enchantment), level);
        }


        public void upgrade(ResourceKey<Enchantment> enchantment, int level) {
            if (level > 0) {
                this.enchantments.merge(enchantment, Math.min(level, 255), Integer::max);
            }
        }

        public void removeIf(Predicate<ResourceKey<Enchantment>> predicate) {
            this.enchantments.keySet().removeIf(predicate);
        }

        public int getLevel(Holder<Enchantment> enchantment) {
            return getLevel(keyOf(enchantment));
        }


        public int getLevel(ResourceKey<Enchantment> enchantment) {
            return this.enchantments.getOrDefault(enchantment, 0);
        }

        public Set<ResourceKey<Enchantment>> keySet() {
            return this.enchantments.keySet();
        }

        public ResolvableItemEnchantments toImmutable() {
            return new ResolvableItemEnchantments(this.enchantments, this.showInTooltip);
        }
    }

    private static Object2IntOpenHashMap<ResourceKey<Enchantment>> createLevelMap() {
        return new Object2IntOpenHashMap<>();
    }

    private static Object2IntOpenHashMap<ResourceKey<Enchantment>> createLevelMap(int size) {
        return new Object2IntOpenHashMap<>(size);
    }

    private static Object2IntOpenHashMap<ResourceKey<Enchantment>> createLevelMap(Map<ResourceKey<Enchantment>, Integer> map) {
        return new Object2IntOpenHashMap<>(map);
    }

    private static ResourceKey<Enchantment> keyOf(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey()
                .orElseThrow(() -> new IllegalArgumentException("Unregistered enchantment: " + enchantment));
    }
}
