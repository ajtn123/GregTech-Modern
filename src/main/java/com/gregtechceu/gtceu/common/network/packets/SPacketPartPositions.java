package com.gregtechceu.gtceu.common.network.packets;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.multiblock.util.PartPositions;
import com.gregtechceu.gtceu.client.renderer.PartPositionsHighlight;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sends a player a multiblock's part positions to draw in the world.
 */
public record SPacketPartPositions(long[] open, long[] filled, int total) implements CustomPacketPayload {

    public static final Identifier ID = GTCEu.id("part_positions");
    public static final CustomPacketPayload.Type<SPacketPartPositions> TYPE = new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, SPacketPartPositions> CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeLongArray(packet.open);
                buf.writeLongArray(packet.filled);
                buf.writeVarInt(packet.total);
            },
            buf -> new SPacketPartPositions(buf.readLongArray(), buf.readLongArray(), buf.readVarInt()));

    public SPacketPartPositions(PartPositions.Result result) {
        this(result.open(), result.filled(), result.total());
    }

    public void execute(IPayloadContext context) {
        if (context.flow() == PacketFlow.CLIENTBOUND) {
            PartPositionsHighlight.show(open, filled, total);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
