package spsquared.forkrunners.event;

import org.slf4j.Logger;
import net.minecraft.resources.Identifier;
import spsquared.forkrunners.network.FRNetworking;

/**
 * Decides which side a network event listener belongs to from the thread adding it: the render
 * thread adds client listeners, any other thread adds server listeners.
 */
final class NetworkListenerThreadSide {
    private NetworkListenerThreadSide() {}

    /**
     * Check if a listener added from the current thread is a client listener. Logs adds from
     * threads that are neither the render thread nor the server thread as debug, and defaults to server.
     *
     * @param logger Logger of the emitter
     * @param emitterType Emitter name for the log prefix
     * @param id Event ID for the log prefix
     * @return True if the listener should be added as a client listener
     */
    static boolean isClientAdd(Logger logger, String emitterType, Identifier id) {
        if (FRNetworking.isRenderThread())
            return true;
        if (!FRNetworking.isServerThread())
            logger.debug("[{}:{}] Listener added from thread '{}', not identified as the render or server thread; adding as server listener", emitterType, id.toShortString(), Thread.currentThread().getName());
        return false;
    }
}
