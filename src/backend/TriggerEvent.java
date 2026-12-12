package backend;

import java.util.EventObject;

/**
 * An object which stores event data of a trigger to be passed during a collision to listeners.
 */
public class TriggerEvent extends EventObject {
    final Hitbox source; //The source
    final Hitbox other; //The other hitbox

    /**
     * Data that is sent when a trigger detects a collision.
     * @param source The hitbox which detected the collision
     * @param other The hitbox collided with.
     */
    public TriggerEvent(Hitbox source, Hitbox other){
        super(source);
        this.source = source;
        this.other = other;
    }
}