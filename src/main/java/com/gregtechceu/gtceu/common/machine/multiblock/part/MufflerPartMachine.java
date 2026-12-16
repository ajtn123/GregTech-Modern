package com.gregtechceu.gtceu.common.machine.multiblock.part;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.data.GTParticleTypes;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import lombok.Getter;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.jspecify.annotations.NullMarked;

import java.util.stream.IntStream;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil.createSquareSlotGroupFromInventory;

@ParametersAreNonnullByDefault
@NullMarked
public class MufflerPartMachine extends TieredPartMachine implements IMuiMachine {

    @Getter
    private final int recoveryChance;
    @Getter
    @SaveField
    private final CustomItemStackHandler inventory;

    private @Nullable TickableSubscription snowSubscription;

    public MufflerPartMachine(BlockEntityCreationInfo info, int tier) {
        super(info, tier);
        this.recoveryChance = Math.max(1, tier * 10);
        this.inventory = new CustomItemStackHandler((int) Math.pow(tier + 1, 2));
    }

    //////////////////////////////////////
    // ******** Muffler *********//
    //////////////////////////////////////

    public void recoverItemsTable(ItemStack... recoveryItems) {
        int numRolls = Math.min(recoveryItems.length, inventory.getSlots());
        IntStream.range(0, numRolls).forEach(slot -> {
            if (calculateChance()) {
                ItemHandlerHelper.insertItemStacked(inventory, recoveryItems[slot].copy(), false);
            }
        });
    }

    private boolean calculateChance() {
        return recoveryChance >= 100 || recoveryChance >= GTValues.RNG.nextInt(100);
    }

    @Override
    public void clientTick() {
        super.clientTick();
        for (MultiblockControllerMachine controller : getControllers()) {
            if (controller instanceof IRecipeLogicMachine recipeLogicMachine &&
                    recipeLogicMachine.getRecipeLogic().isWorking()) {
                emitPollutionParticles();
                break;
            }
        }
    }

    @Override
    public @Nullable GTRecipe modifyRecipe(GTRecipe recipe) {
        return isFrontFaceFree() ? recipe : null;
    }

    @Override
    public void afterWorking(WorkableMultiblockMachine controller) {
        var recovery = controller.getDefinition().getRecipeRecovery();
        if (recovery != null) {
            var logic = controller.getRecipeLogic();
            var recipe = logic.getLastRecipe();
            // afterWorking also runs for aborted recipes. Only a completed job earns a roll.
            if (recipe != null && logic.getMaxProgress() > 0 && logic.getProgress() >= logic.getMaxProgress()) {
                ItemStack result = recovery.apply(controller, recipe);
                if (!result.isEmpty()) recoverItemsTable(result);
            }
        }
        var supplier = controller.getDefinition().getRecoveryItems();
        if (supplier != null) {
            recoverItemsTable(supplier.get());
        }
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String substructure) {
        super.addedToController(controller, substructure);
        if (snowSubscription == null) {
            this.snowSubscription = subscribeServerTick(null, this::tryBreakSnow);
        }
    }

    @MustBeInvokedByOverriders
    @Override
    public void removedFromController(MultiblockControllerMachine controller) {
        super.removedFromController(controller);
        if (controllers.isEmpty()) {
            unsubscribe(snowSubscription);
            snowSubscription = null;
        }
    }

    private void tryBreakSnow() {
        if (getOffsetTimer() % 10 == 0) {
            for (MultiblockControllerMachine controller : getControllers()) {
                if (controller instanceof IRecipeLogicMachine recipeLogicMachine &&
                        recipeLogicMachine.getRecipeLogic().isWorking()) {
                    BlockPos mufflerPos = getBlockPos().relative(getFrontFacing());
                    GTUtil.tryBreakSnow(getLevel(), mufflerPos, getLevel().getBlockState(mufflerPos), true);
                }
            }
        }
    }

    public boolean isFrontFaceFree() {
        var frontPos = getBlockPos().relative(getFrontFacing());
        return getLevel().getBlockState(frontPos).isAir();
    }

    public void emitPollutionParticles() {
        var pos = getBlockPos();
        var facing = getFrontFacing();
        Vector3d normal = new Vector3d(
                facing.getStepX(), facing.getStepY(), facing.getStepZ());

        var center = pos.getCenter();

        if (GTCEu.Mods.isSableLoaded()) {
            center = SableUtils.transformPositionAndNormal(center, normal);
        }

        var offset = .75f;
        var xPos = (float) (center.x + normal.x * offset + (GTValues.RNG.nextFloat() - .5f) * .35f);
        var yPos = (float) (center.y + normal.y * offset + (GTValues.RNG.nextFloat() - .5f) * .35f);
        var zPos = (float) (center.z + normal.z * offset + (GTValues.RNG.nextFloat() - .5f) * .35f);

        var ySpd = normal.y + (GTValues.RNG.nextFloat() - .15f) * .5f;
        var xSpd = normal.x + (GTValues.RNG.nextFloat() - .5f) * .5f;
        var zSpd = normal.z + (GTValues.RNG.nextFloat() - .5f) * .5f;

        getLevel().addParticle(GTParticleTypes.MUFFLER_PARTICLE.get(),
                xPos, yPos, zPos, xSpd, ySpd, zSpd);
    }

    //////////////////////////////////////
    // ********** GUI ***********//
    //////////////////////////////////////

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        mainWidget
                .child(createSquareSlotGroupFromInventory(inventory, "muffler_inventory", syncManager, s -> {
                    s.getSlot().accessibility(false, true);
                    return s;
                }).margin(10).center());
    }

    private static class SableUtils {

        public static Vec3 transformPositionAndNormal(Vec3 pos, Vector3d normal) {
            // TODO 26.1: restore when Sable has a 26.1 build (the integration is excluded from compilation)
            return pos;
        }
    }

    @Override
    public Component getFailReason() {
        return Component.translatable("gtceu.multiblock.universal.muffler_obstructed");
    }
}
