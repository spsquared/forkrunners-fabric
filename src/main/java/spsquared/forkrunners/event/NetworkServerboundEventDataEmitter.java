package spsquared.forkrunners.event;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import org.slf4j.Logger;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import spsquared.forkrunners.ForkRunners;
import spsquared.forkrunners.network.Codecs;
import spsquared.forkrunners.network.payload.EventDataPayload;

/**
 * Network-enabled event emitter for server-bound events with data. Allows events emitted on the
 * client to be listened to on the client and server. Listeners can also track which player emitted
 * the event. <br>
 * <b>Listeners run on various threads</b>: client listeners run synchronously on the thread calling
 * {@code emit()}, server listeners run on the server thread when the packet arrives. Schedule
 * thread-sensitive work (modifying state) with {@code Minecraft.getInstance().execute(...)} or
 * {@code MinecraftServer#execute(...)}. <br>
 * <b>Emits here should NEVER be called on server code!</b>
 */
public final class NetworkServerboundEventDataEmitter<T> implements EventDataEmitter<T> {
    private static final Logger LOGGER = ForkRunners.LOGGER;

    private static final Map<Identifier, NetworkServerboundEventDataEmitter<?>> emitters = new HashMap<>();

    /**
     * Decode a received payload and run the server and player-aware listeners of the emitter it names.
     */
    public static void receiveServer(EventDataPayload payload, ServerPlayer sender) {
        Identifier ev = payload.event();
        NetworkServerboundEventDataEmitter<?> handler = emitters.get(ev);
        if (handler == null) {
            LOGGER.error("Could not handle event {} in NetworkServerboundEventDataEmitter", ev.toString());
            return;
        }
        @SuppressWarnings("unchecked")
        NetworkServerboundEventDataEmitter<Object> typed = (NetworkServerboundEventDataEmitter<Object>) handler;
        Object value;
        try {
            value = Codecs.decode(typed.codec, payload.data());
        } catch (Exception e) {
            LOGGER.atError().setCause(e).log("Failed to decode event {}", ev.toString());
            return;
        }
        for (Consumer<Object> listener : typed.serverListeners) {
            try {
                listener.accept(value);
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", ev.toString());
            }
        }
        for (BiConsumer<ServerPlayer, Object> listener : typed.playerListeners) {
            try {
                listener.accept(sender, value);
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", ev.toString());
            }
        }
    }

    private final Identifier id;
    private final StreamCodec<ByteBuf, T> codec;
    private final Set<BiConsumer<ServerPlayer, T>> playerListeners = new CopyOnWriteArraySet<>();
    private final Set<Consumer<T>> serverListeners = new CopyOnWriteArraySet<>();
    private final Set<Consumer<T>> clientListeners = new CopyOnWriteArraySet<>();

    public NetworkServerboundEventDataEmitter(String id, StreamCodec<ByteBuf, T> codec) {
        this.id = ForkRunners.id("ev_sbd/" + id);
        this.codec = codec;
        if (NetworkServerboundEventDataEmitter.emitters.putIfAbsent(this.id, this) != null) {
            throw new IllegalArgumentException("Cannot create duplicate NetworkServerboundEventDataEmitter with ID " + id);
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
        if (NetworkListenerThreadSide.isClientAdd(LOGGER, "NetworkServerboundData", id))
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

    /**
     * Add a server listener that receives the emitting player. Always runs on the server thread,
     * regardless of the thread adding it.
     *
     * @param callback Callback receiving the emitting player and event data
     * @return If the callback was added
     */
    public boolean addListener(BiConsumer<ServerPlayer, T> callback) {
        return callback != null && playerListeners.add(callback);
    }

    /**
     * Remove a listener added with {@link #addListener(BiConsumer)}.
     *
     * @param callback Callback receiving the emitting player and event data
     * @return If the callback was removed
     */
    public boolean removeListener(BiConsumer<ServerPlayer, T> callback) {
        return playerListeners.remove(callback);
    }

    @Override
    public void emit(T value) {
        LOGGER.debug("[NetworkServerboundData:{}] Emit to {} client listeners", this.id.toShortString(), clientListeners.size());
        // server listeners fire from the packet handler, including on the integrated host
        try {
            byte[] data = Codecs.encode(codec, value);
            ClientPlayNetworking.send(new EventDataPayload(id, data));
        } catch (Exception e) {
            LOGGER.atError().setCause(e).log("Failed to encode event {}", id.toString());
        }
        for (Consumer<T> listener : clientListeners) {
            try {
                listener.accept(value);
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", id.toString());
            }
        }
    }
}
