package backend;

import java.util.EventObject;

public class CollisionEvent extends EventObject {
    Hitbox source;
    Hitbox other; //The other hitbox
    Vector3 sourceHitPosition; //The collision's position, relative to the source's parent GameObject's transform position.
    Vector3 otherHitPosition;
    Vector3 collisionNormal;

    /**
     * Data that is sent when a hitbox detects a collision.
     * @param source The hitbox which detected the collision
     * @param sourceHitPosition Where, relative to the hitbox's parent GameObject transform position, the source got collided with.
     * @param other The hitbox collided with.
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