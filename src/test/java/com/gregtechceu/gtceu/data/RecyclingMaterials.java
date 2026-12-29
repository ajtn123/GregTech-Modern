package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;

/** Shared by the native reload test and the minimal GT8 and Chemistry installations. */
public final class RecyclingMaterials {
    private RecyclingMaterials() {}

    public static void check(GameTestHelper helper) {
        // GTMaterials declares white first. The concrete recycling IDs follow that choice.
        helper.assertTrue(ChemicalHelper.get(TagPrefix.block, GTMaterials.Concrete).getItem() == Items.WHITE_CONCRETE,
                "Concrete recycling must use the first registered block");

        // The 4A upgrade adds four quadruple cables and one of the next tier.
        // Its base transformer has a partially known composition while recipes load.
        checkUpgrade(helper, GTValues.LV, GTMaterials.Tin.value(), 8 * GTValues.M);
        checkUpgrade(helper, GTValues.LV, GTMaterials.Copper.value(), 2 * GTValues.M);
        if (GTValues.UIV < GTMachines.HI_AMP_TRANSFORMER_4A.length &&
                GTMachines.HI_AMP_TRANSFORMER_4A[GTValues.UIV] != null) {
            checkUpgrade(helper, GTValues.UIV, GTMaterials.RedAlloy.value(), 10 * GTValues.M);
        }
    }

    private static void checkUpgrade(GameTestHelper helper, int tier, Material cable, long added) {
        var base = ItemMaterialData.getMaterialInfo(GTMachines.TRANSFORMER[tier].asStack().getItem());
        var upgrade = ItemMaterialData.getMaterialInfo(GTMachines.HI_AMP_TRANSFORMER_4A[tier].asStack().getItem());
        helper.assertTrue(base != null && upgrade != null, "Missing transformer recycling data");
        long original = base.getMaterials().stream().filter(m -> m.material() == cable).mapToLong(m -> m.amount()).sum();
        long total = upgrade.getMaterials().stream().filter(m -> m.material() == cable).mapToLong(m -> m.amount()).sum();
        helper.assertValueEqual(total, original + added, "The transformer must count its base exactly once for " + cable);
    }
}
