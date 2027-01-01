package com.gregtechceu.gtceu.api.machine.trait.notifiable;

import com.gregtechceu.gtceu.api.capability.CachedCapability;
import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderFluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.api.transfer.fluid.FluidInventory;
import com.gregtechceu.gtceu.api.transfer.resource.StackTransfer;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import lombok.Getter;
import lombok.experimental.ExtensionMethod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

@ExtensionMethod(SizedIngredientExtensions.class)
public class NotifiableFluidTank extends NotifiableRecipeHandlerTrait<SizedFluidIngredient>
                                 implements ICapabilityTrait, FluidInventory {

    @Getter
    public final IO handlerIO;
    @Getter
    public final IO capabilityIO;
    @SaveField
    @Getter
    protected CustomFluidTank[] storages;
    @Getter
    protected boolean allowSameFluids; // Can different tanks be filled with the same fluid. It should be determined
                                       // while creating tanks.
    private @Nullable Boolean isEmpty;

    @Getter
    protected Predicate<FluidStack> filter = f -> true;

    public NotifiableFluidTank(int slots, int capacity, IO io, IO capabilityIO) {
        super();
        this.handlerIO = io;
        this.storages = new CustomFluidTank[slots];
        this.capabilityIO = capabilityIO;
        for (int i = 0; i < this.storages.length; i++) {
            this.storages[i] = new CustomFluidTank(capacity);
            this.storages[i].setOnContentsChanged(this::onContentsChanged);
        }
    }

    public NotifiableFluidTank(List<CustomFluidTank> storages, IO io, IO capabilityIO) {
        super();
        this.handlerIO = io;
        this.storages = storages.toArray(CustomFluidTank[]::new);
        this.capabilityIO = capabilityIO;
        for (CustomFluidTank storage : this.storages) {
            storage.setOnContentsChanged(this::onContentsChanged);
        }
        if (io == IO.IN) {
            this.allowSameFluids = true;
        }
    }

    public NotifiableFluidTank(int slots, int capacity, IO io) {
        this(slots, capacity, io, io);
    }

    public NotifiableFluidTank(List<CustomFluidTank> storages, IO io) {
        this(storages, io, io);
    }

    public void onContentsChanged() {
        isEmpty = null;
        notifyListeners();
    }

    @Override
    public List<SizedFluidIngredient> handleRecipeInner(IO io, @Nullable GTRecipe recipe,
                                                        List<SizedFluidIngredient> left,
                                                        boolean simulate) {
        if (io != handlerIO) return left;
        return transfer(io, recipe, left, simulate);
    }

    /** A controller can use a dedicated output as the next job's feed without changing its external direction. */
    public List<SizedFluidIngredient> consumeOutput(@Nullable GTRecipe recipe, List<SizedFluidIngredient> left,
                                                    boolean simulate) {
        if (handlerIO != IO.OUT) return left;
        return transfer(IO.IN, recipe, left, simulate);
    }

    private List<SizedFluidIngredient> transfer(IO io, @Nullable GTRecipe recipe, List<SizedFluidIngredient> left,
                                                boolean simulate) {
        if (!recipeHandlingActive) return left;
        if (io != IO.IN && io != IO.OUT) return left;

        // Temporarily remove listeners so that we can broadcast the entire set of transactions once
        Runnable[] listeners = new Runnable[storages.length];
        for (int i = 0; i < storages.length; i++) {
            listeners[i] = storages[i].getOnContentsChanged();
            storages[i].setOnContentsChanged(() -> {});
        }
        boolean changed = false;

        // Store the FluidStack in each slot after an operation
        // Necessary for simulation since we don't actually modify the slot's contents
        // Doesn't hurt for execution, and definitely cheaper than copying the entire storage
        FluidStack[] visited = new FluidStack[storages.length];
        for (var it = left.listIterator(); it.hasNext();) {
            var ingredient = it.next();
            if (!(ingredient.ingredient() instanceof IntProviderFluidIngredient) &&
                    ingredient.ingredient().hasNoFluids()) {
                it.remove();
                continue;
            }

            FluidStack[] fluids;

            if (ingredient.ingredient() instanceof IntProviderFluidIngredient provider && simulate) {
                fluids = new FluidStack[] { provider.getMaxSizeStack() };
            } else {
                fluids = ingredient.getFluids();
            }
            if (fluids.length == 0 || fluids[0].isEmpty()) {
                it.remove();
                continue;
            }
            int amount = fluids[0].getAmount();

            if (io == IO.OUT && !allowSameFluids) {
                CustomFluidTank existing = null;
                int tank = 0;
                for (int i = 0; i < storages.length; ++i) {
                    var storage = storages[i];
                    FluidStack current = visited[i] == null ? storage.getFluid() : visited[i];
                    if (!current.isEmpty() && FluidStack.isSameFluidSameComponents(current, fluids[0])) {
                        existing = storage;
                        tank = i;
                        break;
                    }
                }
                if (existing != null) {
                    int count = visited[tank] == null ? existing.getFluidAmount() : visited[tank].getAmount();
                    int space = Math.max(0, existing.getCapacity() - count);
                    FluidStack output = fluids[0].copyWithAmount(Math.min(amount, space));
                    int filled = space == 0 ? 0 : existing.fill(output, simulate);
                    if (filled > 0) {
                        visited[tank] = output.copyWithAmount(count + filled);
                        changed = true;
                    }
                    amount -= filled;

                    if (amount > 0) it.set(ingredient.copyWithAmount(amount));
                    else it.remove();
                    // Continue to next ingredient regardless of if we filled this ingredient completely
                    continue;
                }
            }

            for (int tank = 0; tank < storages.length; ++tank) {
                FluidStack current = visited[tank] == null ? getFluidInTank(tank) : visited[tank];
                int count = current.getAmount();

                if (io == IO.IN) {
                    if (current.isEmpty()) continue;
                    if (ingredient.ingredient().test(current)) {
                        var drained = storages[tank].drain(Math.min(count, amount), simulate);
                        if (!drained.isEmpty()) {
                            visited[tank] = drained.copyWithAmount(count - drained.getAmount());
                            changed = true;
                            if (!simulate) {
                                FluidStack copied = drained.copy();
                                if (getMachine() instanceof MultiblockPartMachine partMachine) {
                                    for (MultiblockControllerMachine controller : partMachine.getControllers()) {
                                        RecipeLogic logic = controller.getTrait(RecipeLogic.class);
                                        if (logic != null && logic.getStartingRecipe() == recipe) {
                                            logic.getConsumedInputs().addConsumedInput(FluidRecipeCapability.CAP,
                                                    SizedIngredientExtensions.sizedOf(copied));
                                        }
                                    }
                                } else {
                                    getMachine().getTraitOptional(RecipeLogic.class)
                                            .map(RecipeLogic::getConsumedInputs)
                                            .ifPresent(inputs -> inputs.addConsumedInput(FluidRecipeCapability.CAP,
                                                    SizedIngredientExtensions.sizedOf(copied)));
                                }
                            }
                        }
                        amount -= drained.getAmount();
                    }
                } else { // IO.OUT && allow same fluids
                    FluidStack output = fluids[0].copy();
                    if (recipe != null) recipe.mutateOutput(output);
                    output.setAmount(amount);
                    if (visited[tank] == null || FluidStack.isSameFluidSameComponents(visited[tank], output)) {
                        if (count < storages[tank].getCapacity()) {
                            output.setAmount(Math.min(amount, storages[tank].getCapacity() - count));
                            int filled = storages[tank].fill(output, simulate);
                            if (filled > 0) {
                                visited[tank] = output.copyWithAmount(count + filled);
                                changed = true;
                                amount -= filled;

                                if (!allowSameFluids) {
                                    if (amount <= 0) it.remove();
                                    break;
                                }
                            }
                        }
                    }
                }

                if (amount <= 0) {
                    it.remove();
                    break;
                }
            }
            // Modify ingredient if we didn't finish it off
            if (amount > 0) {
                it.set(ingredient.copyWithAmount(amount));
            }
        }

        for (int i = 0; i < storages.length; i++) {
            storages[i].setOnContentsChanged(listeners[i]);
            if (changed && !simulate) listeners[i].run();
        }

        return left;
    }

    public NotifiableFluidTank setFilter(Predicate<FluidStack> filter) {
        this.filter = filter;
        for (CustomFluidTank storage : storages) {
            storage.setValidator(filter);
        }
        return this;
    }

    @Override
    public RecipeCapability<SizedFluidIngredient> getCapability() {
        return FluidRecipeCapability.CAP;
    }

    public int getTanks() {
        return storages.length;
    }

    @Override
    public int getSize() {
        return getTanks();
    }

    @Override
    public List<Object> getContents() {
        if (!recipeHandlingActive) return new ArrayList<>();
        List<FluidStack> ingredients = new ArrayList<>();
        for (int i = 0; i < getTanks(); ++i) {
            FluidStack stack = getFluidInTank(i);
            if (!stack.isEmpty()) {
                ingredients.add(stack);
            }
        }
        return new ArrayList<>(ingredients);
    }

    @Override
    public double getTotalContentAmount() {
        if (!recipeHandlingActive) return 0;
        long amount = 0;
        for (int i = 0; i < getTanks(); ++i) {
            FluidStack stack = getFluidInTank(i);
            if (!stack.isEmpty()) {
                amount += stack.getAmount();
            }
        }
        return amount;
    }

    public boolean isEmpty() {
        if (isEmpty == null) {
            isEmpty = true;
            for (CustomFluidTank storage : storages) {
                if (!storage.getFluid().isEmpty()) {
                    isEmpty = false;
                    break;
                }
            }
        }
        return isEmpty;
    }

    // the neighbours this handler moves contents to or from, by side, kept between transfers
    private final @Nullable CachedCapability<ResourceHandler<FluidResource>>[] neighbours = new CachedCapability[6];

    private @Nullable ResourceHandler<FluidResource> adjacent(Level level, BlockPos pos, Direction facing) {
        var cached = neighbours[facing.ordinal()];
        if (cached == null || !cached.matches(level, pos.relative(facing), facing.getOpposite())) {
            cached = CachedCapability.adjacentFluids(level, pos, facing, () -> !getMachine().isRemoved());
            neighbours[facing.ordinal()] = cached;
        }
        return cached.get();
    }

    public void exportToNearby(Direction... facings) {
        if (isEmpty()) return;
        var level = getMachine().getLevel();
        var pos = getMachine().getBlockPos();
        for (Direction facing : facings) {
            var filter = getMachine().getFluidCapFilter(facing, IO.OUT);
            var adj = adjacent(level, pos, facing);
            if (adj != null) GTTransferUtils.transferFluidsFiltered(this, adj, filter);
        }
    }

    public void importFromNearby(Direction... facings) {
        var level = getMachine().getLevel();
        var pos = getMachine().getBlockPos();
        for (Direction facing : facings) {
            var filter = getMachine().getFluidCapFilter(facing, IO.IN);
            var adj = adjacent(level, pos, facing);
            if (adj != null) GTTransferUtils.transferFluidsFiltered(adj, this, filter);
        }
    }

    //////////////////////////////////////
    // ******* Capability ********//
    //////////////////////////////////////
    @Override
    public FluidStack getFluidInTank(int tank) {
        return storages[tank].getFluid();
    }

    @Override
    public void setFluidInTank(int tank, @NotNull FluidStack fluidStack) {
        storages[tank].setFluid(fluidStack);
    }

    @Override
    public int getTankCapacity(int tank) {
        return storages[tank].getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return storages[tank].isFluidValid(stack);
    }

    @Override
    public int size() {
        return getTanks();
    }

    @Override
    public FluidResource getResource(int tank) {
        return FluidResource.of(getFluidInTank(tank));
    }

    @Override
    public long getAmountAsLong(int tank) {
        return getFluidInTank(tank).getAmount();
    }

    @Override
    public long getCapacityAsLong(int tank, FluidResource resource) {
        return getTankCapacity(tank);
    }

    @Override
    public boolean isValid(int tank, FluidResource resource) {
        return resource.isEmpty() || isFluidValid(tank, resource.toStack(1));
    }

    @Override
    public void set(int tank, FluidResource resource, int amount) {
        setFluidInTank(tank, resource.toStack(amount));
    }

    @Override
    public int insert(int tank, FluidResource resource, int amount, TransactionContext tx) {
        return canCapInput() && supportsFill(tank) ? internal.insert(tank, resource, amount, tx) : 0;
    }

    @Override
    public int extract(int tank, FluidResource resource, int amount, TransactionContext tx) {
        return canCapOutput() && supportsDrain(tank) ? internal.extract(tank, resource, amount, tx) : 0;
    }

    /** Machine recipes share the actual tank journals but bypass front-face restrictions. */
    private final ResourceHandler<FluidResource> internal = new ResourceHandler<>() {

        @Override
        public int size() {
            return getTanks();
        }

        @Override
        public FluidResource getResource(int tank) {
            return NotifiableFluidTank.this.getResource(tank);
        }

        @Override
        public long getAmountAsLong(int tank) {
            return NotifiableFluidTank.this.getAmountAsLong(tank);
        }

        @Override
        public long getCapacityAsLong(int tank, FluidResource resource) {
            return NotifiableFluidTank.this.getCapacityAsLong(tank, resource);
        }

        @Override
        public boolean isValid(int tank, FluidResource resource) {
            return NotifiableFluidTank.this.isValid(tank, resource);
        }

        @Override
        public int insert(int tank, FluidResource resource, int amount, TransactionContext tx) {
            if (!allowSameFluids && getResource(tank).isEmpty() && ResourceHandlerUtil.contains(this, resource)) {
                return 0;
            }
            return storages[tank].insert(0, resource, amount, tx);
        }

        @Override
        public int extract(int tank, FluidResource resource, int amount, TransactionContext tx) {
            return storages[tank].extract(0, resource, amount, tx);
        }
    };

    public ResourceHandler<FluidResource> internalStorage() {
        return internal;
    }

    public int fillInternal(FluidStack resource, boolean simulate) {
        return StackTransfer.fill(internalStorage(), resource, simulate);
    }

    public FluidStack drainInternal(FluidStack resource, boolean simulate) {
        return StackTransfer.drain(internalStorage(), resource, simulate);
    }

    public FluidStack drainInternal(int maxDrain, boolean simulate) {
        return StackTransfer.drain(internalStorage(), maxDrain, simulate);
    }
}
