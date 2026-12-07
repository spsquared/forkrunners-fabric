package spsquared.forkrunners.event;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Consumer;
import org.slf4j.Logger;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import spsquared.forkrunners.ForkRunners;
import spsquared.forkrunners.network.payload.EventPayload;

/**
 * Network-enabled event emitter for server-bound events. Allows events emitted on the client to be
 * listened to on the client and server. Listeners can also track which player emitted the event.
 * <br>
 * <b>Listeners run on various threads</b>: client listeners run synchronously on the thread calling
 * {@code emit()}, server listeners run on the server thread when the packet arrives. Schedule
 * thread-sensitive work (modifying state) with {@code Minecraft.getInstance().execute(...)} or
 * {@code MinecraftServer#execute(...)}. <br>
 * <b>Emits here should NEVER be called on server code!</b>
 */
public final class NetworkServerboundEventEmitter implements EventEmitter {
    private static final Logger LOGGER = ForkRunners.LOGGER;

    private static final Map<Identifier, NetworkServerboundEventEmitter> emitters = new HashMap<>();

    /**
     * Run the server and player-aware listeners of the emitter named by a received payload.
     */
    public static void receiveServer(EventPayload payload, ServerPlayer sender) {
        Identifier ev = payload.event();
        NetworkServerboundEventEmitter handler = emitters.get(ev);
        if (handler == null) {
            LOGGER.error("Could not handle event {} in NetworkServerboundEventEmitter", ev.toString());
            return;
        }
        for (Runnable listener : handler.serverListeners) {
            try {
                listener.run();
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", ev.toString());
            }
        }
        for (Consumer<ServerPlayer> listener : handler.playerListeners) {
            try {
                listener.accept(sender);
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", ev.toString());
            }
        }
    }

    private final Identifier id;
    private final Set<Consumer<ServerPlayer>> playerListeners = new CopyOnWriteArraySet<>();
    private final Set<Runnable> serverListeners = new CopyOnWriteArraySet<>();
    private final Set<Runnable> clientListeners = new CopyOnWriteArraySet<>();

    public NetworkServerboundEventEmitter(String id) {
        this.id = ForkRunners.id("ev_sb/" + id);
        if (NetworkServerboundEventEmitter.emitters.putIfAbsent(this.id, this) != null) {
            throw new IllegalArgumentException("Cannot create duplicate NetworkServerboundEventEmitter with ID " + id);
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
    public boolean addListener(Runnable callback) {
        if (callback == null)
            return false;
        if (NetworkListenerThreadSide.isClientAdd(LOGGER, "NetworkServerbound", id))
            return clientListeners.add(callback);
        return serverListeners.add(callback);
    }

    /**
     * {@inheritDoc}<br>
     * Removes the listener from both sides.
     */
    @Override
    public boolean removeListener(Runnable callback) {
        return clientListeners.remove(callback) | serverListeners.remove(callback);
    }

    /**
     * Add a server listener that receives the emitting player. Always runs on the server thread,
     * regardless of the thread adding it.
     *
     * @param callback Callback receiving the emitting player
     * @return If the callback was added
     */
    public boolean addListener(Consumer<ServerPlayer> callback) {
        return callback != null && playerListeners.add(callback);
    }

    /**
     * Remove a listener added with {@link #addListener(Consumer)}.
     *
     * @param callback Callback receiving the emitting player
     * @return If the callback was removed
     */
    public boolean removeListener(Consumer<ServerPlayer> callback) {
        return playerListeners.remove(callback);
    }

    @Override
    public void emit() {
        LOGGER.debug("[NetworkServerbound:{}] Emit to {} client listeners", this.id.toShortString(), clientListeners.size());
        // server listeners fire from the packet handler, including on the integrated host
        ClientPlayNetworking.send(new EventPayload(id));
        for (Runnable listener : clientListeners) {
            try {
                listener.run();
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", id.toString());
            }
        }
    }
}
