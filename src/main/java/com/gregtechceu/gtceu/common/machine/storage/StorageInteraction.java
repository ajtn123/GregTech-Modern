package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.api.transfer.resource.FluidContainer;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * The drawer-style interaction of super and quantum chests and tanks, from the GTO edition (6b5d4b0f8, 5750bf14).
 * Only used when {@link ConfigHolder.MachineConfigs#superStorageInteraction} is
 * {@link ConfigHolder.MachineConfigs.SuperStorageInteraction#DRAWER DRAWER}.
 * <p>
 * The state belongs to one storage block, rather than following a player between blocks.
 */
final class StorageInteraction {

    /** A second use by the same player and hand within this many ticks counts as a repeated use. */
    private static final int REPEAT_TICKS = 6;
    /** Left clicks extract at most once per this many ticks, so a held click repeats at a steady rate. */
    private static final int EXTRACT_TICKS = 3;

    private @Nullable UUID lastPlayer;
    private @Nullable InteractionHand lastHand;
    private long lastUseTick;
    private long lastExtractTick = -EXTRACT_TICKS;

    static boolean isDrawerMode() {
        return ConfigHolder.INSTANCE.machines.superStorageInteraction ==
                ConfigHolder.MachineConfigs.SuperStorageInteraction.DRAWER;
    }

    /** Whether the hit lands on the glass display of the front face, not its frame. */
    static boolean isDisplayHit(BlockPos pos, Direction front, BlockHitResult hit) {
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != front || !pos.equals(hit.getBlockPos())) {
            return false;
        }
        var location = hit.getLocation();
        double x = location.x - pos.getX();
        double y = location.y - pos.getY();
        double z = location.z - pos.getZ();
        return switch (front.getAxis()) {
            case X -> inside(y) && inside(z);
            case Y -> inside(x) && inside(z);
            case Z -> inside(x) && inside(y);
        };
    }

    private static boolean inside(double coordinate) {
        // Both storage models have a glass display from pixel 2 through pixel 14.
        return coordinate >= 2.0 / 16 && coordinate <= 14.0 / 16;
    }

    /** Whether the player is looking at the display; left clicks only carry the clicked face. */
    static boolean isLookingAtDisplay(Player player, BlockPos pos, Direction front) {
        return player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit &&
                isDisplayHit(pos, front, hit);
    }

    /** Records a use and returns whether it repeats the previous one. */
    boolean recordUse(UUID player, InteractionHand hand, long tick) {
        long elapsed = tick - lastUseTick;
        boolean repeated = player.equals(lastPlayer) && hand == lastHand && elapsed > 0 && elapsed <= REPEAT_TICKS;
        lastPlayer = player;
        lastHand = hand;
        lastUseTick = tick;
        return repeated;
    }

    /** Returns whether an extraction may happen now, and if so claims it. */
    boolean claimExtraction(long tick) {
        if (tick - lastExtractTick < EXTRACT_TICKS) return false;
        lastExtractTick = tick;
        return true;
    }

    static ResourceHandler<ItemResource> inventory(Player player) {
        return RangedResourceHandler.of(PlayerInventoryWrapper.of(player), 0, Inventory.INVENTORY_SIZE);
    }

    /**
     * Fills (or empties) up to {@code count} fluid containers from the stack against the tank, stowing the results in
     * the inventory.
     *
     * @return what is left of the stack
     */
    static ItemStack transferContainers(ItemStack stack, ResourceHandler<FluidResource> tank, ResourceHandler<ItemResource> inventory,
                                        @Nullable Player player, int count, boolean fill) {
        var input = stack.copy();
        boolean creative = player != null && player.isCreative();
        int attempts = Math.min(count, creative ? 1 : input.getCount());
        for (int i = 0; i < attempts; i++) {
            var container = FluidContainer.open(input);
            if (container == null) break;
            ItemStack overflow = ItemStack.EMPTY;
            try (var tx = Transaction.openRoot()) {
                var moved = fill ?
                        ResourceHandlerUtil.moveFirst(tank, container.handler(), fluid -> true, Integer.MAX_VALUE, tx) :
                        ResourceHandlerUtil.moveFirst(container.handler(), tank, fluid -> true, Integer.MAX_VALUE, tx);
                if (moved == null) break;
                if (!creative && input.getCount() > 1) {
                    var result = container.result();
                    if (!result.isEmpty() && ResourceHandlerUtil.insertStacking(inventory, ItemResource.of(result),
                            1, tx) == 0) {
                        if (player == null) break;
                        overflow = result;
                    }
                }
                tx.commit();
            }
            if (creative) return input;
            if (input.getCount() == 1) return container.result();
            input.shrink(1);
            if (player != null && !overflow.isEmpty()) player.getInventory().placeItemBackInInventory(overflow);
        }
        return input;
    }
}
