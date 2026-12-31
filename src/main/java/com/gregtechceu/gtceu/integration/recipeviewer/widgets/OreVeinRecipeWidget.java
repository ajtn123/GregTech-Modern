package com.gregtechceu.gtceu.integration.recipeviewer.widgets;

import com.gregtechceu.gtceu.api.data.DimensionMarker;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.bedrockfluid.BedrockFluidDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.bedrockore.BedrockOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.bedrockore.WeightedMaterial;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreGenerationProvider;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.neoforged.neoforge.fluids.FluidStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.integration.recipeviewer.RecipeSlotRole;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import it.unimi.dsi.fastutil.ints.IntList;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Stream;

public class OreVeinRecipeWidget extends ParentWidget<OreVeinRecipeWidget> {

    private final Component name;
    private final int weight;
    private final @Nullable Component range;
    private final @Nullable Set<ResourceKey<Level>> dimensionFilter;
    private final @Nullable Component veinYield;
    private final @Nullable Component depleted;
    public final static int WIDTH = 120;

    private OreVeinRecipeWidget(int width, int height, Component name, int weight, @Nullable Component range,
                                @Nullable Set<ResourceKey<Level>> dimensionFilter, @Nullable Component veinYield,
                                @Nullable Component depleted) {
        size(width, height);
        this.name = name;
        this.weight = weight;
        this.range = range;
        this.dimensionFilter = dimensionFilter;
        this.veinYield = veinYield;
        this.depleted = depleted;
    }

    public OreVeinRecipeWidget(BedrockFluidDefinition fluid) {
        this(WIDTH, 140, getFluidName(fluid), fluid.getWeight(), null, fluid.dimensionFilter, veinYield(fluid),
                depletion(fluid));
        drawUI(Flow.row().coverChildren().child(RecipeViewerSlotWidget.create(FluidStack.class)
                .value(new FluidStack(fluid.getStoredFluid(), 1000)).recipeSlotRole(RecipeSlotRole.OUTPUT)));
    }

    public OreVeinRecipeWidget(GTOreDefinition oreDefinition) {
        this(WIDTH, 160, Component.translatable(getOreName(oreDefinition)), oreDefinition.weight(), range(oreDefinition),
                oreDefinition.dimensionFilter(), null, null);

        var items = getRawMaterialList(oreDefinition);
        // each generator uses its weights in its own way, so they are no chances
        var weights = oreDefinition.veinGenerator().getAllChances();
        var hints = OreGenerationProvider.get().veinHints(oreDefinition);
        var grid = Flow.col().coverChildren();
        int columns = WIDTH / 18;
        for (int start = 0; start < items.size(); start += columns) {
            var row = Flow.row().coverChildren();
            for (int i = start; i < Math.min(start + columns, items.size()); i++) {
                int oreWeight = weights.getInt(i);
                var slot = RecipeViewerSlotWidget.create(ItemStack.class).value(items.get(i))
                        .recipeSlotRole(RecipeSlotRole.OUTPUT);
                slot.tooltipBuilder(r -> {
                    r.addLine(Text.lang("gtceu.jei.ore_vein_diagram.weight",
                            FormattingUtil.formatNumbers(oreWeight)).style(ChatFormatting.YELLOW));
                    hints.forEach(r::addLine);
                });
                row.child(slot);
            }
            grid.child(row);
        }
        drawUI(grid);
    }

    public OreVeinRecipeWidget(BedrockOreDefinition bedrockOre) {
        this(WIDTH, 140, getBedrockOreName(bedrockOre), bedrockOre.weight(), null, bedrockOre.dimensionFilter(),
                veinYield(bedrockOre), depletion(bedrockOre));

        NonNullList<ItemStack> containedOresAsItemStacks = NonNullList.create();
        IntList weights = bedrockOre.getAllChances();
        int totalWeight = weights.intStream().sum();
        containedOresAsItemStacks.addAll(getRawMaterialList(bedrockOre));

        var slots = Flow.row().coverChildren();
        for (int i = 0; i < containedOresAsItemStacks.size(); i++) {
            RecipeViewerSlotWidget<ItemStack, ?> oreSlot = RecipeViewerSlotWidget.create(ItemStack.class)
                    .value(containedOresAsItemStacks.get(i))
                    .recipeSlotRole(RecipeSlotRole.OUTPUT);
            String chance = FormattingUtil.formatChance(weights.getInt(i), totalWeight);
            oreSlot.tooltipBuilder(r -> r.addLine(Text.lang("gtceu.jei.ore_vein_diagram.chance", chance)
                    .withStyle(ChatFormatting.YELLOW)));
            slots.child(oreSlot);
        }
        drawUI(slots);
    }

