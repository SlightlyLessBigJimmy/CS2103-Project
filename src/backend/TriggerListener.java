package backend;

import java.util.EventListener;

/**
 * Interface defines those who wish to be notified of interactions with trigger type hit boxes.
 *
 * Implementations should treat the references within each hit box as immutable.
 */
public interface TriggerListener extends EventListener {
    /**
     * Method which receives a TriggerEvent whenever a hitbox finds a collision.
     * @param e collision data
     */
    void triggered(TriggerEvent e);
}