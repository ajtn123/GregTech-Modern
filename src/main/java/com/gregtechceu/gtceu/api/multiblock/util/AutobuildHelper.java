package com.gregtechceu.gtceu.api.multiblock.util;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.PredicateContext;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.common.network.packets.SPacketAutobuildHighlight;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;

import appeng.api.config.Actionable;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.StorageHelper;
import appeng.blockentity.networking.WirelessAccessPointBlockEntity;
import appeng.util.Platform;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.Map;
import java.util.function.BiPredicate;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;

public class AutobuildHelper {

    @FunctionalInterface
    public interface CarriedStorage {

        /** Return the number of plain items available (simulate) or actually removed, up to limit. */
        int extract(ServerPlayer player, Item item, int limit, boolean simulate);
    }

    private static CarriedStorage carried = (player, item, limit, simulate) -> 0;

    public static void setCarriedStorage(CarriedStorage storage) {
        carried = storage;
    }

    /** Limit the preview to the current bill of materials. Never reserve items across placement events. */
    public static int available(ServerPlayer player, ItemStack terminal, Item item, int limit) {
        return supply(player, terminal, item, limit, true);
    }

    private static int supply(ServerPlayer player, ItemStack terminal, Item item, int limit, boolean simulate) {
        if (limit <= 0) return 0;
        var inventory = player.getInventory();
        var template = new ItemStack(item);
        int count = 0;
        for (int slot = 0; slot < inventory.getNonEquipmentItems().size() && count < limit; slot++) {
            var stack = inventory.getItem(slot);
            if (!ItemStack.isSameItemSameComponents(template, stack)) continue;
            int taken = Math.min(limit - count, stack.getCount());
            if (!simulate) inventory.removeItem(slot, taken);
            count += taken;
        }
        if (count < limit) count += carried.extract(player, item, limit - count, simulate);
        if (count < limit && GTCEu.Mods.isAE2Loaded()) {
            count += AEWrapper.extract(player, terminal, item, limit - count, simulate);
        }
        return count;
    }

    public static void autobuild(ServerPlayer player, ItemStack item, MultiblockMachineDefinition definition,
                                 MultiblockControllerMachine controller, Map<BlockPos, BlockInfo> blocksToPlace,
                                 AbstractStructureHelper structureHelper, boolean isFlipped) {
        autobuild(player, item, definition.getStructurePatterns().get(DEFAULT_STRUCTURE).get(), controller,
                blocksToPlace, structureHelper, isFlipped);
    }

