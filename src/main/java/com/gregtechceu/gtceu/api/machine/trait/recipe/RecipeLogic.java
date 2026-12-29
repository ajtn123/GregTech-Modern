package com.gregtechceu.gtceu.api.machine.trait.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.IWorkable;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.cover.IMachineShutdownListener;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.ConsumedInputsData;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.sound.AutoReleasedSound;
import com.gregtechceu.gtceu.api.sync_system.ClassSyncData;
import com.gregtechceu.gtceu.api.sync_system.annotations.ClientFieldChangeListener;
import com.gregtechceu.gtceu.api.sync_system.annotations.RerenderOnChanged;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.api.sync_system.data_transformers.gtceu.ChanceCacheTransformer;
import com.gregtechceu.gtceu.common.cover.MachineControllerCover;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.utils.GTMath;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;

import java.util.*;
import java.util.List;

public class RecipeLogic extends MachineTrait implements IWorkable {

    public enum Status implements StringRepresentable {

        IDLE("idle"),
        WORKING("working"),
        WAITING("waiting"),
        SUSPEND("suspend");

        @Getter
        private final String serializedName;

        Status(String name) {
            this.serializedName = name;
        }
    }

    public static final EnumProperty<RecipeLogic.Status> STATUS_PROPERTY = GTMachineModelProperties.RECIPE_LOGIC_STATUS;

    public @Nullable List<GTRecipe> lastFailedMatches;

    @Getter
    @SaveField
    private double upgradeDuration = 1;
    @Getter
    @SaveField
    private double upgradeEnergy = 1;

    /**
     * GTO: the EU per tick that displays show for the running recipe. A logic that runs several recipes at once adds
     * them up.
     */
    public EnergyStack.WithIO getDisplayEUt() {
        return lastUnrolledRecipe == null ? EnergyStack.WithIO.EMPTY :
                RecipeHelper.getRealEUtWithIO(lastUnrolledRecipe);
    }

    /** Requote the next job only. Never change a job whose inputs have already been consumed. */
    public void setUpgrades(double duration, double energy) {
        if (!(duration > 0 && duration <= 1 && energy > 0 && energy <= 1))
            throw new IllegalArgumentException("Invalid machine upgrade");
        upgradeDuration = duration;
        upgradeEnergy = energy;
        markLastRecipeDirty();
        updateTickSubscription();
        getMachine().setChanged();
    }

    public GTRecipe applyUpgrades(GTRecipe recipe) {
        if (upgradeDuration == 1 && upgradeEnergy == 1) return recipe;
        var input = recipe.getInputEUt();
        if (input.isEmpty()) return recipe;
        var result = recipe.copy();
        result.duration = Math.max(1, (int) Math.ceil(recipe.duration * upgradeDuration));
        long voltage = Math.max(1, (long) Math.ceil(input.voltage() * upgradeEnergy));
        EURecipeCapability.putEUContent(result.tickInputs, input.withVoltage(voltage));
        return result;
    }

    @Getter
    @SaveField
    @SyncToClient
    private Status status = Status.IDLE;

    @SaveField
    @SyncToClient
    @RerenderOnChanged
    protected boolean isActive;

    /**
     * Why the machine isn't running: either why the in-flight recipe stalled, or
     * why the closest-matching candidate was rejected. Cleared once the machine starts working again.
     */
    @Nullable
    @Getter
    protected Component bestFailureReason;

    /** The recipe {@link #bestFailureReason} belongs to. */
    @Nullable
    @Getter
    protected GTRecipe bestFailureRecipe;

    @Getter
    protected double bestFailureScore = Double.NEGATIVE_INFINITY;
    /**
     * unsafe, it may not be found from {@link RecipeManager}. Do not index it.
     */
    @Nullable
    @Getter
    @SaveField
    protected GTRecipe lastRecipe;
    @Nullable
    @Getter
    @SaveField
    @SyncToClient
    protected GTRecipe lastUnrolledRecipe;
    /**
     * safe, it is the origin recipe before {@link IRecipeLogicMachine#fullModifyRecipe(GTRecipe)}'
     * which can be found
     * from {@link RecipeManager}.
     */
    @Nullable
    @Getter
    @SaveField
    protected GTRecipe lastOriginRecipe;
    /**
     * GTO's recipe lock: while on, the machine runs only {@link #lockedRecipe}, the first recipe it ran after the
     * lock was switched on.
     */
    @Getter
    @SaveField
    protected boolean recipeLocked;
    /** The origin recipe the lock holds, or {@code null} until the machine finds one. */
    @Nullable
    @Getter
    @SaveField
    protected GTRecipe lockedRecipe;

