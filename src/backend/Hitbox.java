package backend;

import Main.Main;
import frontend.*;

import javax.swing.event.EventListenerList;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.NoSuchElementException;

public class Hitbox extends Component{
    private static final ArrayList<Hitbox> hitboxes = new ArrayList<>();

    private final ArrayList<Vector3> vertices; //Positions of vertices on hitboxes relative to their origins.
    private final double distanceFurthestVertex; //Helps with optimization, could also just precompute this later instead of on Hitbox creation

    private final GameObject parentObject; //The gameobject which this hitbox is attached to.
    private static final EventListenerList collisionListeners = new EventListenerList(); //A list of all collision listeners attached to this hitbox

    //used to test vertices
    private static final boolean displayVertices = false; //Less expensive but still kinda expensive
    private static final boolean displayEdges = false; //REALLY EXPENSIVE BECAUSE IT JUST DRAWS A LOT OF PNGS, DON'T USE IF IT CAN BE AVOIDED
    ArrayList<GameObject> verticesDisplay = new ArrayList<>();


    public Hitbox(ArrayList<Vector3> vertices, GameObject parentObject) {
        if (vertices.size() < 3) throw new IllegalArgumentException("Need at least 3 vertices in a hitbox.");
        this.vertices = vertices; //If there are duplicate vertices back to back, things break. Don't.
        this.parentObject = parentObject;
        this.distanceFurthestVertex = vertices.stream().max(
                (Comparator.comparing((Vector3 a) -> a.distance(parentObject.transform.position)))
        ).orElseThrow(() -> new IllegalStateException("Somehow there wasn't a furthest vertex!")).distance(parentObject.transform.position);
        parentObject.addComponent(this);
        hitboxes.add(this);
    }

    @Override
    public void update() {

        for(Hitbox hitbox : hitboxes) {
            if(hitbox == this) continue;
            try{
                this.intersects2D(hitbox);
            } catch (Exception _) {}
        }

        displayVertices();
        displayEdges();
    }

    private void displayVertices(){
        for(GameObject object : verticesDisplay) object.destroy();

        if(!displayVertices) return;

        for(Vector3 vertex : verticesWorldSpace(this)) {
            try{
                GameObject gameObject = new GameObject(new Transform(vertex, new Vector3(1,1,1), 0));
                gameObject.sprite = new Sprite("images/bush.png", gameObject);
                Main.addToUpdateListeners(gameObject);
                verticesDisplay.add(gameObject);
            } catch (IOException _) {}
        }
    }

    private ArrayList<GameObject> edgeDisplay = new ArrayList<>();

    private void displayEdges(){
        edgeDisplay = new ArrayList<>();

        if(!displayEdges) return;

        ArrayList<Vector3> edges = edges(this);
        ArrayList<Vector3> verticesWorldSpace = verticesWorldSpace(this);
        for(int i = 0; i < verticesWorldSpace.size(); i++) {
            for(int j = 1; j < 10; j++){
                try{
                    GameObject gameObject = new GameObject(new Transform(verticesWorldSpace.get(i).add(edges.get(i).multiply(j/10.0)), new Vector3(1,1,1), 0));
                    gameObject.sprite = new Sprite("images/bush.png", gameObject);
                    Main.addToUpdateListeners(gameObject);
                    verticesDisplay.add(gameObject);
                } catch (IOException _) {}
            }
        }
    }

    /**
     * Add a listener to this hitbox.
     * @param listener the object whose collided function will be called upon a collision.
     */
    public static void addCollisionListener(CollisionListener listener) {
        collisionListeners.add(CollisionListener.class, listener);
    }

    /**
     * Removes a listener from this hitbox.
     * @param listener the object whose collided function will be no longer be called upon a collision.
     */
    public static void removeCollisionListener(CollisionListener listener) {
        collisionListeners.remove(CollisionListener.class, listener);
    }

    private void onCollision(CollisionEvent e) {
        CollisionListener[] listeners = collisionListeners.getListeners(CollisionListener.class);
        for (CollisionListener listener : listeners) listener.collided(e);
    }

