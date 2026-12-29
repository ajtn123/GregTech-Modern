package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.pack.GTDynamicDataPack;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * A datapack reload, as {@code /reload} runs it, completes and regenerates GregTech's child recipes and lookups.
 * The reload replaces the dynamic pack's files, so nothing from the previous load stays behind.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class DatapackReloadTest {

    @TestHolder()
    @EmptyTemplate("1")
    @GameTest(template = "empty_5x5", batch = "DatapackReload", timeoutTicks = 2400)
    public static void datapackReloadTest(GameTestHelper helper) {
        TransformerMaterials.check(helper);
        var server = helper.getLevel().getServer();
        // a file left from the previous load, which the reload must drop
        var stale = GTCEu.id("loot_table/datapack_reload_test_stale.json");
        GTDynamicDataPack.addResource(stale, "{}".getBytes(StandardCharsets.UTF_8));
        CompletableFuture<Void> reload = server.reloadResources(server.getPackRepository().getSelectedIds());
        helper.succeedWhen(() -> {
            helper.assertTrue(reload.isDone(), "The reload is still running");
            if (reload.isCompletedExceptionally()) {
                Throwable cause = reload.handle((v, t) -> t).join();
                GTCEu.LOGGER.error("Datapack reload failed", cause);
                helper.fail("The datapack reload failed: " + cause);
            }
            helper.assertTrue(server.getResourceManager().getResource(stale).isEmpty(),
                    "The reload kept a file from the previous load");
            // the reload regenerated the child recipes and refilled the lookups
            var recipes = server.getRecipeManager();
            var child = ResourceKey.create(Registries.RECIPE,
                    GTCEu.id("distillery/acidic_osmium_solution_separation_to_hydrochloric_acid"));
            helper.assertTrue(recipes.byKey(child).isPresent(), "The distillery recipe was not regenerated");
            var found = GTRecipeTypes.DISTILLATION_RECIPES.value().db().find(
                    Map.of(FluidRecipeCapability.CAP, List.of(GTMaterials.AcidicOsmiumSolution.getFluid(2000))),
                    r -> true);
            helper.assertTrue(found != null, "The distillation tower lookup has no recipe for the solution");
            TransformerMaterials.check(helper);
        });
    }
}
