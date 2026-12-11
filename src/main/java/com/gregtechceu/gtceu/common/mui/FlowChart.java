package com.gregtechceu.gtceu.common.mui;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.diagnosis.MachineDiagnosis;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.DynamicLinkedSyncHandler;
import brachy.modularui.value.sync.GenericListSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * A multiblock's flow in one panel: its input parts, the controller with its run status, its output parts and its
 * energy parts, each with what it holds. From the GTO edition's machine flowchart (adff5f6b), which draws a
 * pannable chart with per-recipe checks; this shows the parts' contents and the controller's diagnosis.
 */
public final class FlowChart {

    /** How many parts a column lists before summarising the rest. */
    public static final int MAX_PER_COLUMN = 6;

    public enum Kind {
        INPUT,
        CONTROLLER,
        OUTPUT,
        ENERGY
    }

    public record Node(Kind kind, Identifier icon, Component title, List<Component> lines) {

        public static final Codec<Node> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.xmap(n -> Kind.values()[n], Kind::ordinal).fieldOf("kind").forGetter(Node::kind),
                Identifier.CODEC.fieldOf("icon").forGetter(Node::icon),
                ComponentSerialization.CODEC.fieldOf("title").forGetter(Node::title),
                ComponentSerialization.CODEC.listOf().fieldOf("lines").forGetter(Node::lines))
                .apply(i, Node::new));

        ItemStack iconStack() {
            return BuiltInRegistries.ITEM.getValue(icon).getDefaultInstance();
        }
    }

    private FlowChart() {}

    public static List<Node> build(MultiblockControllerMachine controller) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(new Node(Kind.CONTROLLER, iconOf(controller), controller.getDefinition().asStack().getHoverName(),
                MachineDiagnosis.lines(controller)));
        if (!controller.isFormed()) return nodes;
        for (var part : controller.getParts()) {
            List<Component> inputs = new ArrayList<>(), outputs = new ArrayList<>(), energy = new ArrayList<>();
            for (var items : part.getTraits(NotifiableItemStackHandler.class)) {
                (items.getHandlerIO() == IO.OUT ? outputs : inputs).add(describe(items));
            }
            for (var fluids : part.getTraits(NotifiableFluidTank.class)) {
                (fluids.getHandlerIO() == IO.OUT ? outputs : inputs).addAll(describe(fluids));
            }
            for (var container : part.getTraits(NotifiableEnergyContainer.class)) {
                energy.add(Component.translatable("gtceu.flow.energy",
                        FormattingUtil.formatNumbers(container.getEnergyStored()),
                        FormattingUtil.formatNumbers(container.getEnergyCapacity())));
            }
            var title = part.getDefinition().asStack().getHoverName();
            if (!energy.isEmpty()) nodes.add(new Node(Kind.ENERGY, iconOf(part), title, energy));
            else if (!outputs.isEmpty() && inputs.isEmpty()) nodes.add(new Node(Kind.OUTPUT, iconOf(part), title, outputs));
            else if (!inputs.isEmpty()) {
                nodes.add(new Node(Kind.INPUT, iconOf(part), title, inputs));
                if (!outputs.isEmpty()) nodes.add(new Node(Kind.OUTPUT, iconOf(part), title, outputs));
            }
        }
        return nodes;
    }

    private static Identifier iconOf(MetaMachine machine) {
        return BuiltInRegistries.ITEM.getKey(machine.getDefinition().asItem());
    }

    private static Component describe(NotifiableItemStackHandler items) {
        int used = 0;
        long count = 0;
        for (int i = 0; i < items.getSlots(); i++) {
            var stack = items.getStackInSlot(i);
            if (!stack.isEmpty()) {
                used++;
                count += stack.getCount();
            }
        }
        if (used == 0) return Component.translatable("gtceu.flow.items.empty", items.getSlots())
                .withStyle(ChatFormatting.GRAY);
        return Component.translatable("gtceu.flow.items", FormattingUtil.formatNumbers(count), used, items.getSlots());
    }

    private static List<Component> describe(NotifiableFluidTank fluids) {
        List<Component> lines = new ArrayList<>();
        for (int i = 0; i < fluids.getTanks(); i++) {
            var fluid = fluids.getFluidInTank(i);
            if (fluid.isEmpty()) {
                lines.add(Component.translatable("gtceu.flow.fluid.empty",
                        FormattingUtil.formatNumbers(fluids.getTankCapacity(i))).withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(Component.translatable("gtceu.flow.fluid", fluid.getHoverName(),
                        FormattingUtil.formatNumbers(fluid.getAmount()),
                        FormattingUtil.formatNumbers(fluids.getTankCapacity(i))));
            }
        }
        return lines;
    }

    /** The left column button that opens the flowchart. */
    @SuppressWarnings("unchecked")
    public static ButtonWidget<?> createButton(MultiblockControllerMachine controller, ModularPanel<?> parent,
                                               PanelSyncManager syncManager) {
        GenericListSyncHandler<FriendlyByteBuf, Node> nodes = syncManager.getOrCreateSyncHandler("flowchart",
                GenericListSyncHandler.class, () -> GenericListSyncHandler.<FriendlyByteBuf, Node>builder()
                        .getter(() -> build(controller))
                        .adapter(GTByteBufAdapters.makeAdapter(Node.CODEC))
                        .build());
        IPanelHandler handler = syncManager.syncedPanel("flowchart_panel", true, (sm, sh) -> {
            var content = new DynamicLinkedSyncHandler<>(nodes).widgetProvider((wsm, list) -> layout(list.getValue()));
            return new ModularPanel<>("flowchart_panel")
                    .coverChildren()
                    .padding(7)
                    .child(Flow.col().coverChildren().childPadding(4)
                            .crossAxisAlignment(Alignment.CrossAxis.START)
                            .child(Text.lang("gtceu.flow.title").asWidget())
                            .child(new DynamicWidget<>().coverChildren().syncHandler(content)));
        });
        return new ButtonWidget<>()
                .size(18)
                .overlay(GTGuiTextures.BUTTON_LIST.asIcon().size(16))
                .onMousePressed((context, b) -> {
                    if (handler.isPanelOpen()) handler.closePanel();
                    else handler.openPanel();
                    return true;
                })
                .tooltip(r -> r.addLine(Text.lang("gtceu.flow.title")));
    }

    private static Flow layout(List<Node> nodes) {
        Flow inputs = column("gtceu.flow.inputs", nodes, Kind.INPUT);
        Flow middle = Flow.col().coverChildren().childPadding(4).crossAxisAlignment(Alignment.CrossAxis.START);
        nodes.stream().filter(n -> n.kind() == Kind.CONTROLLER).forEach(n -> middle.child(node(n)));
        if (nodes.stream().anyMatch(n -> n.kind() == Kind.ENERGY)) {
            middle.child(column("gtceu.flow.energy_parts", nodes, Kind.ENERGY));
        }
        Flow outputs = column("gtceu.flow.outputs", nodes, Kind.OUTPUT);
        return Flow.row().coverChildren().childPadding(6).crossAxisAlignment(Alignment.CrossAxis.START)
                .child(inputs)
                .child(Text.str("→").asWidget().marginTop(14))
                .child(middle)
                .child(Text.str("→").asWidget().marginTop(14))
                .child(outputs);
    }

    private static Flow column(String titleKey, List<Node> nodes, Kind kind) {
        Flow column = Flow.col().coverChildren().childPadding(3).crossAxisAlignment(Alignment.CrossAxis.START)
                .child(Text.lang(titleKey).style(ChatFormatting.DARK_GRAY).asWidget());
        var matching = nodes.stream().filter(n -> n.kind() == kind).toList();
        if (matching.isEmpty()) {
            column.child(Text.lang("gtceu.flow.none").style(ChatFormatting.GRAY).asWidget());
        }
        for (int i = 0; i < Math.min(matching.size(), MAX_PER_COLUMN); i++) {
            column.child(node(matching.get(i)));
        }
        if (matching.size() > MAX_PER_COLUMN) {
            column.child(Text.lang("gtceu.flow.more", matching.size() - MAX_PER_COLUMN)
                    .style(ChatFormatting.GRAY).asWidget());
        }
        return column;
    }

    private static Flow node(Node node) {
        Flow text = Flow.col().coverChildren().crossAxisAlignment(Alignment.CrossAxis.START)
                .child(Text.of(node.title()).scale(0.75f).asWidget().maxWidth(90));
        for (var line : node.lines()) {
            text.child(Text.of(line).scale(0.6f).asWidget().maxWidth(90));
        }
        return Flow.row().coverChildren().childPadding(3).crossAxisAlignment(Alignment.CrossAxis.START)
                .child(new ItemDrawable(node.iconStack()).asIcon().size(12).asWidget().size(12))
                .child(text);
    }
}
