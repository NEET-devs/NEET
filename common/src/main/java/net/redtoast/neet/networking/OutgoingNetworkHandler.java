package net.redtoast.neet.networking;

import io.netty.buffer.ByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface OutgoingNetworkHandler {
    void sendClient(int hash, ByteBuf buffer, ServerPlayer toPlayer);
    void sendServer(int has, ByteBuf buffer);
}
