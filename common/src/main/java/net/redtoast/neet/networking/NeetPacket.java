package net.redtoast.neet.networking;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record NeetPacket(String id, ByteBuf buffer) implements CustomPacketPayload {
    public static final Type<NeetPacket> ID = new Type<>(ResourceLocation.fromNamespaceAndPath("neet", "data"));
    public static final StreamCodec<FriendlyByteBuf, NeetPacket> CODEC = new StreamCodec<>() {
        @Override
        public NeetPacket decode(FriendlyByteBuf friendlyByteBuf) {
            String id = friendlyByteBuf.readUtf();
            ByteBuf buffer = new PooledByteBufAllocator().buffer();
            friendlyByteBuf.readBytes(buffer);
            return new NeetPacket(id, buffer);
        }

        @Override
        public void encode(FriendlyByteBuf friendlyByteBuf, NeetPacket neetPacket) {
            friendlyByteBuf.writeUtf(neetPacket.id());
            friendlyByteBuf.writeBytes(neetPacket.buffer());
        }
    };
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
