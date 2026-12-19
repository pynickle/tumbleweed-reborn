package com.euphony.tumbleweed.network;

import com.euphony.tumbleweed.Tumbleweed;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record AnchorPayload(int entityId, double x, double y, double z) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AnchorPayload> TYPE =
            new CustomPacketPayload.Type<>(Tumbleweed.id("anchor"));

    public static final StreamCodec<FriendlyByteBuf, AnchorPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AnchorPayload::entityId,
            ByteBufCodecs.DOUBLE, AnchorPayload::x,
            ByteBufCodecs.DOUBLE, AnchorPayload::y,
            ByteBufCodecs.DOUBLE, AnchorPayload::z,
            AnchorPayload::new
    );

    public AnchorPayload(int entityId, Vec3 anchor) {
        this(entityId, anchor.x, anchor.y, anchor.z);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
