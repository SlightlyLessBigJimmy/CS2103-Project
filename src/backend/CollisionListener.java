package backend;

import java.util.EventListener;

/**
 * Interface defines those who wish to be notified of interactions with non-trigger type hit boxes.
 *
 * Implementations should treat the references within each hit box as immutable.
 */
public interface CollisionListener extends EventListener {
    /**
     * Method which receives a CollisionEvent whenever a hitbox finds a collision.
     * @param e collision data
     */
    void collided(CollisionEvent e);
}