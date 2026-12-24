package net.redtoast.neet.networking;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public record NeetPacket(int hash, ByteBuf buffer) implements CustomPacketPayload {
    public static final Type<NeetPacket> ID = new Type<>(ResourceLocation.fromNamespaceAndPath("neet", "data"));
    public static final StreamCodec<FriendlyByteBuf, NeetPacket> FABRICCODEC = new StreamCodec<>() {
        @Override
        public NeetPacket decode(FriendlyByteBuf friendlyByteBuf) {
            try (ByteBufInputStream inputStream = new ByteBufInputStream(friendlyByteBuf); ByteBufOutputStream outputStream = new ByteBufOutputStream(Unpooled.buffer())) {
                int hash = inputStream.readInt();
                byte[] buffer = new byte[50];
                int amountRead;
                while ((amountRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, amountRead);
                }
                return new NeetPacket(hash, outputStream.buffer());
            }catch (IOException exception) {
                throw new RuntimeException(exception);
            }
        }

        @Override
        public void encode(FriendlyByteBuf friendlyByteBuf, NeetPacket neetPacket) {
            try (ByteBufInputStream inputStream = new ByteBufInputStream(neetPacket.buffer()); ByteBufOutputStream outputStream = new ByteBufOutputStream(friendlyByteBuf)) {
                outputStream.writeInt(neetPacket.hash);
                byte[] buffer = new byte[50];
                int amountRead;
                while ((amountRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, amountRead);
                }
            }catch (IOException exception) {
                throw new RuntimeException(exception);
            }
        }
    };
    public static final StreamCodec<FriendlyByteBuf, NeetPacket> NEOFORGECODEC = new StreamCodec<>() {
        /*I want future generations to understand neoforge doesn't respect direct byte transfers and this is the only thing out of the 10 data encoding methods i tried that worked, sorry neoforge users but fuck you use fabric*/
        @Override
        public NeetPacket decode(FriendlyByteBuf friendlyByteBuf) {
            int hash = friendlyByteBuf.readInt();
            return new NeetPacket(hash, Unpooled.wrappedBuffer(friendlyByteBuf.readUtf().getBytes(StandardCharsets.UTF_8)));
        }

        @Override
        public void encode(FriendlyByteBuf friendlyByteBuf, NeetPacket neetPacket) {
            friendlyByteBuf.writeInt(neetPacket.hash());
            friendlyByteBuf.writeUtf(neetPacket.buffer().toString(StandardCharsets.UTF_8));
        }
    };
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
