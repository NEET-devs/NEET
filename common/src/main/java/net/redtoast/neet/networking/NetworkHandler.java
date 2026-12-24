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
    private final Map<Integer, Consumer<ServerPayload>> serverReceivers = new Hashtable<>();
    private final Map<Integer, Consumer<ClientPayload>> clientReceivers = new Hashtable<>();

    public record ServerPayload(MinecraftServer server, ServerPlayer fromPlayer, ByteBuf buffer, ByteBufInputStream stream) {}
    public record ClientPayload(Minecraft client, ByteBuf buffer, ByteBufInputStream stream) {}

    public NetworkHandler(OutgoingNetworkHandler outgoingNetworkHandler) {
        this.outgoingNetworkHandler = outgoingNetworkHandler;
    }

    public void sendStreamToClient(String id, ByteBufOutputStream stream, ServerPlayer toPlayer) {
        sendBytesToClient(id, stream.buffer(), toPlayer);
    }

    public void sendBytesToClient(String id, ByteBuf data, ServerPlayer toPlayer) {
        outgoingNetworkHandler.sendClient(id.hashCode(), data, toPlayer);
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
        outgoingNetworkHandler.sendServer(id.hashCode(), data);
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

    public void receiveOnServer(String id, Consumer<ServerPayload> action) {
        serverReceivers.put(id.hashCode(), action);
    }

    public void receiveOnClient(String id, Consumer<ClientPayload> action) {
        clientReceivers.put(id.hashCode(), action);
    }

    @ApiStatus.Internal
    public void onReceiveServer(int hash, MinecraftServer server, ServerPlayer fromPlayer, ByteBuf buffer) {
        try (ByteBufInputStream stream = new ByteBufInputStream(buffer)) {
            serverReceivers.getOrDefault(hash, (ignored) -> logger.warn("Received server-bound packet with no receiver")).accept(new ServerPayload(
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
    public void onReceiveClient(int hash, Minecraft client, ByteBuf buffer) {
        try (ByteBufInputStream stream = new ByteBufInputStream(buffer)) {
            clientReceivers.getOrDefault(hash, (ignored) -> logger.warn("Received client-bound packet with no receiver")).accept(new ClientPayload(
                    client,
                    buffer,
                    stream
            ));
        }catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }
}
