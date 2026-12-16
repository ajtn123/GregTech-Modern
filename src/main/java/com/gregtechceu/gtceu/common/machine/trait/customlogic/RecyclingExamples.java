package com.gregtechceu.gtceu.common.machine.trait.customlogic;

import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class RecyclingExamples {

    private RecyclingExamples() {}

    static ItemStack damagedPickaxe() {
        // Packs can restrict which tools each material generates. ArrayTable also contains empty cells.
        ItemStack stack = ToolHelper.get(GTToolType.PICKAXE, GTMaterials.Iron.value());
        if (stack.isEmpty()) {
            for (var material : GTMaterialItems.TOOL_ITEMS.rowKeySet()) {
                if (!material.hasProperty(PropertyKey.INGOT)) continue;
                stack = ToolHelper.get(GTToolType.PICKAXE, material);
                if (!stack.isEmpty()) break;
            }
        }
        if (!stack.isEmpty()) {
            stack.set(DataComponents.CUSTOM_NAME, Component.translatable("gtceu.auto_decomp.tool"));
            stack.setDamageValue(Math.min(79, stack.getMaxDamage() / 2));
        }
        return stack;
    }
}
