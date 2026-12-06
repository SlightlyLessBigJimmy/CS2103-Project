package backend;

import java.util.EventListener;

public interface GlobalUpdate extends EventListener {
    /**
     * Update is called once per frame. Can be implemented optionally.
     */
    default void update() {}
    /**
     * Update is called once per frame after update before lateUpdate. Should not be implemented typically, and is used strictly for some functional purposes.
     */
    default void hiddenUpdate() {}
    /**
     * Update is called once per frame, after update. Can be implemented optionally.
     */
    default void lateUpdate() {}//because ik someone is gonna ask if this is needed, I was having some issues with the camera being updated at different times in the order so this fixes it

    /**
     * Start is called once when instantiated, Can be implemented optionally.
     */
    default void start() {}
}
