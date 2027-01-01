package com.gregtechceu.gtceu.common.machine.multiblock.electric;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.error.PatternStringError;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.ingredient.IRangedIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.api.transfer.fluid.FluidInventory;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.VoidingResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Getter;
import lombok.experimental.ExtensionMethod;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import java.util.*;
import javax.annotation.ParametersAreNonnullByDefault;

@ExtensionMethod(SizedIngredientExtensions.class)
@ParametersAreNonnullByDefault
@NullMarked
public class DistillationTowerMachine extends WorkableElectricMultiblockMachine
                                      implements FluidRecipeCapability.ICustomParallel {

    private static final ResourceHandler<FluidResource> VOID = new VoidingResourceHandler<>(FluidResource.EMPTY);

    @Getter
    private @Nullable List<ResourceHandler<FluidResource>> fluidOutputs;
    @Getter
    @Nullable
    private ResourceHandler<FluidResource> firstValid = null;
    private final int yOffset;

    public DistillationTowerMachine(BlockEntityCreationInfo info) {
        this(info, 1);
    }

    /**
     * Construct DT Machine
     *
     * @param yOffset The Y difference between the controller and the first fluid output
     */
    public DistillationTowerMachine(BlockEntityCreationInfo info, int yOffset) {
        super(info, new DistillationTowerLogic());
        this.yOffset = yOffset;
    }

    @Override
    public DistillationTowerLogic getRecipeLogic() {
        return (DistillationTowerLogic) super.getRecipeLogic();
    }

    @Override
    public void formStructure(String substructureName) {
        super.formStructure(substructureName);
        var pState = patternStates.get(substructureName);
        final int startY = getBlockPos().getY() + yOffset;
        List<MultiblockPartMachine> parts = getParts().stream()
                .filter(part -> PartAbility.EXPORT_FLUIDS.isApplicable(part.getBlockState().getBlock()))
                .filter(part -> part.getBlockPos().getY() >= startY)
                .toList();

        if (!parts.isEmpty()) {
            // Loop from controller y + offset -> the highest output hatch
            int maxY = parts.get(parts.size() - 1).getBlockPos().getY();
            fluidOutputs = new ObjectArrayList<>(maxY - startY);
            int outputIndex = 0;
            for (int y = startY; y <= maxY; ++y) {
                if (parts.size() <= outputIndex) {
                    fluidOutputs.add(VOID);
                    continue;
                }

                var part = parts.get(outputIndex);
                if (part.getBlockPos().getY() == y) {
                    var handler = part.getRecipeHandlers().get(0).getCapability(FluidRecipeCapability.CAP)
                            .stream()
                            .filter(FluidInventory.class::isInstance)
                            .findFirst()
                            .<ResourceHandler<FluidResource>>map(FluidInventory.class::cast)
                            .orElse(VOID);
                    addOutput(handler);
                    outputIndex++;
                } else if (part.getBlockPos().getY() > y) {
                    fluidOutputs.add(VOID);
                } else {
                    BlockPos p = part.getBlockPos();
                    pState.setError(new PatternStringError(Component.translatable(
                            "gtceu.predicate_error.distillery.unexpected_hatch", p.getX(), p.getY(), p.getZ())).pos(p));
                    // GTCEu.LOGGER.error(
                    // "The Distillation Tower at {} has a fluid export hatch with an unexpected Y position",
                    // getBlockPos());
                    invalidateStructure(substructureName);
                    return;
                }
            }
        } else {
            pState.setError(
                    new PatternStringError(Component.translatable("gtceu.predicate_error.distillery.missing_outputs")));
            invalidateStructure(substructureName);
        }
    }

    private void addOutput(ResourceHandler<FluidResource> handler) {
        fluidOutputs.add(handler);
        if (firstValid == null && handler != VOID) firstValid = handler;
    }

    @Override
    public void invalidateStructure(String name) {
        fluidOutputs = null;
        firstValid = null;
        super.invalidateStructure(name);
    }

    @Override
    public int limitFluidParallel(GTRecipe recipe, int multiplier, boolean tick) {
        int minMultiplier = 0;
        int maxMultiplier = multiplier;

        var contents = (tick ? recipe.tickInputs : recipe.inputs).get(FluidRecipeCapability.CAP);
        if (contents == null || contents.isEmpty()) return multiplier;

        int maxAmount = contents.stream()
                .map(Content::content)
                .map(FluidRecipeCapability.CAP::of)
                .filter(i -> !i.ingredient().hasNoFluids())
                .mapToInt(
                        (i -> i.ingredient() instanceof IRangedIngredient ranged ? (ranged).getMaxRoll() : i.amount()))
                .max()
                .orElse(0);

        if (maxAmount == 0) return multiplier;
        if (multiplier > Integer.MAX_VALUE / maxAmount) {
            maxMultiplier = multiplier = Integer.MAX_VALUE / maxAmount;
        }

        while (minMultiplier != maxMultiplier) {
            GTRecipe copy = modifyOutputs(recipe, ContentModifier.multiplier(multiplier));
            boolean filled = getRecipeLogic().applyFluidOutputs(copy, true, getVoidingMode());
            int[] bin = ParallelLogic.adjustMultiplier(filled, minMultiplier, multiplier, maxMultiplier);
            minMultiplier = bin[0];
            multiplier = bin[1];
            maxMultiplier = bin[2];
        }
        return multiplier;
    }

    private static GTRecipe modifyOutputs(GTRecipe recipe, ContentModifier cm) {
        return new GTRecipe(recipe.recipeType, recipe.id, recipe.inputs, cm.applyContents(recipe.outputs),
                recipe.tickInputs, cm.applyContents(recipe.tickOutputs), recipe.inputChanceLogics,
                recipe.outputChanceLogics,
                recipe.tickInputChanceLogics, recipe.tickOutputChanceLogics, recipe.conditions,
                recipe.ingredientActions,
                recipe.data, recipe.duration, recipe.recipeCategory, recipe.groupColor, recipe.keepSpoilingProgress);
    }

    public static class DistillationTowerLogic extends RecipeLogic {

        @Nullable
        @SaveField
        @SyncToClient
        GTRecipe workingRecipe = null;

        public DistillationTowerLogic() {
            super();
        }

        @Override
        public DistillationTowerMachine getMachine() {
            return (DistillationTowerMachine) super.getMachine();
        }

        // Copy of lastRecipe with fluid outputs trimmed, for output displays like Jade or GUI text
        @Override
        public @Nullable GTRecipe getLastRecipe() {
            return workingRecipe;
        }

        @Override
        protected ActionResult matchRecipe(GTRecipe recipe) {
            var match = matchDTRecipe(recipe);
            if (!match.isSuccess()) return match;

            return RecipeHelper.matchTickRecipe(getMachine(), recipe);
        }

        @Override
        protected void handleSearchingRecipes(Iterator<GTRecipe> matches) {
            workingRecipe = null;
            super.handleSearchingRecipes(matches);
        }

        private ActionResult matchDTRecipe(GTRecipe recipe) {
            var result = RecipeHelper.handleRecipe(getMachine(), recipe, IO.IN, recipe.inputs,
                    Collections.emptyMap(), false, true);
            if (!result.isSuccess()) return result;
            return checkOutputSpace(recipe);
        }

        // A free tank on another floor cannot receive a blocked cut.
        @Override
        protected ActionResult checkOutputSpace(GTRecipe recipe) {
            var items = recipe.getOutputContents(ItemRecipeCapability.CAP);
            if (!items.isEmpty()) {
                Map<RecipeCapability<?>, List<Content>> out = Map.of(ItemRecipeCapability.CAP, items);
                var result = RecipeHelper.handleRecipe(getMachine(), recipe, IO.OUT, out, Collections.emptyMap(), false,
                        true);
                if (!result.isSuccess()) return result;
            }

            if (!applyFluidOutputs(recipe, true, getMachine().getVoidingMode())) {
                return ActionResult.fail(FormattingUtil.labeled("gtceu.recipe_logic.insufficient_out",
                        FluidRecipeCapability.CAP.getName()), FluidRecipeCapability.CAP, IO.OUT);
            }

            return ActionResult.SUCCESS;
        }

        private void updateWorkingRecipe(GTRecipe recipe) {
            if (recipe.recipeType == GTRecipeTypes.DISTILLERY_RECIPES.value()) {
                this.workingRecipe = recipe;
                syncDataHolder.markClientSyncFieldDirty("workingRecipe");
                return;
            }

            this.workingRecipe = recipe.copy();
            var contents = recipe.getOutputContents(FluidRecipeCapability.CAP);
            var outputs = getMachine().getFluidOutputs();
            List<Content> trimmed = new ArrayList<>(12);
            for (int i = 0; i < Math.min(contents.size(), outputs.size()); ++i) {
                if (outputs.get(i) != VOID) trimmed.add(contents.get(i));
            }
            this.workingRecipe.outputs.put(FluidRecipeCapability.CAP, trimmed);
            syncDataHolder.markClientSyncFieldDirty("workingRecipe");
        }

        @Override
        protected ActionResult handleRecipeIO(GTRecipe recipe, IO io) {
            if (io != IO.OUT) {
                var handleIO = super.handleRecipeIO(recipe, io);
                if (handleIO.isSuccess()) {
                    updateWorkingRecipe(recipe);
                } else {
                    this.workingRecipe = null;
                }
                return handleIO;
            }

            var items = recipe.getOutputContents(ItemRecipeCapability.CAP);
            if (!items.isEmpty()) {
                Map<RecipeCapability<?>, List<Content>> out = Map.of(ItemRecipeCapability.CAP, items);
                RecipeHelper.handleRecipe(getMachine(), recipe, io, out, chanceCaches, false, false);
            }

            if (applyFluidOutputs(recipe, false, getMachine().getVoidingMode())) {
                workingRecipe = null;
                return ActionResult.SUCCESS;
            }

            return ActionResult.fail(FormattingUtil.labeled("gtceu.recipe_logic.insufficient_out",
                    FluidRecipeCapability.CAP.getName()), FluidRecipeCapability.CAP, IO.OUT);
        }

        private boolean applyFluidOutputs(GTRecipe recipe, boolean simulate, VoidingMode voidMode) {
            var fluids = recipe.getOutputContents(FluidRecipeCapability.CAP)
                    .stream()
                    .map(Content::content)
                    .map(FluidRecipeCapability.CAP::of)
                    .toList();

            try (var tx = Transaction.openRoot()) {
                if (recipe.recipeType == GTRecipeTypes.DISTILLERY_RECIPES.value()) {
                    var handler = getMachine().getFirstValid();
                    if (handler == null || !insertFraction(handler, fluids.getFirst().getFluids()[0], tx)) return false;
                } else {
                    var outputs = getMachine().getFluidOutputs();
                    boolean voidExcess = voidMode.canVoid(FluidRecipeCapability.CAP);
                    boolean reserved = requiresOutputSpace(recipe) && !voidExcess;
                    if (reserved && outputs.size() < fluids.size()) return false;
                    // Include every layer in the trial, so a full hatch cannot leave earlier fractions behind.
                    for (int i = 0; i < Math.min(fluids.size(), outputs.size()); ++i) {
                        var handler = outputs.get(i);
                        if (reserved && handler == VOID) return false;
                        if (!insertFraction(handler, fluids.get(i).getFluids()[0], tx) && !voidExcess) return false;
                    }
                }
                if (!simulate) tx.commit();
                return true;
            }
        }

        private static boolean insertFraction(ResourceHandler<FluidResource> handler, FluidStack fluid,
                                              TransactionContext tx) {
            if (fluid.isEmpty()) return true;
            if (handler instanceof NotifiableFluidTank tank) handler = tank.internalStorage();
            return handler.insert(FluidResource.of(fluid), fluid.getAmount(), tx) == fluid.getAmount();
        }
    }
}
