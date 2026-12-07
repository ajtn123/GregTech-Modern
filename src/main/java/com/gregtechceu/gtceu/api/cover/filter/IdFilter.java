package com.gregtechceu.gtceu.api.cover.filter;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.data.lang.LangHandler;

import net.minecraft.resources.Identifier;

import brachy.modularui.factory.GuiData;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Matches by registry ID, from the GTO edition. Entries are separated by commas, semicolons or spaces. An entry with
 * a colon matches IDs whose namespace and path start with its two halves; an entry without one matches a namespace
 * prefix or a path prefix.
 *
 * @param <T> the filtered stack
 * @param <S> the registry object the ID belongs to, which also keys the match cache
 */
public class IdFilter<T, S> extends Filter<T> {

    private static final Pattern SEPARATOR = Pattern.compile("[\\s,;]+");

    @Getter
    protected String ids;
    private List<Entry> entries;
    private final Object2BooleanMap<S> matchResultCache = new Object2BooleanOpenHashMap<>();
    private final Function<T, S> objectGetter;
    private final Function<S, @Nullable Identifier> idGetter;

    public IdFilter(String ids, Function<T, S> objectGetter, Function<S, @Nullable Identifier> idGetter) {
        this.ids = ids;
        this.entries = compile(ids);
        this.objectGetter = objectGetter;
        this.idGetter = idGetter;
    }

    public IdFilter(Function<T, S> objectGetter, Function<S, @Nullable Identifier> idGetter) {
        this("", objectGetter, idGetter);
    }

    public void setIds(String ids) {
        this.ids = ids == null ? "" : ids;
        this.entries = compile(this.ids);
        matchResultCache.clear();
        updateAndSaveFilter();
    }

    /**
     * Splits the text into lowercase entries without duplicates, in the order written.
     */
    public static List<String> parse(String text) {
        if (text == null || text.isBlank()) return List.of();
        var result = new LinkedHashSet<String>();
        for (String part : SEPARATOR.split(text.trim().toLowerCase(Locale.ROOT))) {
            if (!part.isEmpty()) result.add(part);
        }
        return List.copyOf(result);
    }

    private static List<Entry> compile(String text) {
        var out = new ArrayList<Entry>();
        for (String entry : parse(text)) {
            int colon = entry.indexOf(':');
            if (colon < 0) {
                out.add(new Entry(entry, ""));
                out.add(new Entry(null, entry));
            } else {
                out.add(new Entry(entry.substring(0, colon), entry.substring(colon + 1)));
            }
        }
        return List.copyOf(out);
    }

    @Override
    public boolean test(T t) {
        if (entries.isEmpty()) return false;
        S object = objectGetter.apply(t);
        if (matchResultCache.containsKey(object)) return matchResultCache.getBoolean(object);
        Identifier id = idGetter.apply(object);
        boolean result = false;
        if (id != null) {
            for (Entry entry : entries) {
                if (entry.matches(id)) {
                    result = true;
                    break;
                }
            }
        }
        matchResultCache.put(object, result);
        return result;
    }

    @Override
    public Flow getFilterUI(GuiData data, PanelSyncManager syncManager, UISettings settings) {
        StringSyncValue value = new StringSyncValue(this::getIds, this::setIds).allowC2S();
        RichTooltip info = new RichTooltip();
        LangHandler.getMultiLang("cover.id_filter.info").forEach(info::addLine);
        return Flow.row()
                .coverChildren()
                .child(new TextFieldWidget().width(140).height(18).value(value))
                .child(GTGuiTextures.INFO.asWidget().tooltip(info).marginLeft(4));
    }

    @Override
    public Filter<T> createCopy() {
        return new IdFilter<>(ids, objectGetter, idGetter);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof IdFilter<?, ?> other && ids.equals(other.ids));
    }

    @Override
    public int hashCode() {
        return ids.hashCode();
    }

    public static <T, S> Codec<IdFilter<T, S>> codec(Function<T, S> objectGetter,
                                                     Function<S, @Nullable Identifier> idGetter) {
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("ids").forGetter(IdFilter::getIds))
                .apply(instance, ids -> new IdFilter<>(ids, objectGetter, idGetter)));
    }

    /**
     * Prefix matches on an ID's namespace ({@code null} for any) and path (empty for any).
     */
    private record Entry(@Nullable String namespace, String path) {

        boolean matches(Identifier id) {
            if (namespace != null && !id.getNamespace().startsWith(namespace)) return false;
            return path.isEmpty() || id.getPath().startsWith(path);
        }
    }
}
