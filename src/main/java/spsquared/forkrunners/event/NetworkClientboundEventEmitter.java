package spsquared.forkrunners.event;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;
import org.slf4j.Logger;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import spsquared.forkrunners.ForkRunners;
import spsquared.forkrunners.network.FRNetworking;
import spsquared.forkrunners.network.payload.EventPayload;

/**
 * Network-enabled event emitter for client-bound events. Allows events emitted on the server to be
 * listened to on the client and server. <br>
 * <b>Listeners run on various threads</b>: server listeners run synchronously on the thread calling
 * {@code emit()}, client listeners run on the render thread when the packet arrives. Schedule
 * thread-sensitive work (modifying state) with {@code Minecraft.getInstance().execute(...)} or
 * {@code MinecraftServer#execute(...)}. <br>
 * <b>Emits here should NEVER be called on client code!</b>
 */
public final class NetworkClientboundEventEmitter implements EventEmitter {
    private static final Logger LOGGER = ForkRunners.LOGGER;

    private static final Map<Identifier, NetworkClientboundEventEmitter> emitters = new HashMap<>();

    /**
     * Run the client listeners of the emitter named by a received payload.
     */
    public static void receiveClient(EventPayload payload) {
        Identifier ev = payload.event();
        NetworkClientboundEventEmitter handler = emitters.get(ev);
        if (handler == null) {
            LOGGER.error("Could not handle event {} in NetworkClientboundEventEmitter", ev.toString());
            return;
        }
        for (Runnable listener : handler.clientListeners) {
            try {
                listener.run();
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", ev.toString());
            }
        }
    }

    private final Identifier id;
    private final Set<Runnable> serverListeners = new CopyOnWriteArraySet<>();
    private final Set<Runnable> clientListeners = new CopyOnWriteArraySet<>();

    public NetworkClientboundEventEmitter(String id) {
        this.id = ForkRunners.id("ev_cb/" + id);
        if (NetworkClientboundEventEmitter.emitters.putIfAbsent(this.id, this) != null) {
            throw new IllegalArgumentException("Cannot create duplicate NetworkClientboundEventEmitter with ID " + id);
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
        if (NetworkListenerThreadSide.isClientAdd(LOGGER, "NetworkClientbound", id))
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

    @Override
    public void emit() {
        LOGGER.debug("[NetworkClientbound:{}] Emit to {} server listeners", this.id.toShortString(), serverListeners.size());
        // client listeners fire from the packet handler, including on the integrated host
        FRNetworking.sendToAllClients(new EventPayload(id));
        for (Runnable listener : serverListeners) {
            try {
                listener.run();
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in listener for event {}", id.toString());
            }
        }
    }

    /**
     * Emit to one player by UUID. Only reaches that player's client listeners.
     */
    public void emitTo(UUID player) {
        FRNetworking.sendToClient(player, new EventPayload(id));
    }

    /**
     * Emit to one player. Only reaches that player's client listeners.
     */
    public void emitTo(ServerPlayer player) {
        ServerPlayNetworking.send(player, new EventPayload(id));
    }
}
