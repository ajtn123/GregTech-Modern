package com.gregtechceu.gtceu.integration.map.layer.builtin;

import com.gregtechceu.gtceu.api.item.component.prospector.ProspectorMode;
import com.gregtechceu.gtceu.integration.map.GenericMapRenderer;
import com.gregtechceu.gtceu.integration.map.layer.MapRenderLayer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.List;

public class FluidRenderLayer extends MapRenderLayer {

    public FluidRenderLayer(String key, GenericMapRenderer renderer) {
        super(key, renderer);
    }

    public static String getId(ProspectorMode.FluidInfo vein, ChunkPos pos) {
        return "bedrock_fluids@[" + pos.x() + "," + pos.z() + "]";
    }

    public static Component getName(ProspectorMode.FluidInfo entry) {
        return entry.asStack().getHoverName();
    }

    public static List<Component> getTooltip(Component name, ProspectorMode.FluidInfo entry) {
        final List<Component> tooltip = new ArrayList<>();

        if (entry.left() <= 0) {
            tooltip.add(name.copy().append(Component.translatable("gtceu.universal.padded_parentheses",
                    Component.translatable("gtceu.minimap.ore_vein.depleted"))));
        } else {
            tooltip.add(entry.describe(name));
        }

        return tooltip;
    }
}