    private void drawUI(Flow contentsRow) {
        var col = Flow.col().sizeRel(1f)
                .child(Text.of(name).asWidget().marginBottom(3))
                .child(contentsRow.marginBottom(3))
                .childIf(range != null,
                        () -> Text.lang("gtceu.jei.ore_vein_diagram.spawn_range").asWidget().marginBottom(1))
                .childIf(range != null, () -> Text.of(Objects.requireNonNull(range)).asWidget().marginBottom(3))
                .child(Text.lang("gtceu.jei.ore_vein_diagram.weight",
                        FormattingUtil.formatNumbers(weight)).asWidget().marginBottom(3))
                .childIf(veinYield != null,
                        () -> Text.of(Objects.requireNonNull(veinYield)).asWidget().marginBottom(3))
                .childIf(depleted != null, () -> Text.of(Objects.requireNonNull(depleted)).asWidget().marginBottom(3))
                .child(Text.lang("gtceu.jei.ore_vein_diagram.dimensions").asWidget());

        if (this.dimensionFilter != null) {

            Flow row = Flow.row().coverChildren().padding(2);

            for (DimensionMarker dimMarker : getDimensionMarkers(dimensionFilter)) {
                RecipeViewerSlotWidget<ItemStack, ?> dimSlot = RecipeViewerSlotWidget.create(ItemStack.class)
                        .value(dimMarker.getIcon())
                        .recipeSlotRole(RecipeSlotRole.CATALYST).background(IDrawable.NONE);
                if (ConfigHolder.INSTANCE.compat.showDimensionTier) {
                    dimSlot.overlay(
                            Text.str("T" + (dimMarker.tier >= DimensionMarker.MAX_TIER ? "?" : dimMarker.tier)));
                }
                row.child(dimSlot);
            }
            col.child(row);
        } else {
            col.child(Text.lang("gtceu.jei.ore_vein_diagram.any_dimension").asWidget());
        }
        child(col);
    }

    private static Component range(GTOreDefinition oreDefinition) {
        HeightProvider height = oreDefinition.heightRange().height;
        if (height instanceof UniformHeight uniform) {
            return range(uniform.minInclusive, uniform.maxInclusive);
        } else if (height instanceof TrapezoidHeight trapezoid) {
            return range(trapezoid.minInclusive, trapezoid.maxInclusive);
        }
        return Component.literal(height.toString());
    }

    private static Component range(VerticalAnchor min, VerticalAnchor max) {
        return Component.translatable("gtceu.jei.ore_vein_diagram.height_range", anchorLabel(min), anchorLabel(max));
    }

    private static Component anchorLabel(VerticalAnchor anchor) {
        // JEI can be open in another dimension. Relative anchors need their own generation context.
        return switch (anchor) {
            case VerticalAnchor.Absolute absolute -> Component.literal(Integer.toString(absolute.y()));
            case VerticalAnchor.AboveBottom bottom -> Component
                    .translatable("gtceu.jei.ore_vein_diagram.above_bottom", bottom.offset());
            case VerticalAnchor.BelowTop top -> Component
                    .translatable("gtceu.jei.ore_vein_diagram.below_top", top.offset());
            default -> Component.literal(anchor.toString());
        };
    }

    public static List<ItemStack> getContainedOresAndBlocks(GTOreDefinition oreDefinition) {
        return oreDefinition.veinGenerator().getAllEntries().stream()
                .flatMap(entry -> entry.map(state -> Stream.of(state.getBlock().asItem().getDefaultInstance()),
                        material -> Stream.concat(Stream.of(ChemicalHelper.get(TagPrefix.rawOre, material)),
                                OreGenerationProvider.get().oreBlocks(oreDefinition, material)
                                        .map(block -> block.asItem().getDefaultInstance()))))
                .filter(stack -> !stack.isEmpty())
                .toList();
    }

