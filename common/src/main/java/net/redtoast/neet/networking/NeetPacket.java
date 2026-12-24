package net.redtoast.neet.networking;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record NeetPacket(int hash, ByteBuf buffer) implements CustomPacketPayload {
    public static final Type<NeetPacket> ID = new Type<>(ResourceLocation.fromNamespaceAndPath("neet", "data"));
    public static final StreamCodec<FriendlyByteBuf, NeetPacket> CODEC = new StreamCodec<>() {
        @Override
        public NeetPacket decode(FriendlyByteBuf friendlyByteBuf) {
            int hash = friendlyByteBuf.readInt();
            ByteBuf buffer = new PooledByteBufAllocator().buffer();
            friendlyByteBuf.readBytes(buffer);
            return new NeetPacket(hash, buffer);
        }

        @Override
        public void encode(FriendlyByteBuf friendlyByteBuf, NeetPacket neetPacket) {
            friendlyByteBuf.writeInt(neetPacket.hash());
            friendlyByteBuf.writeBytes(neetPacket.buffer());
        }
    };
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
