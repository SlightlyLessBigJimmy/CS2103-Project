package backend;

import Main.Main;
import frontend.*;

import javax.swing.event.EventListenerList;
import javax.swing.table.TableRowSorter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

public class Hitbox extends Component{
    private static final ArrayList<Hitbox> hitboxes = new ArrayList<>();

    private final ArrayList<Vector3> vertices; //Positions of vertices on hitboxes relative to their origins.
    private final double distanceFurthestVertex; //Helps with optimization, could also just precompute this later instead of on Hitbox creation

    private final GameObject parentObject; //The game object which this hitbox is attached to.
    private static final EventListenerList collisionListeners = new EventListenerList(); //A list of all collision listeners
    private static final EventListenerList triggerListeners = new EventListenerList(); //A list of all trigger listeners
    private boolean movable = true;
    private boolean isTrigger = false;

    //used to test vertices
    private static final boolean displayVertices = true; //Less expensive but still kinda expensive
    private static final boolean displayEdges = false; //REALLY EXPENSIVE BECAUSE IT JUST DRAWS A LOT OF PNGS, DON'T USE IF IT CAN BE AVOIDED
    private static final String DEBUG_MARKER_IMAGE = "images/HitboxVertex.png";
    private static final int EDGE_MARKERS_PER_EDGE = 9;
    //Debug marker objects are created once and then moved every frame, instead of being destroyed and re-created every frame.
    private final ArrayList<GameObject> verticesDisplay = new ArrayList<>();
    private final ArrayList<GameObject> edgeDisplay = new ArrayList<>();

    //region constructors
    public Hitbox(ArrayList<Vector3> vertices, GameObject parentObject) {
        this(vertices, parentObject, true, false);
    }

    public Hitbox(ArrayList<Vector3> vertices, GameObject parentObject, boolean movable, boolean isTrigger) {
        if (vertices.size() < 3) throw new IllegalArgumentException("Need at least 3 vertices in a hitbox.");
        this.vertices = vertices; //If there are duplicate vertices back to back, things break. Don't.
        this.parentObject = parentObject;
        //Vertices are relative to the hitbox's origin, so measure from the origin (not wherever the parent happens to be right now).
        this.distanceFurthestVertex = vertices.stream().mapToDouble(Vector3::magnitude).max()
                .orElseThrow(() -> new IllegalStateException("Somehow there wasn't a furthest vertex!"));
        this.movable = movable;
        this.isTrigger = isTrigger;
        parentObject.addComponent(this);
        hitboxes.add(this);
    }
    //endregion

    /**
     * Called when the parent GameObject is destroyed. Unregisters this hitbox so it stops being collision-checked
     * and can be garbage collected, and removes any debug markers it created.
     */
    @Override
    void onDestroy() {
        hitboxes.remove(this);
        for (GameObject marker : verticesDisplay) marker.destroy();
        verticesDisplay.clear();
        for (GameObject marker : edgeDisplay) marker.destroy();
        edgeDisplay.clear();
    }

