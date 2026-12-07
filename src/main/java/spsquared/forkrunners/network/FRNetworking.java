package spsquared.forkrunners.network;

import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import spsquared.forkrunners.ForkRunners;
import spsquared.forkrunners.event.NetworkServerboundEventDataEmitter;
import spsquared.forkrunners.event.NetworkServerboundEventEmitter;
import spsquared.forkrunners.network.payload.EventDataPayload;
import spsquared.forkrunners.network.payload.EventPayload;

/**
 * Registers event payload types and serverbound event receivers, tracks the running server, and
 * sends payloads to clients. Clientbound receivers and the render thread check are set by the client
 * entrypoint.
 */
public final class FRNetworking {
    private FRNetworking() {}

    private static volatile MinecraftServer server;
    private static volatile BooleanSupplier renderThreadCheck = () -> false;

    public static void init() {
        PayloadTypeRegistry.clientboundPlay().register(EventPayload.TYPE, EventPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EventDataPayload.TYPE, EventDataPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EventPayload.TYPE, EventPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EventDataPayload.TYPE, EventDataPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(EventPayload.TYPE, (payload, ctx) -> NetworkServerboundEventEmitter.receiveServer(payload, ctx.player()));
        ServerPlayNetworking.registerGlobalReceiver(EventDataPayload.TYPE, (payload, ctx) -> NetworkServerboundEventDataEmitter.receiveServer(payload, ctx.player()));
        ServerLifecycleEvents.SERVER_STARTING.register(s -> FRNetworking.server = s);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> FRNetworking.server = null);
    }

    /**
     * Set the check for the client render thread. Only the client entrypoint sets this; dedicated
     * servers keep the default, which is always false.
     */
    public static void setRenderThreadCheck(BooleanSupplier check) {
        FRNetworking.renderThreadCheck = check;
    }

    /** Returns true on the client's render thread. Always false on dedicated servers. */
    public static boolean isRenderThread() {
        return renderThreadCheck.getAsBoolean();
    }

    /** Returns true on the running server's main thread. */
    public static boolean isServerThread() {
        MinecraftServer s = FRNetworking.server;
        return s != null && s.isSameThread();
    }

    /**
     * Send a payload to a player by UUID
     *
     * @param uuid UUID of target player
     * @param payload Payload
     */
    public static void sendToClient(UUID uuid, CustomPacketPayload payload) {
        MinecraftServer s = FRNetworking.server;
        if (s == null) {
            ForkRunners.LOGGER.error("Attempted to send network packets with no running server, dropping packet.");
            return;
        }
        ServerPlayer player = s.getPlayerList().getPlayer(uuid);
        if (player == null) {
            ForkRunners.LOGGER.warn("Attempted to send network packet to offline player, dropping packet.");
            return;
        }
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Send a payload to all players on the server
     *
     * @param payload Payload
     */
    public static void sendToAllClients(CustomPacketPayload payload) {
        MinecraftServer s = FRNetworking.server;
        if (s == null) {
            ForkRunners.LOGGER.error("Attempted to send network packets with no running server, dropping packets.");
            return;
        }
        for (ServerPlayer player : s.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
