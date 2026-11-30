package backend;
import Main.*;
import frontend.Sprite;

public class GameObject implements GlobalUpdate{
    public boolean active = true;
    //a vector that points to the center of the object
    public Transform transform;
    public Sprite sprite;
    private String spriteId;
    private RigidBody rb;
    private Hitbox hitbox;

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

    /**
     * Get this GameObject's spriteId.
     * @return the GameObject's spriteId, or null if there is none.
     */
    public String getSpriteId() {return this.spriteId;}
}
