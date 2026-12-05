package backend;
import Main.*;
import frontend.Sprite;

import java.util.HashMap;
import java.util.NoSuchElementException;

public class GameObject implements GlobalUpdate{
    public boolean active = true;
    public Transform transform;
    public Sprite sprite;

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
     * Cuts this GameObject from being accessible so it can be garbage collected
     */
    protected void destroy(){
        Main.removeFromUpdateListeners(this);
    }

    public Component getComponent(ComponentReference componentType) throws NoSuchElementException {
        if(!components.containsKey(componentType)) throw new NoSuchElementException(this + " has no such component!");
        return components.get(componentType);
    }

    public void addComponent(Component component) {
        ComponentReference reference = switch (component) {
            case Hitbox _ -> ComponentReference.HITBOX;
            case RigidBody _ -> ComponentReference.RIGIDBODY;
            default -> throw new IllegalArgumentException("Not a component!");
        };
        components.put(reference, component);
    }

    @Override
    public final void hiddenUpdate() {
        for(Component component : components.values()) {
            component.update();
        }
    }
}

