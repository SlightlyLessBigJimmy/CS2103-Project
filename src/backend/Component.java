package backend;

public abstract class Component implements GlobalUpdate{
    boolean active = true;

    /**
     * Called once when the GameObject this component is attached to is destroyed.
     * Components that register themselves anywhere static must unregister here, or they will never be garbage collected.
     */
    void onDestroy() {}
}
