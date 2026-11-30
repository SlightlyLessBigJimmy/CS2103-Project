package backend;

import java.util.EventListener;

public interface CollisionListener extends EventListener {
    /**
     * Method which receives a CollisionEvent whenever a hitbox finds a collision.
     * @param e collision data
     */
    void collided(CollisionEvent e);
}