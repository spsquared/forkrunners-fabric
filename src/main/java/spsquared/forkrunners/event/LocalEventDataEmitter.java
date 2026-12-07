package spsquared.forkrunners.event;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Consumer;
import org.slf4j.Logger;
import spsquared.forkrunners.ForkRunners;

/**
 * Thread-local event emitter with data. Emit events to subscribers/listeners with data attached.
 */
public final class LocalEventDataEmitter<T> implements EventDataEmitter<T> {
    private static final Logger LOGGER = ForkRunners.LOGGER;

    public final String name;
    private final Set<Consumer<T>> listeners = new CopyOnWriteArraySet<>();
    private boolean logEmits = true;

    public LocalEventDataEmitter() {
        this("unnamed");
    }

    public LocalEventDataEmitter(String name) {
        this.name = name;
    }

    public LocalEventDataEmitter(String name, boolean logEmits) {
        this.name = name;
        this.logEmits = logEmits;
    }

    @Override
    public boolean addListener(Consumer<T> callback) {
        return callback != null && listeners.add(callback);
    }

    @Override
    public boolean removeListener(Consumer<T> callback) {
        return listeners.remove(callback);
    }

    @Override
    public void emit(T value) {
        if (this.logEmits)
            LOGGER.debug("[LocalData:{}] Emit to {} listeners", this.name, listeners.size());
        for (Consumer<T> listener : listeners) {
            try {
                listener.accept(value);
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in event listener");
            }
        }
    }
}
