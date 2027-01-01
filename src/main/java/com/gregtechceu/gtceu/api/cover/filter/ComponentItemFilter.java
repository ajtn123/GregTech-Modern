package com.gregtechceu.gtceu.api.cover.filter;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.data.lang.LangHandler;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.item.ItemResource;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.GuiData;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.PhantomItemSlotSyncHandler;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.PhantomItemSlot;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

/**
 * The GTO edition's Item NBT Filter. Items keep data components instead of NBT since 1.20.5, so it matches the
 * item's component changes, written as SNBT such as <code>{"minecraft:damage":5}</code>. Strict mode needs the whole
 * change set to be equal; otherwise the written data must be contained in the item's.
 */
public class ComponentItemFilter extends Filter<ItemStack> {

    public static final Codec<ComponentItemFilter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("components").forGetter(ComponentItemFilter::getComponentText),
            Codec.BOOL.fieldOf("strict").forGetter(ComponentItemFilter::isStrict))
            .apply(instance, ComponentItemFilter::new));

    @Getter
    private String componentText;
    @Getter
    private boolean strict;
    private @Nullable CompoundTag written;
    private final Object2BooleanMap<DataComponentPatch> matchResultCache = new Object2BooleanOpenHashMap<>();

    public ComponentItemFilter() {
        this("", false);
    }

    public ComponentItemFilter(String componentText, boolean strict) {
        this.componentText = componentText;
        this.strict = strict;
        this.written = parse(componentText);
    }

    private static @Nullable CompoundTag parse(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            CompoundTag tag = TagParser.parseCompoundFully(text);
            return tag.isEmpty() ? null : tag;
        } catch (Exception e) {
            return null;
        }
    }

    public void setComponentText(String text) {
        componentText = text == null ? "" : text;
        written = parse(componentText);
        matchResultCache.clear();
        updateAndSaveFilter();
    }

    public void setStrict(boolean strict) {
        this.strict = strict;
        matchResultCache.clear();
        updateAndSaveFilter();
    }

    /**
     * Copies an item's component changes into the filter.
     */
    public void copyFrom(ItemStack stack) {
        Tag tag = encode(stack.getComponentsPatch());
        if (tag != null) setComponentText(tag.toString());
    }

    private static DynamicOps<Tag> ops() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? NbtOps.INSTANCE : RegistryOps.create(NbtOps.INSTANCE, server.registryAccess());
    }

    private static @Nullable Tag encode(DataComponentPatch patch) {
        if (patch.isEmpty()) return null;
        return DataComponentPatch.CODEC.encodeStart(ops(), patch).result().orElse(null);
    }

    @Override
    public boolean test(ItemStack stack) {
        if (written == null) return false;
        DataComponentPatch patch = stack.getComponentsPatch();
        if (matchResultCache.containsKey(patch)) return matchResultCache.getBoolean(patch);
        Tag actual = encode(patch);
        boolean result = strict ? written.equals(actual) : contains(actual, written);
        matchResultCache.put(patch, result);
        return result;
    }

    /**
     * Whether everything in {@code expected} can be found in {@code actual}, level by level. List elements may be in
     * any order, each matched once.
     */
    static boolean contains(@Nullable Tag actual, @Nullable Tag expected) {
        if (expected == null) return true;
        if (actual == null) return false;
        if (expected instanceof CompoundTag expectedCompound) {
            if (!(actual instanceof CompoundTag actualCompound)) return false;
            for (String key : expectedCompound.keySet()) {
                if (!contains(actualCompound.get(key), expectedCompound.get(key))) return false;
            }
            return true;
        }
        if (expected instanceof ListTag expectedList) {
            if (!(actual instanceof ListTag actualList)) return false;
            boolean[] used = new boolean[actualList.size()];
            for (int e = 0; e < expectedList.size(); e++) {
                boolean found = false;
                for (int a = 0; a < actualList.size(); a++) {
                    if (!used[a] && contains(actualList.get(a), expectedList.get(e))) {
                        used[a] = true;
                        found = true;
                        break;
                    }
                }
                if (!found) return false;
            }
            return true;
        }
        return expected.equals(actual);
    }

    @Override
    public Flow getFilterUI(GuiData data, PanelSyncManager syncManager, UISettings settings) {
        var text = new StringSyncValue(this::getComponentText, this::setComponentText).allowC2S();
        var strictValue = new BooleanSyncValue(this::isStrict, this::setStrict).allowC2S();
        var copySlot = new CustomItemStackHandler(1) {

            @Override
            public void set(int slot, ItemResource resource, int amount) {
                if (amount > 0) copyFrom(resource.toStack(amount));
            }
        };
        RichTooltip info = new RichTooltip();
        LangHandler.getMultiLang("cover.nbt_filter.info").forEach(info::addLine);
        return Flow.col()
                .coverChildren()
                .childPadding(2)
                .child(Flow.row().coverChildren()
                        .child(new TextFieldWidget().width(122).height(18).value(text).verticalCenter())
                        .child(new PhantomItemSlot().size(18).marginLeft(2).verticalCenter()
                                .syncHandler(new PhantomItemSlotSyncHandler(new ModularSlot(copySlot, 0)
                                        .accessibility(true, false)))
                                .tooltip(t -> t.addLine(Text.lang("cover.nbt_filter.slot.tooltip"))))
                        .child(GTGuiTextures.INFO.asWidget().tooltip(info).marginLeft(2).verticalCenter()))
                .child(Flow.row().coverChildren()
                        .child(new ToggleButton().size(16).value(strictValue).verticalCenter())
                        .child(Text.lang("cover.nbt_filter.strict").asWidget().marginLeft(4).verticalCenter()));
    }

    @Override
    public Filter<ItemStack> createCopy() {
        return new ComponentItemFilter(componentText, strict);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ComponentItemFilter other && strict == other.strict &&
                componentText.equals(other.componentText));
    }

    @Override
    public int hashCode() {
        return componentText.hashCode() * 2 + (strict ? 1 : 0);
    }
}