    // Only the exact source admitted from this lookup can be reused. Saved jobs keep their
    // paid terms, but their deserialized templates must pass a new lookup before the next charge.
    private @Nullable GTRecipe admittedSource;
    private long admittedRevision;

    @Nullable
    @Getter
    protected GTRecipe startingRecipe;

    @Getter
    @SaveField
    protected int consecutiveRecipes = 0; // Consecutive recipes that have been run

    @SaveField
    @Getter
    protected int progress;
    @Getter
    @SaveField
    protected int duration;
    @Getter(onMethod_ = @VisibleForTesting)
    protected boolean recipeDirty;
    @SaveField
    @Getter
    protected long totalContinuousRunningTime;
    protected int runAttempt = 0;
    protected int runDelay = 0;
    @SaveField
    @Getter
    @Setter
    protected boolean suspendAfterFinish = false;
    @Getter
    @SaveField(nbtKey = "chance_cache")
    protected final IdentityHashMap<RecipeCapability<?>, Object2IntMap<?>> chanceCaches = makeChanceCaches();
    protected @Nullable TickableSubscription subscription;
    protected @Nullable Object workingSound;

    /**
     * If recipe progress should decrease when machine is waiting for pertick ingredients. (e.g. lack of EU)
     */
    @Getter
    @Setter
    protected boolean regressWhenWaiting;

    /** Opt in only when a reformed machine can validate the paid job against its replacement parts. */
    @Setter
    private boolean keepPaidOnRepair;

    /**
     * Whether the recipe logic should keep subscribing tick logic when no recipe is available after one cycle.
     * if false. you should call {@link RecipeLogic#updateTickSubscription()} manually later to active recipe logic
     * again.
     */
    @Getter
    @Setter
    protected boolean keepSubscribing = true;

    /**
     * If recipe modifiers should always been applied before setting up a recipe.<br>
     * If true, recipe modifiers will always be applied, even if the previous recipe can be run again.<br>
     * If false, the previous recipe will be run again without reapplying modifiers.<br>
     * Defaults to true, so that recipes will always attempt to update OC, parallels, etc.
     */
    protected boolean alwaysTryModifyRecipe = true;

    @Getter
    @SaveField
    protected ConsumedInputsData consumedInputs = new ConsumedInputsData();

    public RecipeLogic() {
        super();
    }

    public IRecipeLogicMachine getRLMachine() {
        return (IRecipeLogicMachine) getMachine();
    }

    @Override
    protected List<Class<?>> validMachineClasses() {
        return List.of(IRecipeLogicMachine.class);
    }

    @SuppressWarnings("unused")
    @ClientFieldChangeListener(fieldName = "status")
    protected void onStatusSynced() {
        scheduleRenderUpdate();
        updateSound();
    }

    /** Called after a multiblock detaches its ports. Machines may pause paid work for repairs. */
    public void onStructureInvalidated() {
        if (!keepPaidOnRepair || isRemote() || !isActive() || lastRecipe == null) {
            resetRecipeLogic();
            return;
        }
        totalContinuousRunningTime = 0;
        markLastRecipeDirty();
        updateTickSubscription();
    }

    /** Abort the current recipe and clear its state, including any paid work held for repairs. */
    public void resetRecipeLogic() {
        recipeDirty = false;
        lastRecipe = null;
        lastUnrolledRecipe = null;
        lastOriginRecipe = null;
        admittedSource = null;
        consecutiveRecipes = 0;
        progress = 0;
        duration = 0;
        isActive = false;
        lastFailedMatches = null;
        clearFailureReason();
        if (status != Status.SUSPEND) {
            setStatus(Status.IDLE);
        }
        updateTickSubscription();
        getSyncDataHolder().resyncAllFields();
    }

    @Override
    public void onTraitAttached() {
        super.onTraitAttached();
        regressWhenWaiting = getMachine().getDefinition().isRegressWhenWaiting();
    }

