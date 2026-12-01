package backend;

import java.util.EventListener;

public interface GlobalUpdate extends EventListener {
    /**
     * Update is called once per frame. Can be implemented optionally.
     */
    default void update() {}

    /**
     * Start is called once when instantiated, Can be implemented optionally.
     */
    default void start() {}
}
