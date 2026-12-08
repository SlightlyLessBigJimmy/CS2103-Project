package backend;

import java.util.EventListener;

public interface TriggerListener extends EventListener {
    /**
     * Method which receives a TriggerEvent whenever a hitbox finds a collision.
     * @param e collision data
     */
    void triggered(TriggerEvent e);
}