    /**
     * Determines this hitbox is colliding with another based on the first edge intersection found, or if a ray from the first point declares the shape
     * is completely inside the other.
     * @param other The other hitbox to check a collision with.
     * @throws NoIntersectionException if one shape is strictly inside the other.
     * @return If the hitboxes are colliding, based on a ray of the closest vertex of this hitbox.
     */
    public boolean intersects2D(Hitbox other) throws NoIntersectionException {
        if (filterFar(this, other)) return false;

        ArrayList<Vector3> thisVerts = verticesWorldSpace(this);
        ArrayList<Vector3> thisEdges = edges(this);

        ArrayList<Vector3> otherVerts = verticesWorldSpace(other);
        ArrayList<Vector3> otherEdges = edges(other);

        ArrayList<Vector3> intersectionPointsWorldSpace = new ArrayList<>();

        for(int i = 0; i < thisVerts.size(); i++) {
            Vector3 vert1 = thisVerts.get(i);
            Vector3 edge1 = thisEdges.get(i);
            for(int j = 0; j < otherVerts.size(); j++) {
                Vector3 vert2 = otherVerts.get(j);
                Vector3 edge2 = otherEdges.get(j);
                try{intersectionPointsWorldSpace.add(whereLinesIntersect(vert1, edge1, vert2, edge2));} catch (NoIntersectionException _) {}
                try{intersectionPointsWorldSpace.add(whereLinesIntersect(vert2, edge2, vert1, edge1));} catch (NoIntersectionException _) {}
            }
        }

        if(intersectionPointsWorldSpace.isEmpty()) {
            if(hitboxFullyInsideOther(thisVerts, otherVerts, otherEdges)) throw new NoIntersectionException("Hitbox is fully inside another!");
            else if(hitboxFullyInsideOther(otherVerts, thisVerts, thisEdges)) throw new NoIntersectionException("Hitbox is fully inside another!");
            else return false;
        }

        Vector3 meanIntersectionLocation = new Vector3();
        for(Vector3 intersection : intersectionPointsWorldSpace) {meanIntersectionLocation = meanIntersectionLocation.add(intersection);}
        meanIntersectionLocation = meanIntersectionLocation.divide(intersectionPointsWorldSpace.size());

        onCollision(new CollisionEvent(this, vertexLocalSpace(meanIntersectionLocation), other, other.vertexLocalSpace(meanIntersectionLocation)));

        return true;
    }

    /**
     * Returns true if a ray cast determines that the first vertex in shape A is
     * within the shape defined B. Used as a helper for intersects2D.
     * @param verticesA the vertices of the shape to determine if it's inside the other
     * @param verticesB the vertices of the potential outside shape
     * @param edgesB the edges of the potential outside shape
     * @return true if the first of A's vertices is within the shape of B.
     */
    private static boolean hitboxFullyInsideOther(
            ArrayList<Vector3> verticesA, ArrayList<Vector3> verticesB, ArrayList<Vector3> edgesB)
    {
        Vector3 ray = new Vector3(Math.random() + 1, Math.random() + 1, 0).normalized().multiply(Integer.MAX_VALUE);
        int intersections = 0;

        for (int i = 0; i < edgesB.size(); i++) {
            if (rayIntersect(verticesA.get(1), ray, verticesB.get(i), edgesB.get(i))) intersections++;
        }

        return intersections % 2 == 1;
    }

    /**A point on an edge can never be farther from the origin than the farthest vertex.
     * Return false immediately if the farthest vertices on a & b from their origins are not greater than or
     * equal to the current distance between their origins.
     *
     * @param a The first hitbox
     * @param b The second hitbox
     *
     * @return true if it's impossible for the two hitboxes to be colliding.
     */
    private static boolean filterFar(Hitbox a, Hitbox b) {
        return a.distanceFurthestVertex + b.distanceFurthestVertex < a.parentObject.transform.position.distance(b.parentObject.transform.position);
    }

    /**
     * Determine where a hitbox's vertices are in world space.
     * @param hitbox The hitbox whose vertices to map to world space
     * @return A list of the hitbox's vertices in world space.
     */
    private static ArrayList<Vector3> verticesWorldSpace(Hitbox hitbox) {
        @SuppressWarnings("unchecked") //What's the proper way to clone that doesn't need this suppression to not give a warning?
        ArrayList<Vector3> vertices = (ArrayList<Vector3>) hitbox.vertices.clone();
        ArrayList<Vector3> newVertices = new ArrayList<>();
        for (Vector3 vert : vertices) {
            vert = vert.multiply(hitbox.parentObject.transform.size); //To make sure that the hitboxes match up with scaling up
            vert = vert.rotate2D(hitbox.parentObject.transform.orientation);
            vert = vert.add(hitbox.parentObject.transform.position);
            newVertices.add(vert);
        }
        return newVertices;
    }

