package com.gregtechceu.gtceu.integration.ae2.machine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IFilteredHandler;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupDistinctness;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;
import com.gregtechceu.gtceu.api.sync_system.INBTSerializable;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;
import com.gregtechceu.gtceu.common.mui.widgets.PopupPanel;
import com.gregtechceu.gtceu.utils.GTMath;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.ItemStackHashStrategy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.BaseInternalInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.*;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import appeng.crafting.pattern.EncodedPatternItem;
import appeng.helpers.patternprovider.PatternContainer;
import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.DrawableStack;
import brachy.modularui.drawable.DynamicDrawable;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.SyncHandlers;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.scroll.VerticalScrollData;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.*;
import it.unimi.dsi.fastutil.objects.Object2LongOpenCustomHashMap;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.ExtensionMethod;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jetbrains.annotations.VisibleForTesting;
import org.jspecify.annotations.NullMarked;

import java.util.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@NullMarked
@ExtensionMethod(SizedIngredientExtensions.class)
public class MEPatternBufferPartMachine extends MEBusPartMachine
                                        implements ICraftingProvider, PatternContainer, IDataStickInteractable {

    protected static final int MAX_PATTERN_COUNT = 27;
    private static final int VISIBLE_PATTERN_ROWS = 6;
    private final InternalInventory internalPatternInventory = new BaseInternalInventory() {

        @Override
        public int size() {
            return patternInventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slotIndex) {
            return patternInventory.getStackInSlot(slotIndex);
        }

        @Override
        public void setItemDirect(int slotIndex, ItemStack stack) {
            patternInventory.setStackInSlot(slotIndex, stack);
            patternInventory.onContentsChanged(slotIndex);
            onPatternChange(slotIndex);
        }
    };

    @Getter
    @SaveField
    @SyncToClient
    // Maybe an Expansion Option in the future? a bit redundant for rn. Maybe Packdevs want to add their own
    // version.
    private final CustomItemStackHandler patternInventory;

    @Getter
    @SaveField
    protected final NotifiableItemStackHandler shareInventory;

    @Getter
    @SaveField
    protected final NotifiableFluidTank shareTank;

    @SaveField
    protected final InternalSlot[] internalInventory;

    private final @Nullable IPatternDetails[] patternSlotDetails;

    @Getter
    @SyncToClient
    @SaveField
    private String customName = "";

    private boolean needPatternSync;

    @SaveField
    private final Set<BlockPos> proxies = new ObjectOpenHashSet<>();
    private final Set<MEPatternBufferProxyPartMachine> proxyMachines = new ReferenceOpenHashSet<>();

    @Nullable
    protected TickableSubscription updateSubs;

    private final List<Worker> workers = new ArrayList<>();

    @Getter
    private final AggregateItemHandler aggregateItemHandler;
    @Getter
    private final AggregateFluidHandler aggregateFluidHandler;
    @Getter
    private final RecipeHandlerList bufferRecipeHandler;
    private final List<RecipeHandlerList> bufferHandlers;

    public MEPatternBufferPartMachine(BlockEntityCreationInfo info) {
        this(info, new NotifiableItemStackHandler(9, IO.IN, IO.NONE));
    }

    protected MEPatternBufferPartMachine(BlockEntityCreationInfo info, NotifiableItemStackHandler sharedItems) {
        this(info, sharedItems, MAX_PATTERN_COUNT);
    }

    /** @param patterns installed pattern slots, and the most jobs that proxies can keep apart */
    protected MEPatternBufferPartMachine(BlockEntityCreationInfo info, NotifiableItemStackHandler sharedItems,
                                         int patterns) {
        super(info, IO.IN, new NotifiableItemStackHandler(9, IO.IN, IO.NONE));
        this.patternInventory = new CustomItemStackHandler(patterns);
        this.internalInventory = new InternalSlot[patterns];
        this.patternSlotDetails = new IPatternDetails[patterns];
        patternInventory.setOnContentsChanged(() -> getSyncDataHolder().markClientSyncFieldDirty("patternInventory"));
        this.patternInventory.setFilter(stack -> stack.getItem() instanceof EncodedPatternItem<?>);
        for (int i = 0; i < this.internalInventory.length; i++) {
            this.internalInventory[i] = new InternalSlot();
        }

        getMainNode().addService(ICraftingProvider.class, this);

        this.shareInventory = attachTrait(sharedItems);
        this.shareTank = attachTrait(new NotifiableFluidTank(9, 8 * FluidType.BUCKET_VOLUME, IO.IN, IO.NONE));
        this.aggregateItemHandler = attachTrait(new AggregateItemHandler());
        this.aggregateFluidHandler = attachTrait(new AggregateFluidHandler());
        this.bufferRecipeHandler = new BufferRecipeHandlerList();
        this.bufferHandlers = List.of(bufferRecipeHandler);
        // inventory isn't used, prevent items being inserted via e.g. hoppers and becoming inaccessible.
        this.getInventory().setFilter((ignored) -> false);
        addWorker();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) {
            for (int i = 0; i < patternInventory.getSlots(); i++) {
                patternSlotDetails[i] = decodeSlot(i);
            }
            for (var slot : internalInventory) slot.restorePattern();
            needPatternSync = true;
            syncWorkerCount();
            if (!proxies.isEmpty()) scheduleForNextServerTick(this::restoreProxies);
        }
    }

    private void restoreProxies() {
        var level = getLevel();
        if (isRemoved() || level == null) return;
        // Either end may have loaded first. Never force the other chunk to load.
        for (var pos : List.copyOf(proxies)) {
            if (!level.isLoaded(pos)) continue;
            if (MetaMachine.getMachine(level, pos) instanceof MEPatternBufferProxyPartMachine proxy &&
                    getBlockPos().equals(proxy.getBufferPos())) {
                proxy.attachBuffer(this);
            } else {
                proxies.remove(pos);
                setChanged();
            }
        }
        syncWorkerCount();
    }

    @Override
    public void onUnload() {
        // Retain the saved links and their unpaid workers across a temporary chunk unload.
        for (var proxy : List.copyOf(proxyMachines)) proxy.detachBuffer(this);
        super.onUnload();
    }

    private void syncWorkerCount() {
        int target = Mth.clamp(proxies.size() + 1, 1, internalInventory.length);
        while (workers.size() < target) {
            addWorker();
        }
        while (workers.size() > target) {
            removeLastWorker();
        }
    }

    private void addWorker() {
        int idx = workers.size();
        if (idx >= internalInventory.length) {
            return;
        }
        InternalSlot slot = internalInventory[idx];
        slot.setOnContentsChanged(this::onSlotChanged);
        workers.add(new Worker(slot));
    }

    private void removeLastWorker() {
        int last = workers.size() - 1;
        if (last < 0) return;
        Worker worker = workers.get(last);
        worker.slot.refund();
        worker.slot.setOnContentsChanged(() -> {});
        workers.remove(last);
        onSlotChanged();
    }

    private void onSlotChanged() {
        aggregateItemHandler.notifyListeners();
        aggregateFluidHandler.notifyListeners();
    }

    static boolean couldSlotMatchContents(InternalSlot slot, Map<RecipeCapability<?>, List<Object>> contents) {
        List<Object> itemContents = contents.get(ItemRecipeCapability.CAP);
        if (itemContents != null && !slot.isItemEmpty()) {
            Set<Item> itemTypes = slot.getItemTypes();
            for (Object obj : itemContents) {
                if (!(obj instanceof SizedIngredient ing) || ing.ingredient().isEmpty()) {
                    continue;
                }
                for (ItemStack stack : ing.getItems()) {
                    if (itemTypes.contains(stack.getItem())) {
                        return true;
                    }
                }
            }
        }
        List<Object> fluidContents = contents.get(FluidRecipeCapability.CAP);
        if (fluidContents != null && !slot.isFluidEmpty()) {
            Set<Fluid> fluidTypes = slot.getFluidTypes();
            for (Object obj : fluidContents) {
                if (!(obj instanceof SizedFluidIngredient ing) || ing.getFluids().length == 0 ||
                        Arrays.stream(ing.getFluids()).allMatch(FluidStack::isEmpty)) {
                    continue;
                }
                for (FluidStack stack : ing.getFluids()) {
                    if (fluidTypes.contains(stack.getFluid())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    static class Worker {

        final InternalSlot slot;
        final SlotItemHandler itemHandler;
        final SlotFluidHandler fluidHandler;

        Worker(InternalSlot slot) {
            this.slot = slot;
            this.itemHandler = new SlotItemHandler(slot);
            this.fluidHandler = new SlotFluidHandler(slot);
        }
    }

    static class SlotItemHandler implements IRecipeHandler<SizedIngredient> {

        private final InternalSlot slot;

        SlotItemHandler(InternalSlot slot) {
            this.slot = slot;
        }

        @Override
        public List<SizedIngredient> handleRecipeInner(IO io, GTRecipe recipe, List<SizedIngredient> left,
                                                       boolean simulate) {
            if (io != IO.IN || slot.isItemEmpty()) {
                return left;
            }
            return slot.handleItemInternal(left, simulate);
        }

        @Override
        public List<Object> getContents() {
            return new ArrayList<>(slot.getItems());
        }

        @Override
        public double getTotalContentAmount() {
            return slot.getItems().stream().mapToLong(ItemStack::getCount).sum();
        }

        @Override
        public RecipeCapability<SizedIngredient> getCapability() {
            return ItemRecipeCapability.CAP;
        }

        @Override
        public boolean isDistinct() {
            return true;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }

    static class SlotFluidHandler implements IRecipeHandler<SizedFluidIngredient> {

        private final InternalSlot slot;

        SlotFluidHandler(InternalSlot slot) {
            this.slot = slot;
        }

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(IO io, GTRecipe recipe, List<SizedFluidIngredient> left,
                                                            boolean simulate) {
            if (io != IO.IN || slot.isFluidEmpty()) return left;
            return slot.handleFluidInternal(left, simulate);
        }

        @Override
        public List<Object> getContents() {
            return new ArrayList<>(slot.getFluids());
        }

        @Override
        public double getTotalContentAmount() {
            return slot.getFluids().stream().mapToLong(FluidStack::getAmount).sum();
        }

        @Override
        public RecipeCapability<SizedFluidIngredient> getCapability() {
            return FluidRecipeCapability.CAP;
        }

        @Override
        public boolean isDistinct() {
            return true;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }

    @Getter
    class AggregateItemHandler extends NotifiableRecipeHandlerTrait<SizedIngredient> {

        private final RecipeCapability<SizedIngredient> capability = ItemRecipeCapability.CAP;
        private final IO handlerIO = IO.IN;
        private final boolean isDistinct = true;

        @Override
        public List<SizedIngredient> handleRecipeInner(IO io, GTRecipe recipe, List<SizedIngredient> left,
                                                       boolean simulate) {
            return left;
        }

        @Override
        public List<Object> getContents() {
            List<Object> contents = new ArrayList<>();
            for (Worker worker : workers) {
                if (worker.slot.queued()) contents.addAll(worker.slot.getItems());
            }
            return contents;
        }

        @Override
        public double getTotalContentAmount() {
            double sum = 0;
            for (Worker worker : workers) {
                if (worker.slot.queued()) sum += worker.slot.getItems().stream().mapToLong(ItemStack::getCount).sum();
            }
            return sum;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }

    @Getter
    class AggregateFluidHandler extends NotifiableRecipeHandlerTrait<SizedFluidIngredient> {

        private final RecipeCapability<SizedFluidIngredient> capability = FluidRecipeCapability.CAP;
        private final IO handlerIO = IO.IN;
        private final boolean isDistinct = true;

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(IO io, GTRecipe recipe, List<SizedFluidIngredient> left,
                                                            boolean simulate) {
            return left;
        }

        @Override
        public List<Object> getContents() {
            List<Object> contents = new ArrayList<>();
            for (Worker worker : workers) {
                if (worker.slot.queued()) contents.addAll(worker.slot.getFluids());
            }
            return contents;
        }

        @Override
        public double getTotalContentAmount() {
            double sum = 0;
            for (Worker worker : workers) {
                if (worker.slot.queued()) sum += worker.slot.getFluids().stream().mapToLong(FluidStack::getAmount).sum();
            }
            return sum;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }

    class BufferRecipeHandlerList extends RecipeHandlerList {

        BufferRecipeHandlerList() {
            super(IO.IN);
            addHandlers(getCircuitSlot(), getShareInventory(), getShareTank(), aggregateItemHandler,
                    aggregateFluidHandler);
            setGroup(RecipeHandlerGroupDistinctness.BUS_DISTINCT);
        }

        @Override
        public Map<RecipeCapability<?>, List<Object>> handleRecipe(IO io, GTRecipe recipe,
                                                                   Map<RecipeCapability<?>, List<Object>> contents,
                                                                   boolean simulate) {
            return io == IO.IN ? handleInput(recipe, contents, simulate, false) : contents;
        }

        @Override
        public Map<RecipeCapability<?>, List<Object>> handleOrderedInput(GTRecipe recipe,
                                                                        Map<RecipeCapability<?>, List<Object>> contents,
                                                                        boolean simulate) {
            return handleInput(recipe, contents, simulate, true);
        }

        @Override
        public int orderedRuns(GTRecipe recipe) {
            int runs = 0;
            for (var worker : workers) {
                var slot = worker.slot;
                if (!slot.queued()) continue;
                // An order may leave bulk feeds and selectors to the shared slots. The aggregate
                // search inventory also contains other workers' stock, which this worker cannot use.
                int upper = ProcessingOrder.runs(slot.pattern, recipe, slot);
                if (upper <= runs) continue;
                if (canPay(worker, recipe, upper)) {
                    runs = upper;
                    continue;
                }
                // A large request can span many machine cycles. Find the payable prefix without
                // iterating every copy, and skip an ineligible worker with a single lower-bound test.
                if (upper - runs == 1 || !canPay(worker, recipe, runs + 1)) continue;
                runs++;
                while (upper - runs > 1) {
                    int middle = runs + (upper - runs) / 2;
                    if (canPay(worker, recipe, middle)) runs = middle;
                    else upper = middle;
                }
            }
            return runs;
        }

        private boolean canPay(Worker worker, GTRecipe recipe, int copies) {
            return consumeWorker(worker, recipe, requiredInputs(recipe, copies), true, true).isEmpty();
        }

        private static Map<RecipeCapability<?>, List<Object>> requiredInputs(GTRecipe recipe, int copies) {
            var required = new Reference2ObjectOpenHashMap<RecipeCapability<?>, List<Object>>();
            var modifier = ContentModifier.multiplier(copies);
            for (var entry : recipe.inputs.entrySet()) {
                var cap = entry.getKey();
                if (!cap.doMatchInRecipe() || entry.getValue().isEmpty()) continue;
                var rows = new ArrayList<>(entry.getValue().size());
                for (var content : entry.getValue()) {
                    rows.add(copies == 1 ? content.content() : content.copy(cap, modifier).content());
                }
                required.put(cap, rows);
            }
            return required;
        }

        private Map<RecipeCapability<?>, List<Object>> handleInput(GTRecipe recipe,
                                                                  Map<RecipeCapability<?>, List<Object>> contents,
                                                                  boolean simulate, boolean ordered) {
            if (contents.isEmpty()) return contents;

            // RecipeRunner strips retained inputs from the consuming pass. Repeat its full match
            // before selecting the worker, then spend only the rows that actually cost ingredients.
            var required = ordered && !simulate ? requiredInputs(recipe, 1) : contents;
            for (Worker worker : workers) {
                InternalSlot slot = worker.slot;
                if (!slot.queued()) {
                    continue;
                }
                if (!couldSlotMatchContents(slot, required)) {
                    continue;
                }

                if (ordered && ProcessingOrder.runs(slot.pattern, recipe, slot) == 0) continue;

                Map<RecipeCapability<?>, List<Object>> left = consumeWorker(worker, recipe, required, true, ordered);
                if (!left.isEmpty()) {
                    continue;
                }

                if (!simulate) {
                    return consumeWorker(worker, recipe, contents, false, ordered);
                }
                return left;
            }
            return contents;
        }

        private Map<RecipeCapability<?>, List<Object>> consumeWorker(Worker worker, GTRecipe recipe,
                                                                     Map<RecipeCapability<?>, List<Object>> contents,
                                                                     boolean simulate, boolean ordered) {
            var copy = new Reference2ObjectOpenHashMap<>(contents);
            for (var it = copy.reference2ObjectEntrySet().fastIterator(); it.hasNext();) {
                var entry = it.next();
                List<IRecipeHandler<?>> handlers = handlersFor(entry.getKey(), worker, ordered);
                for (var handler : handlers) {
                    if (handler.getTotalContentAmount() == 0 &&
                            !handler.getCapability().skipEmptyContentCheck()) {
                        continue;
                    }
                    var handlerLeft = handler.handleRecipe(IO.IN, recipe, entry.getValue(), simulate);
                    if (handlerLeft.isEmpty()) {
                        it.remove();
                        break;
                    } else {
                        entry.setValue(new ArrayList<>(handlerLeft));
                    }
                }
            }
            return copy;
        }

        private List<IRecipeHandler<?>> handlersFor(RecipeCapability<?> cap, Worker worker, boolean ordered) {
            // Spend the order's own ingredients first. Paying entirely from matching shared stock
            // would leave the same dispatch ready to run again.
            if (cap == ItemRecipeCapability.CAP) {
                if (ordered) return List.of(getCircuitSlot(), worker.itemHandler, getShareInventory());
                return List.of(getCircuitSlot(), getShareInventory(), worker.itemHandler);
            }
            if (cap == FluidRecipeCapability.CAP) {
                if (ordered) return List.of(worker.fluidHandler, getShareTank());
                return List.of(getShareTank(), worker.fluidHandler);
            }
            return List.of();
        }

        @Override
        public boolean isDistinct() {
            return true;
        }

        @Override
        public void setDistinct(boolean ignored, boolean notify) {}
    }

    @Override
    public @UnmodifiableView List<RecipeHandlerList> getRecipeHandlers() {
        return bufferHandlers;
    }

    @Override
    public boolean isWorkingEnabled() {
        return true;
    }

    public void setCustomName(String newName) {
        customName = newName;
        syncDataHolder.markClientSyncFieldDirty("customName");
    }

    @Override
    public void setWorkingEnabled(boolean ignored) {}

    @Override
    public boolean isDistinct() {
        return true;
    }

    @Override
    public void setDistinct(boolean ignored) {}

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        this.updateSubscription();
    }

    protected void updateSubscription() {
        if (getMainNode().isOnline()) {
            updateSubs = subscribeServerTick(updateSubs, this::update);
        } else if (updateSubs != null) {
            updateSubs.unsubscribe();
            updateSubs = null;
        }
    }

    protected void update() {
        if (needPatternSync) {
            ICraftingProvider.requestUpdate(getMainNode());
            this.needPatternSync = false;
        }
    }

    public void addProxy(MEPatternBufferProxyPartMachine proxy) {
        proxyMachines.add(proxy);
        if (proxies.add(proxy.getBlockPos())) {
            syncWorkerCount();
            setChanged();
        }
    }

    public void removeProxy(MEPatternBufferProxyPartMachine proxy) {
        proxyMachines.remove(proxy);
        if (proxies.remove(proxy.getBlockPos())) {
            syncWorkerCount();
            setChanged();
        }
    }

    void proxyUnloaded(MEPatternBufferProxyPartMachine proxy) {
        proxyMachines.remove(proxy);
    }

    @UnmodifiableView
    public Set<MEPatternBufferProxyPartMachine> getProxies() {
        return Collections.unmodifiableSet(proxyMachines);
    }

    /** Returns the ingredients of pushed jobs to the network. Those the network rejects stay here. */
    public void refundAll() {
        if (isRemoved()) return;
        for (InternalSlot slot : internalInventory) {
            slot.refund();
        }
    }

    @VisibleForTesting
    /** Apply grid preferences only to the transient copy decoded for autocrafting. */
    public static java.util.function.BiFunction<IGrid, ItemStack, ItemStack> patternResolver = (grid, stack) -> stack;

    private IPatternDetails decodeSlot(int index) {
        var stack = patternInventory.getStackInSlot(index);
        return stack.isEmpty() ? null : PatternDetailsHelper.decodePattern(patternResolver.apply(getGrid(), stack), getLevel());
    }

    public void onPatternChange(int index) {
        if (isRemote()) return;

        IPatternDetails oldPattern = patternSlotDetails[index];
        IPatternDetails newPatternDetails = decodeSlot(index);
        patternSlotDetails[index] = newPatternDetails;
        if (oldPattern != null && !oldPattern.equals(newPatternDetails) &&
                Arrays.stream(patternSlotDetails).noneMatch(oldPattern::equals)) {
            for (Worker worker : workers) {
                if (worker.slot.ownedBy(oldPattern)) {
                    worker.slot.refund();
                }
            }
        }

        needPatternSync = true;
    }

    //////////////////////////////////////
    // ********** GUI ***********//
    //////////////////////////////////////

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        IPanelHandler renamingPanelHandler = syncManager.syncedPanel("renaming", true,
                ((syncManager1, syncHandler) -> PopupPanel.createPopupPanel("renaming_panel", 110, 40)
                        .child(Flow.col()
                                .coverChildren()
                                .child(Text.lang("gtceu.gui.pattern_buffer.set_custom_name").asWidget())
                                .child(new TextFieldWidget()
                                        .size(90, 20)
                                        .value(SyncHandlers.string(() -> this.customName, this::setCustomName)
                                                .allowC2S()))
                                .margin(5))));

        IPanelHandler sharedItemsPanelHandler = syncManager.syncedPanel("shared_items", true,
                (syncManager1, panelHandler) -> {
                    SlotGroup sharedItemSlotGroup = new SlotGroup("shared_item_slots", 3, false);

                    return PopupPanel.createPopupPanel("shared_items_panel", 80, 86)
                            .child(Text.lang("gui.gtceu.share_inventory.title").asWidget().margin(4))
                            .child(new Grid()
                                    .name("shared_item_grid")
                                    .top(26)
                                    .height(18 * 3)
                                    .minElementMargin(0, 0)
                                    .minColWidth(18).minRowHeight(18)
                                    .leftRel(0.5f)
                                    .gridOfSizeWidth(9, 3, (x, y, index) -> new ItemSlot()
                                            .slot(SyncHandlers.itemSlot(shareInventory.storage, index)
                                                    .slotGroup(sharedItemSlotGroup)
                                                    .accessibility(true, true))));
                });

        IPanelHandler sharedFluidsPanelHandler = syncManager.syncedPanel("shared_fluids", true,
                (syncManager1, panelHandler) -> PopupPanel.createPopupPanel("shared_fluids_panel", 85, 86)
                        .child(Text.lang("gui.gtceu.share_tank.title").asWidget().margin(4))
                        .child(GTMuiMachineUtil.createSlotGroupFromInventory(syncManager1, shareTank,
                                "shared_fluid_slots", 9, 'F',
                                GTMuiMachineUtil.createSquareMatrix(9, 'F'))
                                .top(26)
                                .leftRel(0.5f)));

        BooleanSyncValue canRefundValue = SyncHandlers.bool(this::canRefund, b -> {});
        syncManager.syncValue("can_refund", canRefundValue);

        syncManager.registerServerSyncedAction("refundButtonPressed", packet -> refundAll());

        return MachineUIPanelBuilder.panelBuilder(this).leftConfigurators(f -> f.child(new ButtonWidget<>() // Shared
                                                                                                            // items
                                                                                                            // subpanel
                .size(18)
                .onMousePressed((context, b) -> {
                    if (b == InputConstants.MOUSE_BUTTON_LEFT) {
                        sharedItemsPanelHandler.openPanel();
                        return true;
                    }
                    return false;
                })
                .overlay(GTGuiTextures.BUTTON_ITEM_OUTPUT)
                .tooltip(new RichTooltip()
                        .addLine(Text.lang("gui.gtceu.share_inventory.desc.0"))
                        .addLine(Text.lang("gui.gtceu.share_inventory.desc.1"))))
                .child(new ButtonWidget<>() // Shared fluids subpanel
                        .size(18)
                        .onMousePressed((context, b) -> {
                            if (b == InputConstants.MOUSE_BUTTON_LEFT) {
                                sharedFluidsPanelHandler.openPanel();
                                return true;
                            }
                            return false;
                        })
                        .overlay(GTGuiTextures.BUTTON_FLUID_OUTPUT)
                        .tooltip(new RichTooltip()
                                .addLine(Text.lang("gui.gtceu.share_tank.desc.0"))
                                .addLine(Text.lang("gui.gtceu.share_inventory.desc.1"))))
                .child(new ButtonWidget<>() // Refund button
                        .size(18)
                        .onMousePressed((context, b) -> {
                            if (canRefundValue.getBoolValue() && b == InputConstants.MOUSE_BUTTON_LEFT) {
                                syncManager.callSyncedAction("refundButtonPressed");
                                return true;
                            }
                            return false;
                        })
                        .overlay(new DynamicDrawable(() -> {
                            if (canRefundValue.getBoolValue()) {
                                return GTGuiTextures.REFUND_OVERLAY
                                        .asIcon().size(16);
                            } else {
                                return new DrawableStack(GTGuiTextures.REFUND_OVERLAY,
                                        new ItemDrawable(Items.BARRIER))
                                        .asIcon().size(16);
                            }
                        }))
                        .tooltip(new RichTooltip()
                                .addLine(Text.lang("gui.gtceu.refund_all.desc"))))
                .child(new ButtonWidget<>() // Renaming button
                        .size(18)
                        .onMousePressed((context, b) -> {
                            if (b == InputConstants.MOUSE_BUTTON_LEFT) {
                                renamingPanelHandler.openPanel();
                                return true;
                            }
                            return false;
                        })
                        .overlay(Text.str("✎")
                                .asIcon()
                                .size(16))
                        .tooltip(new RichTooltip()
                                .addLine(Text.lang("gui.gtceu.rename.desc")))));
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        SlotGroup patternSlotGroup = new SlotGroup("pattern_slots", 9, 0, true);

        BooleanSyncValue isOnlineValue = new BooleanSyncValue(this::isOnline, this::setOnline);
        syncManager.syncValue("is_online", isOnlineValue);

        var flow = Flow.col().coverChildren();

        flow.child(Text.dynamic(() -> isOnlineValue.getBoolValue() ?
                Component.translatable("gtceu.gui.me_network.online") :
                Component.translatable("gtceu.gui.me_network.offline"))
                .asWidget().marginTop(2).marginBottom(4));

        int patterns = patternInventory.getSlots();
        int rows = Mth.positiveCeilDiv(patterns, 9);
        var grid = new Grid().height(18 * Math.min(rows, VISIBLE_PATTERN_ROWS));
        // Leave room for the scroll bar beside the last column.
        if (rows > VISIBLE_PATTERN_ROWS) grid.width(9 * 18 + 4).scrollable(new VerticalScrollData());
        flow.child(grid
                .minElementMargin(0, 0)
                .minColWidth(18).minRowHeight(18)
                .leftRel(0.5f)
                .gridOfSizeWidth(patterns, 9, (x, y, index) -> new ItemSlot()
                        .slot(SyncHandlers.itemSlot(patternInventory, index)
                                .slotGroup(patternSlotGroup)
                                .accessibility(true, true)
                                .filter(stack -> stack.getItem() instanceof EncodedPatternItem)
                                .changeListener((i, o, c, init) -> onPatternChange(index)))
                        .background(GTGuiTextures.SLOT, GTGuiTextures.PATTERN_OVERLAY)));

        mainWidget.child(flow.center());
    }

    public boolean canRefund() {
        return Arrays.stream(internalInventory).anyMatch(slot -> !slot.isEmpty());
    }

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        ArrayList<IPatternDetails> result = new ArrayList<>();
        for (IPatternDetails p : patternSlotDetails) {
            if (p != null) result.add(p);
        }
        return result;
    }

    /** A template-aware hatch may advertise several concrete patterns for one installed pattern. */
    protected boolean matchesPattern(IPatternDetails installed, IPatternDetails requested) {
        return installed.equals(requested);
    }

    private @Nullable IPatternDetails installedTemplate(IPatternDetails patternDetails, @Nullable AEItemKey owner) {
        for (IPatternDetails p : patternSlotDetails) {
            if (p != null && (owner == null || owner.equals(p.getDefinition())) &&
                    matchesPattern(p, patternDetails)) return p;
        }
        return null;
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
        if (isRemoved() || !isFormed() || !getMainNode().isActive() || !checkInput(inputHolder)) {
            return false;
        }
        var template = installedTemplate(patternDetails, null);
        if (template == null) return false;
        Worker free = null;
        for (Worker worker : workers) {
            if (patternDetails.equals(worker.slot.pattern) && worker.slot.ownedBy(template)) {
                worker.slot.enqueue(template, patternDetails, inputHolder);
                return true;
            }
            if (free == null && worker.slot.isEmpty()) free = worker;
        }
        if (free != null) {
            free.slot.enqueue(template, patternDetails, inputHolder);
            return true;
        }
        return false;
    }

    @Override
    public boolean isBusy() {
        return false;
    }

    private boolean checkInput(KeyCounter[] inputHolder) {
        for (KeyCounter input : inputHolder) {
            var illegal = input.keySet().stream()
                    .map(AEKey::getType)
                    .map(AEKeyType::getId)
                    .anyMatch(id -> !id.equals(AEKeyType.items().getId()) && !id.equals(AEKeyType.fluids().getId()));
            if (illegal) return false;
        }
        return true;
    }

    @Override
    public @Nullable IGrid getGrid() {
        return getMainNode().getGrid();
    }

    @Override
    public InternalInventory getTerminalPatternInventory() {
        return internalPatternInventory;
    }

    @Override
    public PatternContainerGroup getTerminalGroup() {
        // Has controller
        if (isFormed()) {
            MultiblockControllerMachine controller = getControllers().first();
            MultiblockMachineDefinition controllerDefinition = controller.getDefinition();
            // has customName
            if (!customName.isEmpty()) {
                return new PatternContainerGroup(
                        AEItemKey.of(controllerDefinition.asStack()),
                        Component.literal(customName),
                        Collections.emptyList());
            } else {
                ItemStack circuitStack = circuitSlot.isEnabled() ? circuitSlot.storage.getStackInSlot(0) :
                        ItemStack.EMPTY;
                int circuitConfiguration = circuitStack.isEmpty() ? -1 :
                        IntCircuitBehaviour.getCircuitConfiguration(circuitStack);

                Component groupName = circuitConfiguration != -1 ?
                        Component.translatable("gtceu.machine.me_pattern_buffer.group",
                                Component.translatable(controllerDefinition.getDescriptionId()),
                                circuitConfiguration) :
                        Component.translatable(controllerDefinition.getDescriptionId());

                return new PatternContainerGroup(
                        AEItemKey.of(controllerDefinition.asStack()), groupName, Collections.emptyList());
            }
        } else {
            if (!customName.isEmpty()) {
                return new PatternContainerGroup(
                        AEItemKey.of(GTAEMachines.ME_PATTERN_BUFFER),
                        Component.literal(customName),
                        Collections.emptyList());
            } else {
                return new PatternContainerGroup(
                        AEItemKey.of(GTAEMachines.ME_PATTERN_BUFFER),
                        GTUtil.itemName(GTAEMachines.ME_PATTERN_BUFFER.asItem()),
                        Collections.emptyList());
            }
        }
    }

    @Override
    public void onMachineDestroyed() {
        patternInventory.dropInventoryInWorld(getLevel(), getBlockPos());
        shareInventory.dropInventoryInWorld();
    }

    @Override
    public InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        dataStick.set(GTDataComponents.DATA_COPY_POS, getBlockPos());
        return InteractionResult.SUCCESS;
    }

    public record BufferData(Object2LongMap<ItemStack> items, Object2LongMap<FluidStack> fluids) {}

    // AEFluidKey.toStack creates a new stack for every lookup. Match AE's component-sensitive key
    // and keep the quantity in the map value, just as we do for item stacks.
    private static final Hash.Strategy<FluidStack> FLUID_KEY = new Hash.Strategy<>() {

        @Override
        public int hashCode(@Nullable FluidStack stack) {
            return FluidStack.hashFluidAndComponents(stack);
        }

        @Override
        public boolean equals(@Nullable FluidStack a, @Nullable FluidStack b) {
            return a == b || a != null && b != null && FluidStack.isSameFluidSameComponents(a, b);
        }
    };

    public BufferData mergeInternalSlots() {
        var items = new Object2LongOpenCustomHashMap<>(ItemStackHashStrategy.comparingAllButCount());
        var fluids = new Object2LongOpenCustomHashMap<>(FLUID_KEY);
        for (InternalSlot slot : internalInventory) {
            slot.itemInventory.object2LongEntrySet().fastForEach(e -> items.addTo(e.getKey(), e.getLongValue()));
            slot.fluidInventory.object2LongEntrySet().fastForEach(e -> fluids.addTo(e.getKey(), e.getLongValue()));
        }
        return new BufferData(items, fluids);
    }

    public class InternalSlot implements INBTSerializable<CompoundTag> {

        // Keep the concrete pattern with its ingredients, including expanded wildcard requests.
        // Decode after the block entity has a level. Legacy unlabelled stock remains refundable.
        private ItemStack encodedPattern = ItemStack.EMPTY;
        private @Nullable IPatternDetails pattern;
        // A disabled wildcard expansion disappears from the live advertisement. Keep its owner
        // independently so removing the template still refunds this worker, including after a reload.
        private @Nullable AEItemKey templateKey;

        private void restorePattern() {
            pattern = encodedPattern.isEmpty() ? null : PatternDetailsHelper.decodePattern(encodedPattern, getLevel());
            if (pattern != null && templateKey == null && Arrays.stream(patternSlotDetails).anyMatch(pattern::equals)) {
                templateKey = pattern.getDefinition();
            }
        }

        private boolean queued() {
            return !isRemoved() && pattern != null && installedTemplate(pattern, templateKey) != null;
        }

        private boolean ownedBy(IPatternDetails template) {
            if (pattern == null) return false;
            if (templateKey != null) return templateKey.equals(template.getDefinition());
            // Older saves carry only the concrete request.
            return template.equals(pattern) || matchesPattern(template, pattern);
        }

        long queuedAmount(AEKey key) {
            if (key instanceof AEItemKey item) return itemInventory.getLong(item.toStack());
            if (key instanceof AEFluidKey fluid) return fluidInventory.getLong(fluid.toStack(1));
            return 0;
        }

        @Getter
        @Setter
        private Runnable onContentsChanged = () -> {};

        private final Object2LongOpenCustomHashMap<ItemStack> itemInventory = new Object2LongOpenCustomHashMap<>(
                ItemStackHashStrategy.comparingAllButCount());
        private final Object2LongOpenCustomHashMap<FluidStack> fluidInventory = new Object2LongOpenCustomHashMap<>(
                FLUID_KEY);
        private @Nullable List<ItemStack> itemStacks = null;
        private @Nullable List<FluidStack> fluidStacks = null;
        private @Nullable Set<Item> cachedItemTypes = null;
        private @Nullable Set<Fluid> cachedFluidTypes = null;

        public InternalSlot() {}

        public boolean isItemEmpty() {
            return itemInventory.isEmpty();
        }

        public boolean isFluidEmpty() {
            return fluidInventory.isEmpty();
        }

        public boolean isEmpty() {
            return isItemEmpty() && isFluidEmpty();
        }

        public Set<Item> getItemTypes() {
            if (cachedItemTypes == null) {
                cachedItemTypes = new ReferenceOpenHashSet<>(itemInventory.size());
                itemInventory.keySet().forEach(s -> cachedItemTypes.add(s.getItem()));
            }
            return cachedItemTypes;
        }

        public Set<Fluid> getFluidTypes() {
            if (cachedFluidTypes == null) {
                cachedFluidTypes = new ReferenceOpenHashSet<>(fluidInventory.size());
                fluidInventory.keySet().forEach(s -> cachedFluidTypes.add(s.getFluid()));
            }
            return cachedFluidTypes;
        }

        public void onContentsChanged() {
            if (isEmpty()) {
                pattern = null;
                encodedPattern = ItemStack.EMPTY;
                templateKey = null;
            }
            if (getLevel() != null) setChanged();
            itemStacks = null;
            fluidStacks = null;
            cachedItemTypes = null;
            cachedFluidTypes = null;
            onContentsChanged.run();
        }

        private void add(AEKey what, long amount) {
            if (amount <= 0L) return;
            if (what instanceof AEItemKey itemKey) {
                var stack = itemKey.toStack();
                itemInventory.addTo(stack, amount);
            } else if (what instanceof AEFluidKey fluidKey) {
                var stack = fluidKey.toStack(1);
                fluidInventory.addTo(stack, amount);
            }
        }

        public List<ItemStack> getItems() {
            if (itemStacks == null) {
                itemStacks = new ArrayList<>();
                itemInventory.object2LongEntrySet().stream()
                        .map(e -> GTMath.splitStacks(e.getKey(), e.getLongValue()))
                        .forEach(itemStacks::addAll);
            }
            return itemStacks;
        }

        public List<FluidStack> getFluids() {
            if (fluidStacks == null) {
                fluidStacks = fluidInventory.object2LongEntrySet().stream()
                        .flatMap(e -> GTMath.splitFluidStacks(e.getKey(), e.getLongValue()).stream())
                        .collect(Collectors.toList());
            }
            return fluidStacks;
        }

        public void refund() {
            if (isEmpty()) return;
            // Detach first. An offline or full grid may reject part or all of this refund.
            pattern = null;
            encodedPattern = ItemStack.EMPTY;
            templateKey = null;
            var network = getMainNode().getGrid();
            if (network != null) {
                MEStorage networkInv = network.getStorageService().getInventory();
                var energy = network.getEnergyService();

                for (var it = itemInventory.object2LongEntrySet().iterator(); it.hasNext();) {
                    var entry = it.next();
                    var stack = entry.getKey();
                    var count = entry.getLongValue();
                    if (stack.isEmpty() || count == 0) {
                        it.remove();
                        continue;
                    }

                    var key = AEItemKey.of(stack);
                    if (key == null) continue;

                    long inserted = StorageHelper.poweredInsert(energy, networkInv, key, count, actionSource);
                    if (inserted > 0) {
                        count -= inserted;
                        if (count == 0) it.remove();
                        else entry.setValue(count);
                    }
                }

                for (var it = fluidInventory.object2LongEntrySet().iterator(); it.hasNext();) {
                    var entry = it.next();
                    var stack = entry.getKey();
                    var amount = entry.getLongValue();
                    if (stack.isEmpty() || amount == 0) {
                        it.remove();
                        continue;
                    }

                    var key = AEFluidKey.of(stack);
                    if (key == null) continue;

                    long inserted = StorageHelper.poweredInsert(energy, networkInv, key, amount, actionSource);
                    if (inserted > 0) {
                        amount -= inserted;
                        if (amount == 0) it.remove();
                        else entry.setValue(amount);
                    }
                }
            }
            onContentsChanged();
        }

        public void pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
            var template = installedTemplate(patternDetails, null);
            if (template != null) enqueue(template, patternDetails, inputHolder);
        }

        private void enqueue(IPatternDetails template, IPatternDetails patternDetails, KeyCounter[] inputHolder) {
            pattern = patternDetails;
            encodedPattern = patternDetails.getDefinition().toStack();
            templateKey = template.getDefinition();
            patternDetails.pushInputsToExternalInventory(inputHolder, this::add);
            onContentsChanged();
        }

        public List<SizedIngredient> handleItemInternal(List<SizedIngredient> left, boolean simulate) {
            boolean changed = false;
            for (var it = left.listIterator(); it.hasNext();) {
                var ingredient = it.next();
                if (ingredient.ingredient().hasNoItems()) {
                    it.remove();
                    continue;
                }

                var items = ingredient.getItems();
                if (items.length == 0 || items[0].isEmpty()) {
                    it.remove();
                    continue;
                }

                int amount = items[0].getCount();
                for (var it2 = itemInventory.object2LongEntrySet().iterator(); it2.hasNext();) {
                    var entry = it2.next();
                    var stack = entry.getKey();
                    var count = entry.getLongValue();
                    if (stack.isEmpty() || count == 0) {
                        it2.remove();
                        continue;
                    }
                    if (!ingredient.ingredient().test(stack)) continue;
                    int extracted = Math.min(GTMath.saturatedCast(count), amount);
                    if (!simulate && extracted > 0) {
                        changed = true;
                        count -= extracted;
                        if (count == 0) it2.remove();
                        else entry.setValue(count);
                    }
                    amount -= extracted;

                    if (amount <= 0) {
                        it.remove();
                        break;
                    }
                }

                if (amount > 0) {
                    it.set(ingredient.copyWithCount(amount));
                }
            }
            if (changed) onContentsChanged();
            return left;
        }

        public List<SizedFluidIngredient> handleFluidInternal(List<SizedFluidIngredient> left, boolean simulate) {
            boolean changed = false;
            for (var it = left.listIterator(); it.hasNext();) {
                var ingredient = it.next();
                if (ingredient.ingredient().hasNoFluids()) {
                    it.remove();
                    continue;
                }

                var fluids = ingredient.getFluids();
                if (fluids.length == 0 || fluids[0].isEmpty()) {
                    it.remove();
                    continue;
                }

                int amount = fluids[0].getAmount();
                for (var it2 = fluidInventory.object2LongEntrySet().iterator(); it2.hasNext();) {
                    var entry = it2.next();
                    var stack = entry.getKey();
                    var count = entry.getLongValue();
                    if (stack.isEmpty() || count == 0) {
                        it2.remove();
                        continue;
                    }
                    if (!ingredient.ingredient().test(stack)) continue;
                    int extracted = Math.min(GTMath.saturatedCast(count), amount);
                    if (!simulate && extracted > 0) {
                        changed = true;
                        count -= extracted;
                        if (count == 0) it2.remove();
                        else entry.setValue(count);
                    }
                    amount -= extracted;

                    if (amount <= 0) {
                        it.remove();
                        break;
                    }
                }

                if (amount > 0) {
                    it.set(ingredient.copyWithAmount(amount));
                }
            }

            if (changed) onContentsChanged();
            return left;
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            if (!encodedPattern.isEmpty()) tag.put("pattern", GTUtil.saveItemStack(encodedPattern, provider));
            if (templateKey != null && !templateKey.matches(encodedPattern)) {
                tag.put("template", GTUtil.saveItemStack(templateKey.toStack(), provider));
            }

            ListTag itemsTag = new ListTag();
            for (var entry : itemInventory.object2LongEntrySet()) {
                var ct = (CompoundTag) GTUtil.saveItemStack(entry.getKey(), provider);
                ct.putLong("real", entry.getLongValue());
                itemsTag.add(ct);
            }
            if (!itemsTag.isEmpty()) tag.put("inventory", itemsTag);

            ListTag fluidsTag = new ListTag();
            for (var entry : fluidInventory.object2LongEntrySet()) {
                var ct = (CompoundTag) GTUtil.saveFluidStack(entry.getKey(), provider);
                ct.putLong("real", entry.getLongValue());
                fluidsTag.add(ct);
            }
            if (!fluidsTag.isEmpty()) tag.put("fluidInventory", fluidsTag);

            return tag;
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
            itemInventory.clear();
            fluidInventory.clear();
            pattern = null;
            encodedPattern = tag.get("pattern") instanceof CompoundTag saved ?
                    GTUtil.loadItemStack(provider, saved) : ItemStack.EMPTY;
            templateKey = tag.get("template") instanceof CompoundTag owner ?
                    AEItemKey.of(GTUtil.loadItemStack(provider, owner)) : null;
            ListTag items = tag.getListOrEmpty("inventory");
            for (Tag t : items) {
                if (!(t instanceof CompoundTag ct)) continue;
                var count = ct.getLongOr("real", 0L);
                ct.remove("real");
                var stack = GTUtil.loadItemStack(provider, ct);
                if (!stack.isEmpty() && count > 0) {
                    itemInventory.put(stack, count);
                }
            }

            ListTag fluids = tag.getListOrEmpty("fluidInventory");
            for (Tag t : fluids) {
                if (!(t instanceof CompoundTag ct)) continue;
                var amount = ct.getLongOr("real", 0L);
                ct.remove("real");
                var stack = GTUtil.loadFluidStack(provider, ct);
                if (!stack.isEmpty() && amount > 0) {
                    // Older saves could store several identity-keyed stacks for the same fluid and components.
                    fluidInventory.addTo(stack, amount);
                }
            }
            onContentsChanged();
        }
    }
}
