package backend;

/**
 * A data container class which allows representation of an object's physical states.
 */
public class Transform {
    public Vector3 position;
    public Vector3 size;
    public double orientation;

    /**
     * Initializes a new transform at the origin, with the default size, with no rotation.
     */
    public Transform(){
        position = new Vector3(0,0, 0);
        size = new Vector3(1,1, 1);
        orientation = 0;
    }

    /**
     * Initializes a new transform with an initial position, scale, and rotation
     * @param position the initial position
     * @param size the initial scale
     * @param orientation the initial rotation angle
     */
    public Transform(Vector3 position, Vector3 size, double orientation){
        this.position = position;
        this.size = size;
        this.orientation = orientation;
    }

    /**
     * Creates an exact duplicate of another transform
     * @param other the transform to duplicate the parameters of
     */
    public Transform(Transform other){
        //copy the vectors so the duplicate doesn't share (and silently modify) the other transform's vectors
        //(this previously aliased other.position, and also copied position into size by mistake)
        this.position = other.position.copy();
        this.size = other.size.copy();
        this.orientation = other.orientation;
    }

    /**
     * Creates a unit vector Vector3 pointing forward from this transform.
     * @return a unit vector pointing forward.
     */
    public Vector3 up(){
        double rad = Math.toRadians(orientation);
        double x = -Math.sin(rad);
        double y = Math.cos(rad);
        return new Vector3(x,y,0);
    }

    /**
     * Creates a unit vector Vector3 pointing right from this transform.
     * @return a unit vector pointing right.
     */
    public Vector3 right(){
        double rad = Math.toRadians(orientation);
        double x = Math.cos(rad);
        double y = Math.sin(rad);
        return new Vector3(x,y,0);
    }
}
