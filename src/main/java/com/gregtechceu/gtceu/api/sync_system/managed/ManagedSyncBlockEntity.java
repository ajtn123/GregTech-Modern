package com.gregtechceu.gtceu.api.sync_system.managed;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.sync_system.ClassSyncData;
import com.gregtechceu.gtceu.api.sync_system.SyncDataHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.network.connection.ConnectionType;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import io.netty.buffer.Unpooled;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * A BlockEntity that manages sync and save data via the {@code ISyncManaged} syncdata system.
 * 
 * @see ISyncManaged
 */
public abstract class ManagedSyncBlockEntity extends BlockEntity implements ISyncManaged {

    @Getter
    protected final SyncDataHolder syncDataHolder = new SyncDataHolder(this);
    @Getter
    @Setter
    private boolean isDirty;

    public ManagedSyncBlockEntity(BlockEntityCreationInfo info) {
        super(info.type(), info.pos(), info.state());
    }

    public ManagedSyncBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    /**
     * Saves BE data to world save.
     */
    @Override
    protected final void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        // the sync data's fields sit in the block entity's own tag, as before 26.1
        output.store(getSyncDataHolder().serializeNBT(registries()));
    }

    /**
     * @return the registries to save with: ValueOutput does not carry them, so they come from the level, or the
     *         server, or the built-in registries for a block entity outside any level
     */
    private HolderLookup.Provider registries() {
        if (level != null) return level.registryAccess();
        MinecraftServer server = GTCEu.getMinecraftServer();
        if (server != null) return server.registryAccess();
        return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    @Override
    protected final void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        // Only decode our @SaveField keys. The block entity may not have a level yet, so keep the
        // registry context attached to the first present field instead of looking up the current server.
        var saved = new CompoundTag();
        HolderLookup.Provider lookup = null;
        for (var field : ClassSyncData.getClassData(getClass()).getServerSaveFields().values()) {
            var value = input.read(field.nbtSaveKey, Codec.PASSTHROUGH).orElse(null);
            if (value == null) continue;
            if (lookup == null) lookup = registries(value);
            saved.put(field.nbtSaveKey, value.convert(NbtOps.INSTANCE).getValue());
        }
        loadAdditional(saved, lookup != null ? lookup : registries());
    }

    private HolderLookup.Provider registries(Dynamic<?> value) {
        return value.getOps() instanceof RegistryOps<?> ops ? CommonHooks.extractLookupProvider(ops) : registries();
    }

    /**
     * Loads the saved block entity fields. Overrides must call
     * {@code super.loadAdditional(tag, registries)} to restore synchronized state.
     *
     * @param tag        The tag to load
     * @param registries Registry lookup
     */
    @MustBeInvokedByOverriders
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        getSyncDataHolder().deserializeNBT(registries, tag);
    }

    @Override
    public final void handleUpdateTag(ValueInput input) {
        readClientPacket(input);
    }

    @Override
    public final void onDataPacket(Connection net, ValueInput input) {
        readClientPacket(input);
    }

    private void readClientPacket(ValueInput input) {
        var value = input.read("data", Codec.PASSTHROUGH).orElse(null);
        if (value == null) return;
        var data = value.asByteBufferOpt().result().orElse(null);
        if (data == null || !data.hasRemaining()) return;

        var access = packetRegistries(registries(value));
        var buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), access, ConnectionType.NEOFORGE);
        try {
            getSyncDataHolder().readClientPacket(access, buffer);
        } finally {
            buffer.release();
        }
    }

    private RegistryAccess packetRegistries(HolderLookup.Provider lookup) {
        if (lookup instanceof RegistryAccess access) return access;
        if (level != null) return level.registryAccess();
        throw new IllegalStateException("Missing registry access for block entity packet at " + getBlockPos());
    }

    /**
     * Called to gather BE data to be sent when a client loads this BE.
     */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        return writeClientPacket(lookup, true);
    }

    /**
     * Called to get an update packet which is sent to clients to notify them when a loaded BE's data changes.
     */
    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this, (b, r) -> writeClientPacket(r, false));
    }

    private CompoundTag writeClientPacket(HolderLookup.Provider lookup, boolean fullSync) {
        var access = packetRegistries(lookup);
        var stream = new RegistryFriendlyByteBuf(Unpooled.buffer(), access, ConnectionType.NEOFORGE);
        try {
            if (fullSync) getSyncDataHolder().resyncAllFields();
            getSyncDataHolder().writeClientPacket(access, stream);
            var bytes = new byte[stream.readableBytes()];
            stream.readBytes(bytes);
            var data = new CompoundTag();
            data.putByteArray("data", bytes);
            return data;
        } finally {
            stream.release();
        }
    }

    @Override
    public @Nullable ISyncManaged getParentSyncObject() {
        return null;
    }

    @Override
    public final void markAsChanged() {
        isDirty = true;
    }

    @Override
    public void setChanged() {
        if (getLevel() != null) {
            getLevel().blockEntityChanged(getBlockPos());
        }
    }

    /**
     * Called each tick on the server side.
     */
    @MustBeInvokedByOverriders
    public void serverTick() {
        setChanged();
        if (isDirty) {
            Objects.requireNonNull(getLevel()).sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(),
                    Block.UPDATE_CLIENTS);
            isDirty = false;
        }
    }

    /**
     * Called each tick on the client side.
     */
    public void clientTick() {}
}
