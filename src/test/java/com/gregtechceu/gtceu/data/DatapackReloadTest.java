package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * A datapack reload, as {@code /reload} runs it, completes and regenerates GregTech's child recipes and lookups.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class DatapackReloadTest {

    @TestHolder()
    @EmptyTemplate("1")
    @GameTest(template = "empty_5x5", batch = "DatapackReload", timeoutTicks = 2400)
    public static void datapackReloadTest(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        CompletableFuture<Void> reload = server.reloadResources(server.getPackRepository().getSelectedIds());
        helper.succeedWhen(() -> {
            helper.assertTrue(reload.isDone(), "The reload is still running");
            if (reload.isCompletedExceptionally()) {
                Throwable cause = reload.handle((v, t) -> t).join();
                GTCEu.LOGGER.error("Datapack reload failed", cause);
                helper.fail("The datapack reload failed: " + cause);
            }
            // the reload regenerated the child recipes and refilled the lookups
            var recipes = server.getRecipeManager();
            var child = ResourceKey.create(Registries.RECIPE,
                    GTCEu.id("distillery/acidic_osmium_solution_separation_to_hydrochloric_acid"));
            helper.assertTrue(recipes.byKey(child).isPresent(), "The distillery recipe was not regenerated");
            var found = GTRecipeTypes.DISTILLATION_RECIPES.value().db().find(
                    Map.of(FluidRecipeCapability.CAP, List.of(GTMaterials.AcidicOsmiumSolution.getFluid(2000))),
                    r -> true);
            helper.assertTrue(found != null, "The distillation tower lookup has no recipe for the solution");
        });
    }
}
