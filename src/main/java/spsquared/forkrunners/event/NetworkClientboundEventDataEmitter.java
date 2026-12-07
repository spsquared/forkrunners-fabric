package spsquared.forkrunners.event;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Consumer;
import org.slf4j.Logger;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import spsquared.forkrunners.ForkRunners;
import spsquared.forkrunners.network.Codecs;
import spsquared.forkrunners.network.FRNetworking;
import spsquared.forkrunners.network.payload.EventDataPayload;

/**
 * Network-enabled event emitter for client-bound events with data. Allows events emitted on the
 * server to be listened to on the client and server. <br>
 * <b>Listeners run on various threads</b>: server listeners run synchronously on the thread calling
 * {@code emit()}, client listeners run on the render thread when the packet arrives. Schedule
 * thread-sensitive work (modifying state) with {@code Minecraft.getInstance().execute(...)} or
 * {@code MinecraftServer#execute(...)}. <br>
 * <b>Emits here should NEVER be called on client code!</b>
 */
public final class NetworkClientboundEventDataEmitter<T> implements EventDataEmitter<T> {
    private static final Logger LOGGER = ForkRunners.LOGGER;

    private static final Map<Identifier, NetworkClientboundEventDataEmitter<?>> emitters = new HashMap<>();

    /**
     * Decode a received payload and run the client listeners of the emitter it names.
     */
    public static void receiveClient(EventDataPayload payload) {
        Identifier ev = payload.event();
        NetworkClientboundEventDataEmitter<?> handler = emitters.get(ev);
        if (handler == null) {
            LOGGER.error("Could not handle event {} in NetworkClientboundEventDataEmitter", ev.toString());
            return;
        }
        @SuppressWarnings("unchecked")
        NetworkClientboundEventDataEmitter<Object> typed = (NetworkClientboundEventDataEmitter<Object>) handler;
        Object value;
        try {
            value = Codecs.decode(typed.codec, payload.data());
        } catch (Exception e) {
            LOGGER.atError().setCause(e).log("Failed to decode event {}", ev.toString());
            return;
        }
        for (Consumer<Object> listener : typed.clientListeners) {
            try {
                listener.accept(value);
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", ev.toString());
            }
        }
    }

    private final Identifier id;
    private final StreamCodec<ByteBuf, T> codec;
    private final Set<Consumer<T>> serverListeners = new CopyOnWriteArraySet<>();
    private final Set<Consumer<T>> clientListeners = new CopyOnWriteArraySet<>();

    public NetworkClientboundEventDataEmitter(String id, StreamCodec<ByteBuf, T> codec) {
        this.id = ForkRunners.id("ev_cbd/" + id);
        this.codec = codec;
        if (NetworkClientboundEventDataEmitter.emitters.putIfAbsent(this.id, this) != null) {
            throw new IllegalArgumentException("Cannot create duplicate NetworkClientboundEventDataEmitter with ID " + id);
        }
    }

    /**
     * {@inheritDoc}<br>
     * To address problems with double-firing on integrated servers, the client/server thread side is
     * decided by the calling thread. Calling {@code addListener} on render thread adds a client listener,
     * all other calls default to server listeners. <br> To prevent misclassification, add listeners at
     * runtime from the server or render thread (e.g. {@code setLevel}, {@code SERVER_STARTING}); <b>adds
     * during mod init become server listeners</b>.
     */
    @Override
    public boolean addListener(Consumer<T> callback) {
        if (callback == null)
            return false;
        if (NetworkListenerThreadSide.isClientAdd(LOGGER, "NetworkClientboundData", id))
            return clientListeners.add(callback);
        return serverListeners.add(callback);
    }

    /**
     * {@inheritDoc}<br>
     * Removes the listener from both sides.
     */
    @Override
    public boolean removeListener(Consumer<T> callback) {
        return clientListeners.remove(callback) | serverListeners.remove(callback);
    }

    @Override
    public void emit(T value) {
        LOGGER.debug("[NetworkClientboundData:{}] Emit to {} server listeners", this.id.toShortString(), serverListeners.size());
        // client listeners fire from the packet handler, including on the integrated host
        try {
            byte[] data = Codecs.encode(codec, value);
            FRNetworking.sendToAllClients(new EventDataPayload(id, data));
        } catch (Exception e) {
            LOGGER.atError().setCause(e).log("Failed to encode event {}", id.toString());
        }
        for (Consumer<T> listener : serverListeners) {
            try {
                listener.accept(value);
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", id.toString());
            }
        }
    }

    /**
     * Emit to one player. Only reaches that player's client listeners.
     */
    public void emitTo(ServerPlayer player, T value) {
        try {
            byte[] data = Codecs.encode(codec, value);
            ServerPlayNetworking.send(player, new EventDataPayload(id, data));
        } catch (Exception e) {
            LOGGER.atError().setCause(e).log("Failed to encode event {}", id.toString());
        }
    }

    /**
     * Emit to one player by UUID. Only reaches that player's client listeners.
     */
    public void emitTo(UUID uuid, T value) {
        try {
            byte[] data = Codecs.encode(codec, value);
            FRNetworking.sendToClient(uuid, new EventDataPayload(id, data));
        } catch (Exception e) {
            LOGGER.atError().setCause(e).log("Failed to encode event {}", id.toString());
        }
    }
}
