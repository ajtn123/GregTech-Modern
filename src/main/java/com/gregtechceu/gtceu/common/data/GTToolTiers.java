package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import lombok.Getter;
import net.minecraft.world.item.ToolMaterial;


@SuppressWarnings({ "unused", "FieldCanBeLocal" })
/**
 * Tool materials for tiers beyond the GT materials' own ({@link ToolMaterial} replaced {@code SimpleTier} in 26.1).
 */
public class GTToolTiers {

    @Getter
    private static ToolMaterial DURANIUM;
    @Getter
    private static ToolMaterial NEUTRONIUM;

    public static void init() {
        DURANIUM = new ToolMaterial(CustomTags.INCORRECT_FOR_DURANIUM_TOOL, 8193, 14.0F, 12.0F, 33,
                ChemicalHelper.getTag(TagPrefix.ingot, GTMaterials.Duranium));
        NEUTRONIUM = new ToolMaterial(CustomTags.INCORRECT_FOR_NEUTRONIUM_TOOL, 65536, 180.0F, 100.0F, 33,
                ChemicalHelper.getTag(TagPrefix.ingot, GTMaterials.Neutronium));
    }
}