    public static List<ItemStack> getRawMaterialList(GTOreDefinition oreDefinition) {
        return oreDefinition.veinGenerator().getAllEntries().stream()
                .map(entry -> entry.map(state -> state.getBlock().asItem().getDefaultInstance(),
                        material -> ChemicalHelper.get(TagPrefix.rawOre, material)))
                .toList();
    }

    public static List<ItemStack> getRawMaterialList(BedrockOreDefinition bedrockOreDefinition) {
        return bedrockOreDefinition.materials().stream()
                .map(entry -> ChemicalHelper.get(TagPrefix.rawOre, entry.material()))
                .toList();
    }

    public static DimensionMarker[] getDimensionMarkers(Set<ResourceKey<Level>> dimensionFilter) {
        return dimensionFilter.stream()
                .map(ResourceKey::identifier)
                .map(loc -> GTRegistries.DIMENSION_MARKERS.getOptional(loc).orElse(
                        new DimensionMarker(DimensionMarker.MAX_TIER, () -> Blocks.BARRIER,
                                Component.literal(loc.toString()))))
                .sorted(Comparator.comparingInt(DimensionMarker::getTier))
                .toArray(DimensionMarker[]::new);
    }

    public static String getOreName(GTOreDefinition oreDefinition) {
        Identifier id = Minecraft.getInstance().level.registryAccess()
                .lookupOrThrow(GTRegistries.Keys.ORE_VEIN).getKey(oreDefinition);
        return id.toLanguageKey("ore_vein");
    }

    /** The deposit's own name, or one after its fluid. */
    public static Component getFluidName(BedrockFluidDefinition fluid) {
        Identifier id = Minecraft.getInstance().level.registryAccess()
                .lookupOrThrow(GTRegistries.Keys.BEDROCK_FLUID).getKey(fluid);
        return depositName(id.toLanguageKey("bedrock_fluid"),
                new FluidStack(fluid.getStoredFluid(), 1).getHoverName());
    }

    /** The deposit's own name, or one after its most common material. */
    public static Component getBedrockOreName(BedrockOreDefinition oreDefinition) {
        Identifier id = Minecraft.getInstance().level.registryAccess()
                .lookupOrThrow(GTRegistries.Keys.BEDROCK_ORE).getKey(oreDefinition);
        return depositName(id.toLanguageKey("bedrock_ore"), oreDefinition.materials().stream()
                .max(Comparator.comparingInt(WeightedMaterial::weight))
                .map(entry -> (Component) entry.material().getLocalizedName()).orElse(Component.empty()));
    }

    private static Component depositName(String key, Component content) {
        return Language.getInstance().has(key) ? Component.translatable(key) :
                Component.translatable("gtceu.jei.deposit", content);
    }

    // the drills work once every 20 ticks
    private static Component veinYield(BedrockFluidDefinition fluidDefinition) {
        return Component.translatable("gtceu.jei.bedrock_vein_diagram.yield",
                yieldRange(fluidDefinition.getMinimumYield() / 20.0, fluidDefinition.getMaximumYield() / 20.0) +
                        " mB/t");
    }

    private static Component depletion(BedrockFluidDefinition fluidDefinition) {
        return Component.translatable("gtceu.jei.bedrock_vein_diagram.depleted",
                FormattingUtil.formatNumbers(fluidDefinition.getDepletedYield() / 20.0) + " mB/t");
    }

    private static Component veinYield(BedrockOreDefinition oreDefinition) {
        IntProvider yieldProvider = oreDefinition.yield();
        return Component.translatable("gtceu.jei.bedrock_vein_diagram.yield",
                yieldRange(yieldProvider.minInclusive(), yieldProvider.maxInclusive()) + "/s");
    }

    private static Component depletion(BedrockOreDefinition oreDefinition) {
        return Component.translatable("gtceu.jei.bedrock_vein_diagram.depleted",
                FormattingUtil.formatNumbers(oreDefinition.depletedYield()) + "/s");
    }

    private static String yieldRange(double min, double max) {
        String least = FormattingUtil.formatNumbers(min);
        return min == max ? least : least + "–" + FormattingUtil.formatNumbers(max);
    }
}
