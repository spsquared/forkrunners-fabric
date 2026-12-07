package spsquared.forkrunners.event;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import org.slf4j.Logger;
import spsquared.forkrunners.ForkRunners;

/**
 * Thread-local event emitter. Emit events to subscribers/listeners.
 */
public final class LocalEventEmitter implements EventEmitter {
    private static final Logger LOGGER = ForkRunners.LOGGER;

    public final String name;
    private final Set<Runnable> listeners = new CopyOnWriteArraySet<>();
    private boolean logEmits = true;

    public LocalEventEmitter() {
        this("unnamed");
    }

    public LocalEventEmitter(String name) {
        this.name = name;
    }

    public LocalEventEmitter(String name, boolean logEmits) {
        this.name = name;
        this.logEmits = logEmits;
    }

    @Override
    public boolean addListener(Runnable callback) {
        return callback != null && listeners.add(callback);
    }

    @Override
    public boolean removeListener(Runnable callback) {
        return listeners.remove(callback);
    }

    @Override
    public void emit() {
        if (this.logEmits)
            LOGGER.debug("[Local:{}] Emit to {} listeners", this.name, listeners.size());
        for (Runnable listener : listeners) {
            try {
                listener.run();
            } catch (Exception e) {
                LOGGER.atError().setCause(e).log("Error in event listener");
            }
        }
    }
}
