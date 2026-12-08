package backend;

import java.util.EventObject;

public class TriggerEvent extends EventObject {
    Hitbox source; //The source
    Hitbox other; //The other hitbox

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