package com.gregtechceu.gtceu.common.network.packets;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.item.behavior.InfiniteSprayCanBehaviour;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import org.jetbrains.annotations.NotNull;

/**
 * Sent when a player sneaks and scrolls with an infinite spray can, to cycle its colour. From the GTO edition.
 */
public record CPacketSprayCanCycle(InteractionHand hand, int direction) implements CustomPacketPayload {

    public static final Identifier ID = GTCEu.id("spray_can_cycle");
    public static final Type<CPacketSprayCanCycle> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, CPacketSprayCanCycle> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL.map(offHand -> offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND,
                    hand -> hand == InteractionHand.OFF_HAND),
            CPacketSprayCanCycle::hand,
            ByteBufCodecs.VAR_INT, CPacketSprayCanCycle::direction,
            CPacketSprayCanCycle::new);

    public void execute(IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        var stack = player.getItemInHand(hand);
        if (!InfiniteSprayCanBehaviour.isInfiniteSprayCan(stack)) return;
        InfiniteSprayCanBehaviour.cycle(stack, Integer.signum(direction));
    }

    @Override
    public @NotNull Type<CPacketSprayCanCycle> type() {
        return TYPE;
    }
}