    @Override
    public void onMachineLoad() {
        super.onMachineLoad();
        updateTickSubscription();
    }

    public void updateTickSubscription() {
        if (isSuspend() || !getRLMachine().isRecipeLogicAvailable()) {
            if (subscription != null) {
                subscription.unsubscribe();
                subscription = null;
            }
        } else {
            subscription = getMachine().subscribeServerTick(subscription, this::serverTick);
        }
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public void setProgressDelta(int delta) {
        setProgress(getProgress() + delta);
    }

    public double getProgressPercent() {
        return duration == 0 ? 0.0 : progress / (duration * 1.0);
    }

    /**
     * it should be called on the server side restrictively.
     */
    public RecipeManager getRecipeManager() {
        return GTCEu.getMinecraftServer().getRecipeManager();
    }

    public void serverTick() {
        if (!isSuspend()) {
            if (!isIdle() && lastRecipe != null) {
                if (progress < duration) {
                    if (runDelay > 0) {
                        runDelay--;
                    } else {
                        handleRecipeWorking();
                    }
                }
                // A callback may have aborted the job and reset both counters to zero.
                if (lastRecipe != null && !isIdle() && !isSuspend() && progress >= duration) {
                    onRecipeFinish();
                }
            } else if (lastRecipe != null) {
                findAndHandleRecipe();
            } else if (!keepSubscribing || getMachine().getOffsetTimer() % 5 == 0) {
                findAndHandleRecipe();
                if (lastFailedMatches != null) {
                    for (GTRecipe match : lastFailedMatches) {
                        if (checkMatchedRecipeAvailable(match)) break;
                    }
                }
            }
        }
        boolean unsubscribe = false;
        if (isSuspend()) {
            // Machine is paused and can unsubscribe
            unsubscribe = true;
        } else if (lastRecipe == null && isIdle() && !keepSubscribing && !recipeDirty &&
                lastFailedMatches == null) {
                    // No recipes available and the machine wants to unsubscribe until notified
                    unsubscribe = true;
                }
        if (unsubscribe && subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
    }

    protected ActionResult matchRecipe(GTRecipe recipe) {
        return RecipeHelper.matchContents(getRLMachine(), recipe);
    }

    protected ActionResult checkRecipe(GTRecipe recipe) {
        var conditionResult = RecipeHelper.checkConditions(recipe, this);
        if (!conditionResult.isSuccess()) return conditionResult;

        return matchRecipe(recipe);
    }

    public boolean checkMatchedRecipeAvailable(GTRecipe match) {
        var modified = getRLMachine().fullModifyRecipe(match);
        if (modified != null) {
            var recipeMatch = checkRecipe(modified);
            if (recipeMatch.isSuccess()) {
                setupRecipe(modified);
            } else {
                recordFailureReason(match, recipeMatch.reason(), recipeMatch.score());
            }
            if (lastRecipe != null && getStatus() == Status.WORKING) {
                lastOriginRecipe = match;
                admittedSource = match;
                admittedRevision = match.recipeType.db().revision();
                lastFailedMatches = null;
                return true;
            }
        }
        return false;
    }

    public void handleRecipeWorking() {
        assert lastRecipe != null;
        var conditionResult = RecipeHelper.checkConditions(lastRecipe, this);
        if (conditionResult.isSuccess()) {
            var handleTick = handleTickRecipe(lastRecipe);
            if (handleTick.isSuccess()) {
                setStatus(Status.WORKING);
                if (!getRLMachine().onWorking()) {
                    // Some controllers already interrupt themselves when a service fails.
                    if (lastRecipe != null && isWorking()) interruptRecipe();
                    return;
                }
                if (lastRecipe == null || !isWorking()) return;
                progress++;
                totalContinuousRunningTime++;
            } else {
                setWaiting(handleTick.reason());

                // Machine isn't getting enough power, suspend after 5 attempts.
                if (handleTick.io() == IO.IN && handleTick.capability() == EURecipeCapability.CAP) {
                    runAttempt++;
                    runAttempt = (int) GTMath.clamp(runAttempt, 0, 5);
                    if (runAttempt == 5) {
                        boolean preventPowerFail = false;
                        if (getMachine() instanceof MultiblockControllerMachine) {
                            var covers = getMachine().getCoverContainer().getCovers();
                            for (var cover : covers) {
                                if (cover instanceof MachineControllerCover mcc) {
                                    if (mcc.preventPowerFail()) {
                                        preventPowerFail = true;
                                        break;
                                    }
                                }
                            }
                        }

                        if (getMachine() instanceof MultiblockControllerMachine && !preventPowerFail) {
                            runAttempt = 0;
                            // The reason recorded by setWaiting above carries over into SUSPEND.
                            setStatus(Status.SUSPEND);
                            // GTO: lets the Advanced Machine Controller restart the machine later
                            IMachineShutdownListener.notify(getMachine());
                        }
                    }
                    runDelay = runAttempt * 60;
                }
            }
        } else {
            setWaiting(conditionResult.reason());
        }
        if (isWaiting() || isSuspend()) {
            regressRecipe();
        }
    }

    protected void regressRecipe() {
        if (progress > 0 && regressWhenWaiting) {
            this.progress = 1;
        }
    }

    /** Whether the machine offers the recipe lock; machines without real recipes, miners and drills do not. */
    public boolean supportsRecipeLock() {
        return getRLMachine().getRecipeType() != GTRecipeTypes.DUMMY_RECIPES.get();
    }

    /**
     * Switches the recipe lock. Switched on while a recipe runs, it holds that recipe; otherwise it holds the next
     * recipe the machine finds. Switched off, it forgets the recipe.
     */
    public void setRecipeLocked(boolean locked) {
        if (locked && !supportsRecipeLock()) return;
        recipeLocked = locked;
        lockedRecipe = locked ? lastOriginRecipe : null;
        markLastRecipeDirty();
        updateTickSubscription();
    }

    private boolean isLockedToCurrentType() {
        if (!recipeLocked || lockedRecipe == null) return false;
        if (lockedRecipe.recipeType == getRLMachine().getRecipeType()) return true;
        // the machine was switched to another recipe type: hold the next recipe of that type instead
        lockedRecipe = null;
        return false;
    }

    public Iterator<GTRecipe> searchRecipe() {
        return getRLMachine().getRecipeType().searchRecipe(getRLMachine(), r -> true);
    }

    private boolean currentSource(@Nullable GTRecipe source) {
        return source != null && source == admittedSource && source.recipeType == getRLMachine().getRecipeType() &&
                source.recipeType.db().revision() == admittedRevision;
    }

    /**
     * Keep a missing lock armed without falling through to a different product. Use the machine's
     * actual search so proxied and input-dependent recipes work even without a recipe manager entry.
     */
    protected @Nullable GTRecipe resolveLockedRecipe() {
        if (lockedRecipe == null || lockedRecipe.recipeType != getRLMachine().getRecipeType()) return null;
        if (currentSource(lockedRecipe)) return lockedRecipe;
        if (lockedRecipe.id == null) return null;
        var candidates = searchRecipe();
        while (candidates.hasNext()) {
            var candidate = candidates.next();
            if (lockedRecipe.id.equals(candidate.id) && candidate.recipeType == lockedRecipe.recipeType) {
                return lockedRecipe = candidate;
            }
        }
        return null;
    }

    public void findAndHandleRecipe() {
        lastFailedMatches = null;
        clearFailureReason();

        // try to execute last recipe if possible
        GTRecipe last = lastUnrolledRecipe;
        if (recipeLocked && lockedRecipe == null && lastOriginRecipe != null) lockedRecipe = lastOriginRecipe;
        if (!recipeDirty && last != null && currentSource(lastOriginRecipe) &&
                (!recipeLocked || lockedRecipe == lastOriginRecipe)) {
            var lastCheck = checkRecipe(last);
            if (lastCheck.isSuccess()) {
                lastRecipe = null;
                lastUnrolledRecipe = null;
                setupRecipe(last);
                recipeDirty = false;
                return;
            }
            recordFailureReason(last, lastCheck.reason(), Double.POSITIVE_INFINITY);
        }

        // try to find and handle a new recipe
        lastRecipe = null;
        lastUnrolledRecipe = null;
        lastOriginRecipe = null;
        if (isLockedToCurrentType()) {
            var current = resolveLockedRecipe();
            if (current != null) handleSearchingRecipes(List.of(current).iterator());
        } else {
            handleSearchingRecipes(searchRecipe());
            if (recipeLocked && lastOriginRecipe != null) lockedRecipe = lastOriginRecipe;
        }
        syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
        recipeDirty = false;
    }

    protected void handleSearchingRecipes(Iterator<GTRecipe> matches) {
        while (matches.hasNext()) {
            GTRecipe match = matches.next();

            // If a new recipe was found, cache found recipe.
            if (checkMatchedRecipeAvailable(match))
                return;

            if (!matchRecipe(match).isSuccess()) {
                continue;
            }

            // cache matching recipes.
            if (lastFailedMatches == null) {
                lastFailedMatches = new ArrayList<>();
            }
            lastFailedMatches.add(match);
        }
    }

    public ActionResult handleTickRecipe(GTRecipe recipe) {
        if (!recipe.hasTick()) return ActionResult.SUCCESS;

        var result = RecipeHelper.matchTickRecipe(getRLMachine(), recipe);
        if (!result.isSuccess()) return result;

        if (lastUnrolledRecipe == null) {
            GTCEu.LOGGER.warn("Last Displayed Recipe is null! Ingredients may roll incorrectly.");
            this.lastUnrolledRecipe = lastRecipe.copy();
            syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
            markLastRecipeDirty();
        }
        GTRecipe runningRecipe = rollTickContents(recipe);

        result = handleTickRecipeIO(runningRecipe, IO.IN);
        if (!result.isSuccess()) return result;

        result = handleTickRecipeIO(runningRecipe, IO.OUT);
        return result;
    }

    /** The last recipe with its per-tick contents rolled, kept while it cannot roll differently. */
    private @Nullable GTRecipe rolledTickRecipe, rolledTickSource, rolledTickUnrolled;

    /**
     * The recipe with its per-tick contents rolled for this tick. Without ranged per-tick contents every roll is the
     * same, so the copy is made once per running recipe instead of every tick.
     */
    private GTRecipe rollTickContents(GTRecipe recipe) {
        if (rolledTickRecipe != null && rolledTickSource == recipe && rolledTickUnrolled == lastUnrolledRecipe) {
            return rolledTickRecipe;
        }
        GTRecipe rolled = RecipeHelper.doTickPrerolls(recipe, chanceCaches, lastUnrolledRecipe);
        boolean fixed = !hasRangedContents(lastUnrolledRecipe.tickInputs) &&
                !hasRangedContents(lastUnrolledRecipe.tickOutputs);
        rolledTickRecipe = fixed ? rolled : null;
        rolledTickSource = fixed ? recipe : null;
        rolledTickUnrolled = fixed ? lastUnrolledRecipe : null;
        return rolled;
    }

    private static boolean hasRangedContents(Map<RecipeCapability<?>, List<Content>> contents) {
        for (List<Content> list : contents.values()) {
            for (Content content : list) {
                if (RecipeHelper.isRanged(content).left()) return true;
            }
        }
        return false;
    }

    public void setupRecipe(GTRecipe recipe) {
        if (!getRLMachine().beforeWorking(recipe)) {
            setStatus(Status.IDLE);
            consecutiveRecipes = 0;
            progress = 0;
            duration = 0;
            isActive = false;
            syncDataHolder.resyncAllFields();
            return;
        }
        if (lastRecipe != null && !recipe.equals(lastRecipe)) {
            chanceCaches.clear();
        }
        lastUnrolledRecipe = recipe.copy();
        syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
        GTRecipe runningRecipe = RecipeHelper.doPrerolls(recipe, chanceCaches);
        startingRecipe = runningRecipe;
        consumedInputs.clear();
        var handledIO = handleRecipeIO(runningRecipe, IO.IN);
        if (handledIO.isSuccess()) {
            if (lastRecipe != null && !runningRecipe.equals(lastRecipe)) {
                chanceCaches.clear();
            }
            clearFailureReason();
            recipeDirty = false;
            lastRecipe = runningRecipe;
            setStatus(Status.WORKING);
            progress = 0;
            duration = runningRecipe.duration;
            isActive = true;
            syncDataHolder.resyncAllFields();
        } else {
            lastRecipe = null;
            lastUnrolledRecipe = null;
            syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
        }
    }

    public void setStatus(Status status) {
        if (isRemote()) return;
        if (this.status != status) {
            if (this.status == Status.WORKING) {
                this.totalContinuousRunningTime = 0;
            }
            if ((status == Status.WAITING || status == Status.SUSPEND) && suspendAfterFinish) {
                status = Status.SUSPEND;
                suspendAfterFinish = false;
            }
            getRLMachine().recipeLogicStatusChanged(this.status, status);
            this.status = status;
            syncDataHolder.markClientSyncFieldDirty("status");
            setRenderState(getRenderState().setValue(GTMachineModelProperties.RECIPE_LOGIC_STATUS, status));
            updateTickSubscription();
            if (this.status == Status.WORKING || this.status == Status.IDLE) {
                clearFailureReason();
            }
        }
    }

    public void setWaiting(@Nullable Component reason) {
        setStatus(Status.WAITING);
        clearFailureReason();
        recordFailureReason(lastRecipe, reason, Double.POSITIVE_INFINITY);
        getRLMachine().onWaiting();
    }

    /**
     * mark current handling recipe (if exist) as dirty.
     * do not try it immediately in the next round
     */
    public void markLastRecipeDirty() {
        this.recipeDirty = true;
    }

    public boolean isWorking() {
        return status == Status.WORKING;
    }

    public boolean isIdle() {
        return status == Status.IDLE;
    }

    public boolean isWaiting() {
        return status == Status.WAITING;
    }

    public boolean isSuspend() {
        return status == Status.SUSPEND;
    }

    public boolean isWorkingEnabled() {
        return !isSuspend() && !isSuspendAfterFinish();
    }

    @Override
    public void setWorkingEnabled(boolean isWorkingAllowed) {
        if (isRemote()) return;
        if (!isWorkingAllowed && getStatus() == Status.IDLE) {
            clearFailureReason();
            setStatus(Status.SUSPEND);
        } else {
            setSuspendAfterFinish(!isWorkingAllowed);
            if (isWorkingAllowed) {
                if (lastRecipe != null && duration > 0) {
                    setStatus(Status.WORKING);
                } else {
                    setStatus(Status.IDLE);
                }
            }
        }
    }

    @Override
    public int getMaxProgress() {
        return duration;
    }

    public boolean isActive() {
        return isWorking() || isWaiting() || (isSuspend() && isActive);
    }

    public boolean hasCustomProgressLine() {
        return false;
    }

    /**
     * Show the customized progress line instead of the regular duration progress time in the machine display.
     * <p>
     * Must override and return {@code true} in {@link #hasCustomProgressLine()}.
     *
     * @return the customized progress line
     */
    public @Nullable Component getCustomProgressLine() {
        return null;
    }

    protected boolean requiresOutputSpace(GTRecipe recipe) {
        return keepPaidOnRepair || recipe.data.getBooleanOr(GTRecipe.WAIT_FOR_OUTPUTS, false);
    }

    /** Simulate the same destinations the machine will use at delivery, without rolling again. */
    protected ActionResult checkOutputSpace(GTRecipe recipe) {
        return RecipeHelper.handleRecipe(getRLMachine(), recipe, IO.OUT, recipe.outputs, Map.of(), false, true);
    }

    public void onRecipeFinish() {
        // A hatch can fill or be replaced after admission. Simulation considers every possible product
        // without rolling chances. At full progress serverTick retries only delivery, never paid work.
        if (lastRecipe != null && requiresOutputSpace(lastRecipe)) {
            var space = checkOutputSpace(lastRecipe);
            if (!space.isSuccess()) {
                if (!isWaiting()) setWaiting(space.reason());
                return;
            }
        }
        getRLMachine().afterWorking();
        if (lastRecipe != null) {
            runAttempt = 0;
            runDelay = 0;
            consecutiveRecipes++;
            handleRecipeIO(lastRecipe, IO.OUT);
            // Don't ready the next recipe after finish if suspend is set
            // so that the modifiers won't be applied until re-starting.
            if (suspendAfterFinish) {
                setStatus(Status.SUSPEND);
                consecutiveRecipes = 0;
                progress = 0;
                duration = 0;
                isActive = false;
                // Force a recipe recheck.
                lastRecipe = null;
                lastUnrolledRecipe = null;
                syncDataHolder.resyncAllFields();
                return;
            }
            if (!currentSource(lastOriginRecipe) || (recipeLocked && lockedRecipe != lastOriginRecipe)) {
                markLastRecipeDirty();
            }
            if (!recipeDirty && alwaysTryModifyRecipe) {
                var modified = getRLMachine().fullModifyRecipe(lastOriginRecipe.copy());
                if (modified == null) {
                    markLastRecipeDirty();
                } else {
                    lastRecipe = modified;
                }
            }
            // try it again
            if (!recipeDirty && checkRecipe(lastRecipe).isSuccess()) {
                setupRecipe(lastRecipe);
            } else {
                setStatus(Status.IDLE);
                consecutiveRecipes = 0;
                progress = 0;
                duration = 0;
                isActive = false;
                syncDataHolder.resyncAllFields();
            }
        }
    }

    protected ActionResult handleRecipeIO(GTRecipe recipe, IO io) {
        return RecipeHelper.handleRecipeIO(getRLMachine(), recipe, io, this.chanceCaches);
    }

    protected ActionResult handleTickRecipeIO(GTRecipe recipe, IO io) {
        return RecipeHelper.handleTickRecipeIO(getRLMachine(), recipe, io, this.chanceCaches);
    }

    /**
     * Interrupt current recipe without io.
     */
    public void interruptRecipe() {
        getRLMachine().afterWorking();
        if (lastRecipe != null) {
            runAttempt = runDelay = 0;
            startingRecipe = null;
            consumedInputs.clear();
            resetRecipeLogic();
        }
    }

    //////////////////////////////////////
    // ******** MISC *********//
    //////////////////////////////////////
    public void updateSound() {
        if (isWorking() && getRLMachine().shouldWorkingPlaySound()) {
            var sound = getRLMachine().getRecipeType().getSound();
            if (workingSound instanceof AutoReleasedSound soundEntry) {
                if (soundEntry.soundEntry == sound && !soundEntry.isStopped()) {
                    return;
                }
                soundEntry.release();
                workingSound = null;
            }
            if (sound != null) {
                workingSound = sound.value().playAutoReleasedSound(
                        () -> getRLMachine().shouldWorkingPlaySound() && isWorking() && !getMachine().isRemoved() &&
                                getMachine().getLevel().isLoaded(getMachine().getBlockPos()) &&
                                MetaMachine.getMachine(getMachine().getLevel(), getMachine().getBlockPos()) ==
                                        getMachine(),
                        getMachine().getBlockPos(), true, 0, 1, 1);
            }
        } else if (workingSound instanceof AutoReleasedSound soundEntry) {
            soundEntry.release();
            workingSound = null;
        }
    }

    protected IdentityHashMap<RecipeCapability<?>, Object2IntMap<?>> makeChanceCaches() {
        IdentityHashMap<RecipeCapability<?>, Object2IntMap<?>> map = new IdentityHashMap<>();
        for (RecipeCapability<?> cap : GTRegistries.RECIPE_CAPABILITIES) {
            map.put(cap, cap.makeChanceCache());
        }
        return map;
    }

    static {
        ClassSyncData.getClassData(RecipeLogic.class).setCustomTransformerForField("chanceCaches",
                new ChanceCacheTransformer());
    }

    public static void putFailureReason(Object machine, GTRecipe recipe, Component reason) {
        if (machine instanceof IRecipeLogicMachine rlm) {
            putFailureReason(rlm.getRecipeLogic(), recipe, reason, Double.POSITIVE_INFINITY);
        }
    }

    public static void putFailureReason(RecipeLogic logic, GTRecipe recipe, Component reason, double score) {
        logic.recordFailureReason(recipe, reason, score);
    }

    /**
     * Record a failure reason as the one to display, along with the recipe it belongs to.
     */
    protected void recordFailureReason(@Nullable GTRecipe recipe, @Nullable Component reason, double score) {
        if (reason != null && !reason.getString().isBlank()) {
            if (score > bestFailureScore) {
                bestFailureScore = score;
                bestFailureReason = reason;
                bestFailureRecipe = recipe;
            }
        }
    }

    /** Forget the currently-displayed failure reason. */
    protected void clearFailureReason() {
        bestFailureReason = null;
        bestFailureRecipe = null;
        bestFailureScore = Double.NEGATIVE_INFINITY;
    }
}
