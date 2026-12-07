package spsquared.forkrunners.event;

import java.util.function.Consumer;

/**
 * Emit events to subscribers/listeners with data attached.
 */
public interface EventDataEmitter<T> {
    /**
     * Add a listener. Adding the same reference many times returns false and does nothing.
     *
     * @param callback Callback runnable
     * @return If the callback was added
     */
    boolean addListener(Consumer<T> callback);

    /**
     * Remove a listener. This must be the same reference passed to {@code addListener()}.
     *
     * @param callback Callback runnable
     * @return If the callback was removed
     */
    boolean removeListener(Consumer<T> callback);

    /**
     * Fire all event listeners attached with the same data reference.
     */
    void emit(T value);
}
