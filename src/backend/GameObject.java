package backend;
import Main.*;
import frontend.Sprite;

import java.util.HashMap;
import java.util.NoSuchElementException;

/**
 * A GameObject is any object in the game, acting as a base class with built-in functionalities.
 */
public class GameObject implements GlobalUpdate{
    public boolean active = true;
    public Sprite sprite;
    private final Transform transform;

    private final HashMap<ComponentReference, Component> components = new HashMap<>();
    /**
     * Constructs a new empty GameObject
     */
    public GameObject(){
        this.transform = new Transform();
    }

    /**
     * Constructs a new GameObject with an initial position, size, and orientation
     * @param position initial position
     * @param size initial scales
     * @param orientation initial angle
     */
    public GameObject(Vector3 position, Vector3 size, double orientation){
        this.transform = new Transform(position, size, orientation);
    }

    /**
     * Constructs a new GameObject with initial transform elements
     * @param transform initial transform elements
     */
    public GameObject(Transform transform){
        this.transform = transform;
    }

    /**
     * Cuts this GameObject from being accessible so it can be garbage collected.
     * Also releases everything that holds a static reference to it (its components' registrations and any
     * collision/trigger listener registrations), otherwise those static lists would keep it alive forever.
     */
    protected void destroy(){
        active = false;
        Main.removeFromUpdateListeners(this);
        for (Component component : components.values()) {
            component.onDestroy();
        }
        if (this instanceof CollisionListener listener) Hitbox.removeCollisionListener(listener);
        if (this instanceof TriggerListener listener) Hitbox.removeTriggerListener(listener);
    }

    /**
     * Get a component of a specific type, if it exists.
     * @param componentType The component type to search for.
     * @return The component, if found.
     * @throws NoSuchElementException Throws if the GameObject does not have a value for the component type key stored.
     */
    public Component getComponent(ComponentReference componentType) throws NoSuchElementException {
        Component component = components.get(componentType);
        if(component == null) throw new NoSuchElementException(this + " has no such component!");
        return component;
    }

    /**
     * Looks up a component without throwing.
     * @return the component, or null if this GameObject doesn't have one of that type.
     */
    Component findComponent(ComponentReference componentType) {
        return components.get(componentType);
    }

    /**
     * Add a component to this GameObject to contain.
     * A GameObject can only have one component of each type at any given time.
     * @param component The component to add. Its type is determined automatically.
     */
    public void addComponent(Component component) {
        ComponentReference reference = switch (component) {
            case Hitbox _ -> ComponentReference.HITBOX;
            case RigidBody _ -> ComponentReference.RIGIDBODY;
            default -> throw new IllegalArgumentException("Not a component!");
        };
        components.put(reference, component);
    }

    /**
     * An update call to each of this GameObject's components, which ensure that the higher-up update() is always called first.
     */
    @Override
    public final void hiddenUpdate() {
        for(Component component : components.values()) {
            if(component.active) component.update();
        }
    }

    /**
     * Get this GameObject's transform
     * @return this GameObject's transform
     */
    public Transform getTransform() {
        return this.transform;
    }
}

