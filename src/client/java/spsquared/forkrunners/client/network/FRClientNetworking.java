package spsquared.forkrunners.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import spsquared.forkrunners.event.NetworkClientboundEventDataEmitter;
import spsquared.forkrunners.event.NetworkClientboundEventEmitter;
import spsquared.forkrunners.network.FRNetworking;
import spsquared.forkrunners.network.payload.EventDataPayload;
import spsquared.forkrunners.network.payload.EventPayload;

/**
 * Registers clientbound event receivers and the render thread check used by network event emitters.
 */
public final class FRClientNetworking {
    private FRClientNetworking() {}

    public static void init() {
        FRNetworking.setRenderThreadCheck(() -> Minecraft.getInstance() != null && Minecraft.getInstance().isSameThread());
        ClientPlayNetworking.registerGlobalReceiver(EventPayload.TYPE, (payload, ctx) -> NetworkClientboundEventEmitter.receiveClient(payload));
        ClientPlayNetworking.registerGlobalReceiver(EventDataPayload.TYPE, (payload, ctx) -> NetworkClientboundEventDataEmitter.receiveClient(payload));
    }
}
