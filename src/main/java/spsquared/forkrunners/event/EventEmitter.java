package spsquared.forkrunners.event;

/**
 * Emit events to subscribers/listeners.
 */
public interface EventEmitter {
    /**
     * Add a listener. Adding the same reference many times returns false and does nothing.
     *
     * @param callback Callback runnable
     * @return If the callback was added
     */
    boolean addListener(Runnable callback);

    /**
     * Remove a listener. This must be the same reference passed to {@code addListener()}.
     *
     * @param callback Callback runnable
     * @return If the callback was removed
     */
    boolean removeListener(Runnable callback);

    /**
     * Fire all event listeners attached.
     */
    void emit();
}