    public static void autobuild(ServerPlayer player, ItemStack item, IBlockPattern pattern,
                                 MultiblockControllerMachine controller, Map<BlockPos, BlockInfo> blocksToPlace,
                                 AbstractStructureHelper structureHelper, boolean isFlipped) {
        Long2ObjectOpenHashMap<BlockState> alreadyValidPlaced = new Long2ObjectOpenHashMap<>();
        Long2ObjectOpenHashMap<BlockState> replaceableBlocks = new Long2ObjectOpenHashMap<>();
        Long2ObjectOpenHashMap<BlockState> canNotPlaceBlocks = new Long2ObjectOpenHashMap<>();

        Level level = player.level();

        Block controllerBlock = controller.getDefinition().getBlock();
        BlockPos schemaControllerPos = BlockPos.ZERO;
        for (var entry : blocksToPlace.entrySet()) {
            if (entry.getValue().getBlockState().is(controllerBlock)) {
                schemaControllerPos = entry.getKey();
                break;
            }
        }

        BlockPos controllerOffset = controller.getBlockPos().subtract(schemaControllerPos);

        PredicateContext cxt = new PredicateContext(null);
        cxt.updateLevel(level);
        int checkedBlocks = 0;
        for (var entry : blocksToPlace.entrySet()) {
            BlockPos pos = entry.getKey().offset(controllerOffset);
            var blockState = level.getBlockState(pos);

            var predicate = structureHelper.getPredicateFromPos(
                    pattern,
                    entry.getKey(), controller.getFrontFacing(), controller.getUpwardsFacing(), isFlipped);

            cxt.updatePos(pos);
            var innerPredicate = predicate.getPredicateAtPos(cxt);
            if (innerPredicate.hasMatched()) {
                alreadyValidPlaced.put(pos.asLong(), blockState);
            } else {
                if (blockState.canBeReplaced()) {
                    replaceableBlocks.put(pos.asLong(), entry.getValue().getBlockState());
                    checkedBlocks++;
                } else {
                    canNotPlaceBlocks.put(pos.asLong(), blockState);
                }
            }
            if (checkedBlocks >= 32) {
                break;
            }
        }

        // Step 1. Making the "what we want" list
        Map<Item, Integer> whatWeWant = new Object2IntArrayMap<>();
        for (var entry : replaceableBlocks.long2ObjectEntrySet()) {
            if (entry.getValue().isAir()) continue;
            whatWeWant.merge(entry.getValue().getBlock().asItem(), 1, Integer::sum);
        }

        Map<Item, Integer> available = new Object2IntArrayMap<>();
        whatWeWant.forEach((block, needed) -> {
            int count = available(player, item, block, needed);
            if (count > 0) available.put(block, count);
        });
        printBlockList(Component.translatable("gtceu.autobuild.available_blocks").withStyle(ChatFormatting.AQUA),
                available, player);

        Map<Item, Integer> whatWePlaced = new Object2IntArrayMap<>();
        BlockState lastPlaced = null;
        BlockPos lastPos = null;
        for (var entry : replaceableBlocks.long2ObjectEntrySet()
                .stream()
                .sorted(Comparator.comparingLong(Long2ObjectMap.Entry::getLongKey))
                .toList()) {
            var blockState = entry.getValue();
            BlockPos pos = BlockPos.of(entry.getLongKey());
            if (blockState.isAir()) {
                level.setBlockAndUpdate(pos, blockState);
                continue;
            }
            if (!placeFromSupply(player, item, pos, blockState)) continue;
            whatWeWant.merge(blockState.getBlock().asItem(), -1, Integer::sum);
            whatWePlaced.merge(blockState.getBlock().asItem(), 1, Integer::sum);
            lastPlaced = blockState;
            lastPos = pos;
        }
        if (lastPlaced != null) {
            SoundType soundType = lastPlaced.getSoundType(level, lastPos, player);
            level.playSound(null, player.blockPosition(), soundType.getPlaceSound(), SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
        }

        printBlockList(Component.translatable("gtceu.autobuild.placed_blocks").withStyle(ChatFormatting.GREEN),
                whatWePlaced, player);
        printBlockList(Component.translatable("gtceu.autobuild.missing_blocks").withStyle(ChatFormatting.RED),
                whatWeWant, player);

        if (!canNotPlaceBlocks.isEmpty())
            player.sendSystemMessage(Component.translatable("gtceu.autobuild.unplaced_blocks").withStyle(ChatFormatting.RED));
        if (!canNotPlaceBlocks.isEmpty())
            PacketDistributor.sendToPlayer(player,
                    new SPacketAutobuildHighlight(canNotPlaceBlocks.keySet().toLongArray()));
    }

    public static boolean placeFromSupply(ServerPlayer player, ItemStack terminal, BlockPos pos, BlockState state) {
        var item = state.getBlock().asItem();
        var stack = new ItemStack(item);
        if (stack.isEmpty() || !player.level().getBlockState(pos).canBeReplaced() ||
                available(player, terminal, item, 1) == 0)
            return false;
        ServerLevel level = player.level();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, stack)) return false;

        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE)) return false;
        // A protection listener can deny the placement, remove a cell or revoke wireless access.
        // Recheck the live source after the event. A rejected placement never needs a refund slot.
        if (EventHooks.onBlockPlace(player, snapshot, Direction.UP) ||
                !level.getBlockState(pos).is(state.getBlock()) || supply(player, terminal, item, 1, false) != 1) {
            snapshot.restore();
            return false;
        }

        BlockItem.updateCustomBlockEntityTag(level, player, pos, stack);
        state.getBlock().setPlacedBy(level, pos, state, player, stack);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
        return true;
    }

    public static void printBlockList(Component firstMessage, Map<Item, Integer> blockList, Player player) {
        if (!blockList.isEmpty()) {
            player.sendSystemMessage(firstMessage);
            MutableComponent toPrint = Component.empty();
            boolean first = true;
            for (var entry : blockList.entrySet()) {
                if (entry.getValue() <= 0) continue;
                if (!first) toPrint = toPrint.append("\n");
                toPrint = toPrint.append(FormattingUtil.formatNumbers(entry.getValue()) + " × ")
                        .append(GTUtil.itemName(entry.getKey()));
                first = false;
            }
            player.sendSystemMessage(toPrint);
        }
    }

    public static class AEWrapper {

        private static BiPredicate<ServerPlayer, IGrid> permission = (player, grid) -> true;

        public static void setPermissionCheck(BiPredicate<ServerPlayer, IGrid> check) {
            permission = check;
        }

        @Nullable
        public static IGrid getLinkedGrid(ItemStack stack, ServerPlayer player) {
            var linkedPos = stack.get(AEComponents.WIRELESS_LINK_TARGET);
            if (linkedPos == null) return null;
            var level = player.level().getServer().getLevel(linkedPos.dimension());
            if (level == null || !level.isLoaded(linkedPos.pos())) return null;
            var be = Platform.getTickingBlockEntity(level, linkedPos.pos());
            if (!(be instanceof IWirelessAccessPoint accessPoint)) return null;
            var grid = accessPoint.getGrid();
            if (grid == null || !grid.getEnergyService().isNetworkPowered() ||
                    !permission.test(player, grid))
                return null;
            for (var wap : grid.getMachines(WirelessAccessPointBlockEntity.class)) {
                var location = wap.getLocation();
                double range = wap.getRange();
                if (wap.isActive() && location.getLevel() == player.level() &&
                        location.getPos().distToLowCornerSqr(player.getX(), player.getY(), player.getZ()) < range * range) {
                    return grid;
                }
            }
            return null;
        }

        private static int extract(ServerPlayer player, ItemStack terminal, Item item, int limit, boolean simulate) {
            var grid = getLinkedGrid(terminal, player);
            if (grid == null) return 0;
            return (int) StorageHelper.poweredExtraction(grid.getEnergyService(), grid.getStorageService().getInventory(),
                    AEItemKey.of(item), limit, IActionSource.ofPlayer(player),
                    simulate ? Actionable.SIMULATE : Actionable.MODULATE);
        }
    }
}