    /**
     * Converts a vertex from world space to the local space of this hitbox
     * @param vertex the vertex to change the position of
     * @return The vertex's position in the local space of this hitbox.
     */
    private Vector3 vertexLocalSpace(Vector3 vertex) {
        vertex = vertex.subtract(this.parentObject.transform.position);
        vertex = vertex.divide(this.parentObject.transform.size);
        vertex = vertex.unrotate2D(this.parentObject.transform.orientation);
        return vertex;
    }

    /**
     * Create vectors that draw from each vertex to the next one's, as though in a circular linked list.
     * @param hitbox The hitbox whose vertices to draw edges between
     * @return Vectors with magnitude and direction such that they draw from the corresponding vertex to the next one in the list.
     */
    private static ArrayList<Vector3> edges(Hitbox hitbox) {
        ArrayList<Vector3> vertices = verticesWorldSpace(hitbox);
        ArrayList<Vector3> edges = new ArrayList<>();
        for (int i = 0; i < vertices.size() - 1; i++) {
            edges.add(vertices.get(i).line(vertices.get(i + 1)));
        }
        edges.add(vertices.getLast().line(vertices.getFirst()));
        return edges;
    }

    /**
     * Determine if a ray intersects with a line segment
     *
     * @param point1 Ray's beginning
     * @param slopes1 Ray's direction
     * @param point2 Line segment's beginning
     * @param slopes2 Line segment's direction and magnitude
     *
     * @return If the ray intersects the line segment
     */
    private static boolean rayIntersect(Vector3 point1, Vector3 slopes1, Vector3 point2, Vector3 slopes2) {

        //Time the x is equal
        double t = (slopes2.x * (point2.y - point1.y) - slopes2.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);
        //Time the y is equal
        double s = (slopes1.x * (point2.y - point1.y) - slopes1.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);

        return s <= 1 && t >= 0 && s >= 0;
    }

    /**
     * Determine if a line segment intersects with another line segment
     *
     * @param point1 First line segment's beginning
     * @param slopes1 First line segment's direction and magnitude
     * @param point2 Second line segment's beginning
     * @param slopes2 Second line segment's direction and magnitude
     *
     * @return If the first line segment intersects the second line segment
     */
    private static boolean linesIntersect(Vector3 point1, Vector3 slopes1, Vector3 point2, Vector3 slopes2) {

        //Time the x is equal
        double t = (slopes2.x * (point2.y - point1.y) - slopes2.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);
        //Time the y is equal
        double s = (slopes1.x * (point2.y - point1.y) - slopes1.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);

        return t <= 1 && s <= 1 && t >= 0 && s >= 0;
    }

    /**
     * Determines where two lines intersect. Does not check to see if the lines actually intersect in their ranges.
     *
     * @param point1 First line segment's beginning
     * @param slopes1 First line segment's direction and magnitude
     * @param point2 Second line segment's beginning
     * @param slopes2 Second line segment's direction and magnitude
     *
     * @return Where the lines intersect,
     */
    private static Vector3 whereLinesIntersect(
            Vector3 point1, Vector3 slopes1, Vector3 point2, Vector3 slopes2
    ) throws NoIntersectionException{

        //Time the x is equal
        double t = (slopes2.x * (point2.y - point1.y) - slopes2.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);
        //Time the y is equal
        double s = (slopes1.x * (point2.y - point1.y) - slopes1.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);

        if( ! (t <= 1 && s <= 1 && t >= 0 && s >= 0)) throw new NoIntersectionException("Didn't intersect.");
        return new Vector3(point1.x + slopes1.x * t, point1.y + slopes1.y * t, 0);
    }

    /**
     * Returns the position of the center of the hitbox, assuming it's the GameObject.
     * @return GameObject's position, under the assumption that it's the center.
     */
    public Vector3 getCenter() {
        return this.parentObject.transform.position;
    }

    public RigidBody getRigidBody() throws NoSuchElementException {
        try{
            return ((RigidBody) this.parentObject.getComponent(ComponentReference.RIGIDBODY));
        } catch (NoSuchElementException _) {
            return new RigidBody();
        }
    }
}

