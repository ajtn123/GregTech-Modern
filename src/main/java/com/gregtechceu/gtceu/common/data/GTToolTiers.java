package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.world.item.ToolMaterial;

import org.jetbrains.annotations.Nullable;

/**
 * Tool materials for tiers beyond the GT materials' own ({@link ToolMaterial} replaced {@code SimpleTier} in 26.1).
 */
@SuppressWarnings({ "unused", "FieldCanBeLocal" })
public class GTToolTiers {

    private static @Nullable ToolMaterial DURANIUM;
    private static @Nullable ToolMaterial NEUTRONIUM;

    /**
     * The tiers read GT's tag prefix registry, which does not exist yet during mod construction; they are made when
     * first asked for.
     */
    public static void init() {}

    public static ToolMaterial getDURANIUM() {
        if (DURANIUM == null) {
            DURANIUM = new ToolMaterial(CustomTags.INCORRECT_FOR_DURANIUM_TOOL, 8193, 14.0F, 12.0F, 33,
                    ChemicalHelper.getTag(TagPrefix.ingot, GTMaterials.Duranium));
        }
        return DURANIUM;
    }

    public static ToolMaterial getNEUTRONIUM() {
        if (NEUTRONIUM == null) {
            NEUTRONIUM = new ToolMaterial(CustomTags.INCORRECT_FOR_NEUTRONIUM_TOOL, 65536, 180.0F, 100.0F, 33,
                    ChemicalHelper.getTag(TagPrefix.ingot, GTMaterials.Neutronium));
        }
        return NEUTRONIUM;
    }
}
