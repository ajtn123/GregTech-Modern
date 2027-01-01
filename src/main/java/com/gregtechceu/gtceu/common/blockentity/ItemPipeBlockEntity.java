package com.gregtechceu.gtceu.common.blockentity;

import com.gregtechceu.gtceu.api.blockentity.PipeBlockEntity;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ItemPipeProperties;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.api.transfer.resource.TransferJournal;
import com.gregtechceu.gtceu.common.block.ItemPipeBlock;
import com.gregtechceu.gtceu.common.pipelike.item.ItemNetHandler;
import com.gregtechceu.gtceu.common.pipelike.item.ItemPipeNet;
import com.gregtechceu.gtceu.common.pipelike.item.ItemPipeType;
import com.gregtechceu.gtceu.common.pipelike.item.ItemRoutePath;
import com.gregtechceu.gtceu.utils.FacingPos;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.Objects;

public class ItemPipeBlockEntity extends PipeBlockEntity<ItemPipeType, ItemPipeProperties> {

    protected WeakReference<ItemPipeNet> currentItemPipeNet = new WeakReference<>(null);

    @Getter
    private final EnumMap<Direction, ItemNetHandler> handlers = new EnumMap<>(Direction.class);
    @Getter
    private final Object2IntOpenHashMap<FacingPos> transferredGlobalRoundRobin = new Object2IntOpenHashMap<>();
    @Getter
    private ItemNetHandler defaultHandler;
    // the ItemNetHandler can only be created on the server so we have a empty placeholder for the client
    @Getter
    private final ResourceHandler<ItemResource> clientPlaceholderHandler = new CustomItemStackHandler(0);

    private final Object2IntOpenHashMap<ItemRoutePath> transferredItems = new Object2IntOpenHashMap<>();
    private long timer = 0;

    private record RoutingState(Object2IntOpenHashMap<ItemRoutePath> throughput,
                                Object2IntOpenHashMap<FacingPos> roundRobin) {}

    // Every face shares the same allowance. Aborted probes must also restore the next round-robin destination.
    private final TransferJournal<RoutingState> routing = new TransferJournal<>(
            () -> new RoutingState(transferredItems.clone(), transferredGlobalRoundRobin.clone()),
            state -> {
                transferredItems.clear();
                transferredItems.putAll(state.throughput());
                transferredGlobalRoundRobin.clear();
                transferredGlobalRoundRobin.putAll(state.roundRobin());
            }, () -> {});

    public void trackTransfers(TransactionContext tx) {
        updateTransferredState();
        routing.updateSnapshots(tx);
    }

    public ItemPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public long getLevelTime() {
        return hasLevel() ? Objects.requireNonNull(getLevel()).getGameTime() : 0L;
    }

    public void ensureHandlersInitialized() {
        if (getHandlers().isEmpty())
            initHandlers();
    }

    // the handlers follow the pipe's net themselves, so they exist before the net forms and outlive net changes
    public void initHandlers() {
        if (!(level instanceof ServerLevel)) return;
        ItemPipeNet net = getItemPipeNet();
        for (Direction facing : GTUtil.DIRECTIONS) {
            handlers.put(facing, new ItemNetHandler(net, this, facing));
        }
        defaultHandler = new ItemNetHandler(net, this, null);
    }

    public void checkNetwork() {
        if (defaultHandler != null) {
            ItemPipeNet current = getItemPipeNet();
            if (defaultHandler.getNetwork() != current) {
                defaultHandler.setNetwork(current);
                for (ItemNetHandler handler : handlers.values()) {
                    handler.setNetwork(current);
                }
            }
        }
    }

    @Override
    public boolean canAttachTo(Direction side) {
        if (level == null) return false;
        if (level.getBlockEntity(getBlockPos().relative(side)) instanceof ItemPipeBlockEntity) {
            return false;
        }
        return GTTransferUtils.hasAdjacentItemHandler(level, getBlockPos(), side);
    }

    @Nullable
    public ItemPipeNet getItemPipeNet() {
        if (level instanceof ServerLevel serverLevel &&
                getBlockState().getBlock() instanceof ItemPipeBlock itemPipeBlock) {
            ItemPipeNet currentItemPipeNet = this.currentItemPipeNet.get();
            if (currentItemPipeNet != null && currentItemPipeNet.isValid() &&
                    currentItemPipeNet.containsNode(getBlockPos())) {
                return currentItemPipeNet; // return current net if it is still valid
            }

            currentItemPipeNet = itemPipeBlock.getWorldPipeNet(serverLevel).getNetFromPos(getBlockPos());
            if (currentItemPipeNet != null) {
                this.currentItemPipeNet = new WeakReference<>(currentItemPipeNet);
            }
        }
        return this.currentItemPipeNet.get();
    }

    /**
     * every time the transferred variable is accessed this method should be called
     * if 20 ticks passed since the last access it will reset it
     * this method is equal to
     *
     * @code {
     *       if (++time % 20 == 0) {
     *       this.transferredItems = 0;
     *       }
     *       }
     *       <p/>
     *       if it was in a ticking BlockEntity
     */
    private void updateTransferredState() {
        long currentTime = getLevelTime();
        long dif = currentTime - this.timer;
        if (dif >= 20 || dif < 0) {
            var it = this.transferredItems.object2IntEntrySet().fastIterator();
            while (it.hasNext()) {
                var entry = it.next();
                int rate = Math.round(entry.getKey().getProperties().getTransferRate() * Item.DEFAULT_MAX_STACK_SIZE);
                int remaining = entry.getIntValue() - rate;
                if (remaining <= 0) it.remove();
                else entry.setValue(remaining);
            }
            this.timer = currentTime;
        }
    }

    public Object2IntOpenHashMap<ItemRoutePath> getTransferredItems() {
        updateTransferredState();
        return this.transferredItems;
    }

    public int getTransferredItemCount() {
        int count = 0;
        for (var it = this.getTransferredItems().values().iterator(); it.hasNext();) {
            count += it.nextInt();
        }
        return count;
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        this.handlers.clear();
    }

    public ResourceHandler<ItemResource> getHandler(@Nullable Direction side, boolean useCoverCapability) {
        ensureHandlersInitialized();
        checkNetwork();
        if (getHandlers().isEmpty()) return null;

        ItemNetHandler handler = getHandlers().getOrDefault(side, getDefaultHandler());
        if (!useCoverCapability || side == null) return handler;

        CoverBehavior cover = getCoverContainer().getCoverAtSide(side);
        return cover != null ? cover.getItemHandlerCap(handler) : handler;
    }
}
