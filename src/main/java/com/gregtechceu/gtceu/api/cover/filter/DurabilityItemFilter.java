package com.gregtechceu.gtceu.api.cover.filter;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.GuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;

/**
 * Matches items by remaining durability in percent, from the GTO edition. Items without durability never match;
 * reversed, it matches outside the range.
 */
public class DurabilityItemFilter extends Filter<ItemStack> {

    public static final Codec<DurabilityItemFilter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("min").forGetter(DurabilityItemFilter::getMinPercent),
            Codec.INT.fieldOf("max").forGetter(DurabilityItemFilter::getMaxPercent),
            Codec.BOOL.fieldOf("reverse").forGetter(DurabilityItemFilter::isReverse))
            .apply(instance, DurabilityItemFilter::new));

    @Getter
    private int minPercent;
    @Getter
    private int maxPercent;
    @Getter
    private boolean reverse;

    public DurabilityItemFilter() {
        this(0, 100, false);
    }

    public DurabilityItemFilter(int minPercent, int maxPercent, boolean reverse) {
        this.minPercent = Mth.clamp(minPercent, 0, 100);
        this.maxPercent = Math.max(this.minPercent, Mth.clamp(maxPercent, 0, 100));
        this.reverse = reverse;
    }

    public void setMinPercent(int min) {
        minPercent = Mth.clamp(min, 0, 100);
        if (maxPercent < minPercent) maxPercent = minPercent;
        updateAndSaveFilter();
    }

    public void setMaxPercent(int max) {
        maxPercent = Mth.clamp(max, 0, 100);
        if (minPercent > maxPercent) minPercent = maxPercent;
        updateAndSaveFilter();
    }

    public void setReverse(boolean reverse) {
        this.reverse = reverse;
        updateAndSaveFilter();
    }

    @Override
    public boolean test(ItemStack stack) {
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0) return false;
        long remaining = maxDamage - stack.getDamageValue();
        boolean inRange = remaining * 100 >= (long) minPercent * maxDamage &&
                remaining * 100 <= (long) maxPercent * maxDamage;
        return reverse != inRange;
    }

    @Override
    public Flow getFilterUI(GuiData data, PanelSyncManager syncManager, UISettings settings) {
        var min = new IntSyncValue(this::getMinPercent, this::setMinPercent).allowC2S();
        var max = new IntSyncValue(this::getMaxPercent, this::setMaxPercent).allowC2S();
        var rev = new BooleanSyncValue(this::isReverse, this::setReverse).allowC2S();
        return Flow.col()
                .coverChildren()
                .childPadding(2)
                .child(Flow.row().coverChildren()
                        .child(new TextFieldWidget().width(32).setTextAlignment(Alignment.CENTER)
                                .setNumbers(0, 100).value(min).verticalCenter())
                        .child(Text.lang("cover.durability_filter.min").asWidget().marginLeft(4).verticalCenter()
                                .tooltip(t -> t.addLine(Text.lang("cover.durability_filter.info")))))
                .child(Flow.row().coverChildren()
                        .child(new TextFieldWidget().width(32).setTextAlignment(Alignment.CENTER)
                                .setNumbers(0, 100).value(max).verticalCenter())
                        .child(Text.lang("cover.durability_filter.max").asWidget().marginLeft(4).verticalCenter()))
                .child(Flow.row().coverChildren()
                        .child(new ToggleButton().size(16).value(rev).verticalCenter())
                        .child(Text.lang("cover.durability_filter.reverse").asWidget().marginLeft(4)
                                .verticalCenter()));
    }

    @Override
    public Filter<ItemStack> createCopy() {
        return new DurabilityItemFilter(minPercent, maxPercent, reverse);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof DurabilityItemFilter other && minPercent == other.minPercent &&
                maxPercent == other.maxPercent && reverse == other.reverse);
    }

    @Override
    public int hashCode() {
        return (minPercent * 101 + maxPercent) * 2 + (reverse ? 1 : 0);
    }
}
