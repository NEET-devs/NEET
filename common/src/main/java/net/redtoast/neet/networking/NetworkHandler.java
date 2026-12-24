package net.redtoast.neet.networking;

import io.netty.buffer.*;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Map;
import java.util.function.Consumer;

public class NetworkHandler {
    private static final Logger logger = LoggerFactory.getLogger("Neet-Network-Handler");
    private final OutgoingNetworkHandler outgoingNetworkHandler;
    private final Map<String, Consumer<ServerPacket>> serverReceivers = new Hashtable<>();
    private final Map<String, Consumer<ClientPacket>> clientReceivers = new Hashtable<>();

    public record ServerPacket(String id, MinecraftServer server, ServerPlayer fromPlayer, ByteBuf buffer, ByteBufInputStream stream) {}
    public record ClientPacket(String id, Minecraft client, ByteBuf buffer, ByteBufInputStream stream) {}

    public NetworkHandler(OutgoingNetworkHandler outgoingNetworkHandler) {
        this.outgoingNetworkHandler = outgoingNetworkHandler;
    }

    public void sendStreamToClient(String id, ByteBufOutputStream stream, ServerPlayer toPlayer) {
        sendBytesToClient(id, stream.buffer(), toPlayer);
    }

    public void sendBytesToClient(String id, ByteBuf data, ServerPlayer toPlayer) {
        outgoingNetworkHandler.sendClient(id, data, toPlayer);
    }

    public void sendBytesToClient(String id, Consumer<ByteBuf> dataWriter, ServerPlayer toPlayer){
        ByteBuf buffer = new PooledByteBufAllocator().buffer();
        dataWriter.accept(buffer);
        sendBytesToClient(id, buffer, toPlayer);
    }

    public void sendStreamToClient(String id, Consumer<ByteBufOutputStream> streamWriter, ServerPlayer toPlayer) {
        ByteBuf buffer;
        try (ByteBufOutputStream stream = new ByteBufOutputStream(new PooledByteBufAllocator().buffer())) {
            streamWriter.accept(stream);
            buffer = stream.buffer();
        }catch (IOException exception){
            throw new RuntimeException(exception);
        }
        sendBytesToClient(id, buffer, toPlayer);
    }

    public void sendStreamToServer(String id, ByteBufOutputStream stream) {
        sendBytesToServer(id, stream.buffer());
    }

    public void sendBytesToServer(String id, ByteBuf data) {
        outgoingNetworkHandler.sendServer(id, data);
    }

    public void sendBytesToServer(String id, Consumer<ByteBuf> dataWriter){
        ByteBuf buffer = new PooledByteBufAllocator().buffer();
        dataWriter.accept(buffer);
        sendBytesToServer(id, buffer);
    }

    public void sendStreamToServer(String id, Consumer<ByteBufOutputStream> streamWriter) {
        ByteBuf buffer;
        try (ByteBufOutputStream stream = new ByteBufOutputStream(new PooledByteBufAllocator().buffer())) {
            streamWriter.accept(stream);
            buffer = stream.buffer();
        }catch (IOException exception){
            throw new RuntimeException(exception);
        }
        sendBytesToServer(id, buffer);
    }

    public void receiveOnServer(String id, Consumer<ServerPacket> action) {
        serverReceivers.put(id, action);
    }

    public void receiveOnClient(String id, Consumer<ClientPacket> action) {
        clientReceivers.put(id, action);
    }

    @ApiStatus.Internal
    public void onReceiveServer(String id, MinecraftServer server, ServerPlayer fromPlayer, ByteBuf buffer) {
        try (ByteBufInputStream stream = new ByteBufInputStream(buffer)) {
            serverReceivers.getOrDefault(id, (ignored) -> logger.warn("Received server-bound packet \"{}\" with no receiver", id)).accept(new ServerPacket(
                    id,
                    server,
                    fromPlayer,
                    buffer,
                    stream
            ));
        }catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

    @ApiStatus.Internal
    public void onReceiveClient(String id, Minecraft client, ByteBuf buffer) {
        try (ByteBufInputStream stream = new ByteBufInputStream(buffer)) {
            clientReceivers.getOrDefault(id, (ignored) -> logger.warn("Received client-bound packet \"{}\" with no receiver", id)).accept(new ClientPacket(
                    id,
                    client,
                    buffer,
                    stream
            ));
        }catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }
}