    @Override
    public void update() {

        for(Hitbox hitbox : hitboxes) {
            if(hitbox == this) continue;
            try{
                if(isTrigger) this.triggerIntersects2D(hitbox);
                else this.intersects2D(hitbox);
            } catch (Exception _) {}
        }

        displayVertices();
        displayEdges();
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

    /**
     * Add a listener to this hitbox.
     * @param listener the object whose collided function will be called upon a collision.
     */
    public static void addTriggerListener(TriggerListener listener) {
        triggerListeners.add(TriggerListener.class, listener);
    }

    /**
     * Removes a listener from this hitbox.
     * @param listener the object whose collided function will be no longer be called upon a collision.
     */
    public static void removeTriggerListener(TriggerListener listener) {
        triggerListeners.remove(TriggerListener.class, listener);
    }

    private void onCollision(CollisionEvent e) {
        CollisionListener[] listeners = collisionListeners.getListeners(CollisionListener.class);
        for (CollisionListener listener : listeners) listener.collided(e);
    }

    private void onTrigger(TriggerEvent e) {
        TriggerListener[] listeners = triggerListeners.getListeners(TriggerListener.class);
        for (TriggerListener listener : listeners) listener.triggered(e);
    }

    public boolean triggerIntersects2D(Hitbox other){
        if (filterFar(this, other)) return false; //cheap bounding-circle check before the expensive polygon test
        ArrayList<Vector3> thisVerts = verticesWorldSpace(this);
        if(!insidePoints(thisVerts, other).isEmpty()) {
            onTrigger(new TriggerEvent(this, other));
            return true;
        }
        ArrayList<Vector3> otherVerts = verticesWorldSpace(other);
        if(!insidePoints(otherVerts, this).isEmpty()) {
            onTrigger(new TriggerEvent(this, other));
            return true;
        }
        return false;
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
        if(this.isTrigger) return triggerIntersects2D(other);
        if(other.isTrigger) return false;

        //Create the vertices and edges of this hitbox
        ArrayList<Vector3> thisVerts = verticesWorldSpace(this);
        ArrayList<Vector3> thisEdges = edges(thisVerts);

        //Create the vertices and edges of the other hitbox
        ArrayList<Vector3> otherVerts = verticesWorldSpace(other);
        ArrayList<Vector3> otherEdges = edges(otherVerts);

        //Filter for all of this hitbox's vertices which are inside the other hitbox.
        ArrayList<Vector3> insideVerts = insidePoints(thisVerts, other);

        if(insideVerts.isEmpty()) return false; //Either no collision or this isn't the hitbox to check because its edge is being intersected with.
        if(insideVerts.size() == thisVerts.size()) throw new NoIntersectionException("Hitbox is fully inside another!"); //All the vertices are inside

        //Get all the edge intersections in world space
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

        //No edge crossings found (e.g. touching at a single point). Same outcome as before, without throwing and catching an exception.
        if(intersectionPointsWorldSpace.isEmpty()) return false;

        //filter back to back duplicates of the first from the weird math
        Vector3 temp = intersectionPointsWorldSpace.getFirst();
        for(int i = 1; i < intersectionPointsWorldSpace.size(); i++) {
            if(intersectionPointsWorldSpace.get(i).x == temp.x &&
                    intersectionPointsWorldSpace.get(i).y == temp.y
            ) {
                intersectionPointsWorldSpace.remove(i);
                i--;
            }
        }

        //If there's only one intersection, that means it's on a corner or some other edge case. Wait a frame to determine what the edge normal is.
        if(intersectionPointsWorldSpace.size() == 1) return true;

        //If we get more than 2 intersections along any edges, use the first two and the collision should sort itself out over n/2 frames.
        if(intersectionPointsWorldSpace.size() > 2) intersectionPointsWorldSpace = new ArrayList<>(intersectionPointsWorldSpace.subList(0,2));

        //Determine which vertex is deepest inside the other shape by making a triangle. The vector from the point which is normal to the line made by two
        //points of edge intersection has magnitude of depth and the direction to translate out of the shape.

        //Precompute the points as if the first were the origin
        final Vector3 firstPoint = intersectionPointsWorldSpace.getFirst();
        ArrayList<Vector3> insideVertsRelative = insideVerts.stream().map(vert -> vert.subtract(firstPoint)).collect(Collectors.toCollection(ArrayList::new));
        Vector3 secondPoint = intersectionPointsWorldSpace.getLast().subtract(intersectionPointsWorldSpace.getFirst());

        double base = firstPoint.line(intersectionPointsWorldSpace.get(1)).magnitude();

        Vector3 currentVertex = insideVertsRelative.stream().max(Comparator.comparingDouble(
                vert -> Math.abs(vert.x * secondPoint.y - vert.y * secondPoint.x) / (2.0 * base)
        )).orElseThrow(); //will probably never throw, just to make java happy.

        currentVertex = currentVertex.add(firstPoint);
        Vector3 edgeLine = firstPoint.line(intersectionPointsWorldSpace.get(1));
        Vector3 perpendicular = edgeLine.rotate2D(90).normalized();

        Vector3 nearestPointOnEdge = whereLinesIntersectUnchecked(currentVertex, perpendicular, firstPoint, firstPoint.line(intersectionPointsWorldSpace.get(1)));
        Vector3 normal = currentVertex.line(nearestPointOnEdge);

        if(movable){
            this.translate(normal);
        } else if (other.movable) {
            other.translate(normal.multiply(-1));
        }

        doCollision(this, other, currentVertex, normal);

        return true;
    }

    private void translate(Vector3 translation) {
       // if(translation.magnitude() > 1) System.out.println(translation);
        this.parentObject.transform.position = this.parentObject.transform.position.add(translation);
    }

    private void doCollision(Hitbox a, Hitbox b, Vector3 point, Vector3 normal) {
        onCollision(
                new CollisionEvent(a, a.vertexLocalSpace(point), b, b.vertexLocalSpace(point), normal.normalized())
        );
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

    private ArrayList<Vector3> insidePoints(ArrayList<Vector3> points, Hitbox other) {
        Vector3 ray = new Vector3(.1249, .1238, 0).normalized().multiply(Integer.MAX_VALUE);
        ArrayList<Vector3> insidePoints = new ArrayList<>();

        ArrayList<Vector3> otherVerts = verticesWorldSpace(other);
        ArrayList<Vector3> otherEdges = edges(otherVerts);
        for(Vector3 point : points){
            int intersections = 0;
            for(int i = 0; i < otherVerts.size(); i++) {
                intersections += rayIntersect(point, ray, otherVerts.get(i), otherEdges.get(i)) ? 1 : 0;
            }
            if(intersections % 2 == 1) insidePoints.add(point);
        }
        return insidePoints;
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
        //TODO: Optimize, cause for an optimization feature this is horrible
        double aLargeFactor = Math.max(a.parentObject.transform.size.x, a.parentObject.transform.size.y);
        double bLargeFactor = Math.max(b.parentObject.transform.size.x, b.parentObject.transform.size.y);

        return a.distanceFurthestVertex * aLargeFactor + b.distanceFurthestVertex * bLargeFactor
                < a.parentObject.transform.position.distance(b.parentObject.transform.position);
    }

    /**
     * Determine where a hitbox's vertices are in world space.
     * @param hitbox The hitbox whose vertices to map to world space
     * @return A list of the hitbox's vertices in world space.
     */
    private static ArrayList<Vector3> verticesWorldSpace(Hitbox hitbox) {
        //Vector3 math returns new vectors, so the local vertices are never modified and don't need to be cloned first.
        ArrayList<Vector3> newVertices = new ArrayList<>(hitbox.vertices.size());
        for (Vector3 vert : hitbox.vertices) {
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
     * @param vertices The world-space vertices (from verticesWorldSpace) to draw edges between. Passed in so they aren't recomputed.
     * @return Vectors with magnitude and direction such that they draw from the corresponding vertex to the next one in the list.
     */
    private static ArrayList<Vector3> edges(ArrayList<Vector3> vertices) {
        ArrayList<Vector3> edges = new ArrayList<>(vertices.size());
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
     * Determines where two lines intersect.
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

        double t = (slopes2.x * (point2.y - point1.y) - slopes2.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);
        double s = (slopes1.x * (point2.y - point1.y) - slopes1.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);

        if( ! (t <= 1 && s <= 1 && t >= 0 && s >= 0)) throw new NoIntersectionException("Didn't intersect.");
        return new Vector3(point1.x + slopes1.x * t, point1.y + slopes1.y * t, 0);
    }

    /**
     * Determines where two lines intersect. Does not check to see if the lines intersect in their ranges. Take t to be delta time if they're parallel.
     *
     * @param point1 First line segment's beginning
     * @param slopes1 First line segment's direction and magnitude
     * @param point2 Second line segment's beginning
     * @param slopes2 Second line segment's direction and magnitude
     *
     * @return Where the lines intersect,
     */
    private static Vector3 whereLinesIntersectUnchecked(
            Vector3 point1, Vector3 slopes1, Vector3 point2, Vector3 slopes2
    ){
        //Time the slopes are equal
        double t = (slopes2.x * (point2.y - point1.y) - slopes2.y * (point2.x - point1.x)) / (slopes2.x * slopes1.y - slopes1.x * slopes2.y);
        return new Vector3(point1.x + slopes1.x * t, point1.y + slopes1.y * t, 0);
    }

    /**
     * Checks for any hitboxes that intersect in a specific direction. Also checks for triggers as an optional
     * third parameter (default: true)
     * @param point the starting point of the ray
     * @param direction the direction to check for hitboxes.
     * @return if a ray did intersect something in its path.
     */
    public static boolean rayCast(Vector3 point, Vector3 direction) {
        direction = direction.normalized().multiply(Integer.MAX_VALUE);
        for(Hitbox hitbox : hitboxes) {
            ArrayList<Vector3> verts = verticesWorldSpace(hitbox);
            ArrayList<Vector3> edges = edges(verts);
            for(int i = 0; i < verts.size(); i++) {
                if(rayIntersect(point, direction, verts.get(i), edges.get(i))) return true;
            }
        }

        return false;
    }

    /**
     * Checks for any hitboxes that intersect in a specific direction. Also checks for triggers as an optional
     * third parameter (default: true)
     * @param point the starting point of the ray
     * @param direction the direction to check for hitboxes.
     * @return if a ray did intersect something in its path.
     */
    public static boolean rayCast(Vector3 point, Vector3 direction, boolean useTriggers) {
        direction = direction.normalized().multiply(Integer.MAX_VALUE);
        for(Hitbox hitbox : hitboxes) {
            if((!useTriggers) && (hitbox.isTrigger)) continue;
            ArrayList<Vector3> verts = verticesWorldSpace(hitbox);
            ArrayList<Vector3> edges = edges(verts);
            for(int i = 0; i < verts.size(); i++) {
                if(rayIntersect(point, direction, verts.get(i), edges.get(i))) return true;
            }
        }

        return false;
    }

    /**
     * Checks for any hitboxes that intersect in a specific direction.
     * @param point the starting point of the ray
     * @param direction the direction to check for hitboxes.
     * @param distance the length of the ray
     * @return if a ray did intersect something in its path.
     */
    public static boolean rayCast(Vector3 point, Vector3 direction, double distance) {
        direction = direction.normalized().multiply(distance);
        for(Hitbox hitbox : hitboxes) {
            ArrayList<Vector3> verts = verticesWorldSpace(hitbox);
            ArrayList<Vector3> edges = edges(verts);
            for(int i = 0; i < verts.size(); i++) {
                if(rayIntersect(point, direction, verts.get(i), edges.get(i))) return true;
            }
        }

        return false;
    }

    /**
     * Ray casts to search for one specific hitbox.
     * @param point the starting point of the ray
     * @param direction the direction to check for the hitbox.
     * @param hitbox the hitbox to search for.
     * @return if a ray did intersect the area.
     */
    public static boolean rayCastOneHitbox(Vector3 point, Vector3 direction, Hitbox hitbox) {
        direction = direction.normalized().multiply(Integer.MAX_VALUE);
        ArrayList<Vector3> verts = verticesWorldSpace(hitbox);
        ArrayList<Vector3> edges = edges(verts);
        for(int i = 0; i < verts.size(); i++) {
            if(rayIntersect(point, direction, verts.get(i), edges.get(i))) return true;
        }
        return false;
    }

    /**
     * Ray casts to search for one specific hitbox in a random direction.
     * @param point the starting point of the ray
     * @param hitbox the hitbox to search for.
     * @return if a ray did intersect the area.
     */
    public static boolean rayCastOneHitbox(Vector3 point, Hitbox hitbox) {
        Vector3 direction = new Vector3(.120398, .12940, 0).multiply(Integer.MAX_VALUE);
        ArrayList<Vector3> verts = verticesWorldSpace(hitbox);
        ArrayList<Vector3> edges = edges(verts);
        for(int i = 0; i < verts.size(); i++) {
            if(rayIntersect(point, direction, verts.get(i), edges.get(i))) return true;
        }
        return false;
    }


    /**
     * Returns the position of the center of the hitbox, assuming it's the GameObject.
     * @return GameObject's position, under the assumption that it's the center.
     */
    public Vector3 getCenter() {
        return this.parentObject.transform.position;
    }

    /**
     * @return the parent's RigidBody, or a throwaway dummy RigidBody if the parent doesn't have one.
     */
    public RigidBody getRigidBody() {
        //Look the component up directly instead of using exceptions for control flow (exceptions are slow to create).
        Component rigidBody = this.parentObject.findComponent(ComponentReference.RIGIDBODY);
        return rigidBody != null ? (RigidBody) rigidBody : new RigidBody();
    }

    public GameObject getParentObject(){
        return this.parentObject;
    }

    public void setMovable(boolean movable) {
        this.movable = movable;
    }

    //region debug displays
    private void displayVertices(){
        if(!displayVertices) return;
        syncDebugMarkers(verticesDisplay, verticesWorldSpace(this));
    }

    private void displayEdges(){
        if(!displayEdges) return;

        ArrayList<Vector3> verticesWorldSpace = verticesWorldSpace(this);
        ArrayList<Vector3> edges = edges(verticesWorldSpace);
        ArrayList<Vector3> positions = new ArrayList<>(verticesWorldSpace.size() * EDGE_MARKERS_PER_EDGE);
        for(int i = 0; i < verticesWorldSpace.size(); i++) {
            for(int j = 1; j <= EDGE_MARKERS_PER_EDGE; j++){
                positions.add(verticesWorldSpace.get(i).add(edges.get(i).multiply(j/10.0)));
            }
        }
        syncDebugMarkers(edgeDisplay, positions);
    }

    /**
     * Moves a pool of debug marker objects to the given positions, creating or destroying markers only when the
     * number of positions changes. Avoids allocating (and leaking) new GameObjects and Sprites every frame.
     */
    private static void syncDebugMarkers(ArrayList<GameObject> markers, ArrayList<Vector3> positions) {
        while (markers.size() < positions.size()) {
            GameObject marker = new GameObject(new Transform(new Vector3(), new Vector3(0.4,0.4,0.4), 0));
            marker.sprite = new Sprite(DEBUG_MARKER_IMAGE, marker, 9999, 0);
            Main.addToUpdateListeners(marker);
            markers.add(marker);
        }
        while (markers.size() > positions.size()) {
            markers.removeLast().destroy();
        }
        for (int i = 0; i < positions.size(); i++) {
            markers.get(i).transform.position = positions.get(i); //positions are freshly computed vectors, so no aliasing
        }
    }
//endregion
}

