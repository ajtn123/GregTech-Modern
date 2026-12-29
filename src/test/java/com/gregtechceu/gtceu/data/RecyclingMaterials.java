package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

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

        var config = ConfigHolder.INSTANCE.recipes;
        if (config.enableMaceratorRecycling && config.maceratorRecyclingYield == 1.0f) {
            for (var part : List.of("mv_emitter", "wireless_transmitter_cover")) {
                checkReturns(helper, part, ChemicalHelper.get(TagPrefix.dust, GTMaterials.Electrum, 2),
                        ChemicalHelper.get(TagPrefix.dust, GTMaterials.Emerald, 2),
                        ChemicalHelper.get(TagPrefix.dust, GTMaterials.Rubber, 2),
                        ChemicalHelper.get(TagPrefix.dust, GTMaterials.Copper));
            }
            var metal = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Naquadah, 8);
            var alloy = ChemicalHelper.get(TagPrefix.dust, GTMaterials.NaquadahAlloy, 8);
            checkReturns(helper, "zpm_alloy_smelter", metal, alloy,
                    ChemicalHelper.get(TagPrefix.dust, GTMaterials.Rubber, 4),
                    ChemicalHelper.get(TagPrefix.dust, GTMaterials.VanadiumGallium, 2));
            checkReturns(helper, "zpm_extruder", ChemicalHelper.get(TagPrefix.dust, GTMaterials.Osmiridium, 20),
                    ChemicalHelper.get(TagPrefix.dust, GTMaterials.Europium, 12), metal, alloy);

            // Four units each of aluminium and kanthal compete for the last macerator slot.
            var aluminium = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Aluminium, 4);
            var rubber = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Rubber, 6);
            checkReturns(helper, "ev_extruder", ChemicalHelper.get(TagPrefix.dust, GTMaterials.Titanium, 17),
                    ChemicalHelper.get(TagPrefix.dust, GTMaterials.Nichrome, 8), rubber, aluminium);
            checkReturns(helper, "ev_ore_washer", ChemicalHelper.get(TagPrefix.dust, GTMaterials.Titanium, 9),
                    ChemicalHelper.get(TagPrefix.dustSmall, GTMaterials.StainlessSteel, 34), rubber, aluminium);
        }
    }

    private static void checkReturns(GameTestHelper helper, String item, ItemStack... expected) {
        var id = GTCEu.id("macerator/macerate_" + item);
        var manager = helper.getLevel().getServer().getRecipeManager();
        var recipe = (GTRecipe) manager.byKey(ResourceKey.create(Registries.RECIPE, id)).orElseThrow().value();
        var actual = RecipeHelper.getOutputItems(recipe);
        helper.assertTrue(actual.size() == expected.length && recipe.getOutputContents(ItemRecipeCapability.CAP)
                .stream().allMatch(c -> c.chance() == c.maxChance()), "Expected guaranteed returns for " + id);
        for (int slot = 0; slot < expected.length; slot++) {
            helper.assertTrue(ItemStack.matches(expected[slot], actual.get(slot)),
                    id + " expected " + expected[slot] + " in slot " + slot + ", got " + actual);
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
