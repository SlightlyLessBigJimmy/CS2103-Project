package backend;

import java.util.EventObject;

/**
 * An object which stores event data of a collision to be passed during a collision to listeners.
 */
public class CollisionEvent extends EventObject {
    final Hitbox source;
    final Hitbox other; //The other hitbox
    final Vector3 sourceHitPosition; //The collision's position, relative to the source's parent GameObject's transform position.
    final Vector3 otherHitPosition;
    final Vector3 collisionNormal;

    /**
     * Data that is sent when a hitbox detects a collision.
     * @param source The hitbox which detected the collision
     * @param sourceHitPosition Where, relative to (0,0) at 0 degrees rotation, the source hitbox was collided with.
     * @param other The hitbox collided with.
     * @param otherHitPosition Where, relative to (0,0) at 0 degrees rotation, the other hitbox was collided with.
     * @param collisionNormal the normal vector to the edge of the colliding hitboxes.
     */
    public CollisionEvent(Hitbox source, Vector3 sourceHitPosition, Hitbox other, Vector3 otherHitPosition, Vector3 collisionNormal){
        super(source);
        this.source = source;
        this.sourceHitPosition = sourceHitPosition;
        this.other = other;
        this.otherHitPosition = otherHitPosition;
        this.collisionNormal = collisionNormal;
    }
}