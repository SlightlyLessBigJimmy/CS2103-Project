package backend;

/**
 * A component is an addition to a GameObject with a single purpose, which receives updates every frame after its parent game object as long as it is active.
 * The component must destroy itself when its parent does to prevent memory leaking.
 */
public abstract class Component implements GlobalUpdate{
    protected final GameObject parentObject;
    boolean active = true;

    /**
     * When creating a new component, declare its parent GameObject.
     * @param parentObject the GameObject which this component is a child of.
     */
    public Component(GameObject parentObject){
        this.parentObject = parentObject;
    }

    /**
     * Called once when the GameObject this component is attached to is destroyed.
     * Components that register themselves anywhere static must unregister here, or they will never be garbage collected.
     */
    void onDestroy() {}

    /**
     * Get the parent object of the component.
     * @return The parent object of the component.
     */
    public GameObject getParentObject(){
        return this.parentObject;
    }
}
