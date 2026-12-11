package backend;

import java.util.*;

/**
 * The camera which follows the player's car, which acts as a reference point for the renderer as well as
 * the field of view.
 */
public class Camera extends GameObject{
    private final Car target;
    private final double maxZoom = 0.7;
    private final double minZoom = 0.3;
    private final double maxSpeedForZoom = 150;
    private final double maxOffsetX = 10;
    private final double baseOffsetY = 10;
    private final double maxLeadDistance = 10;
    private long cooldown = 0;
    private Vector3 currentOffset = new Vector3();

    private CameraState currentState = CameraState.NormalTracking;
    private final Graph<CameraState> cameraStates = new Graph<>();

    /**
     * Creates a camera which follows a target to act as a reference point for rendering.
     * @param target the target the camera should follow
     */
    public Camera(Car target){
        this.target = target;
        createCameraGraphEdges();
    }

    public void switchCameraPerspective(int input) {
        int debounce = 20;
        switch (input) {
            case 0 -> {
                if(cooldown <= 0){
                    currentState = cameraStates.getNeighbors(currentState).get(0) == null ?
                            currentState : cameraStates.getNeighbors(currentState).get(0);
                    cooldown += debounce;
                }
            }
            case 1 -> {
                if(cooldown <= 0){
                    currentState = cameraStates.getNeighbors(currentState).get(1) == null ?
                            currentState : cameraStates.getNeighbors(currentState).get(1);
                    cooldown += debounce;
                }
            }
            case 2 -> {
                if(cooldown <= 0){
                    currentState = cameraStates.getNeighbors(currentState).get(2) == null ?
                            currentState : cameraStates.getNeighbors(currentState).get(2);
                    cooldown += debounce;
                }
            }
            case 3 -> {
                if(cooldown <= 0){
                    currentState = cameraStates.getNeighbors(currentState).get(3) == null ?
                            currentState : cameraStates.getNeighbors(currentState).get(3);
                    cooldown += debounce;
                }
            }
            default -> {return;}
        }
    }

    /**
     * late update is called once every frame, after update().
     *
     * Handles the change in position and zoom for the camera object.
     */
    public void lateUpdate(){
        double speed = target.rigidBody.linearVelocity.magnitude();
        double normalizedSpeed = Math.min(speed / maxSpeedForZoom, 1);
        double zoom = maxZoom - normalizedSpeed * (maxZoom - minZoom);

        double lead = normalizedSpeed * maxLeadDistance;

        this.transform.position.y = target.transform.position.y + baseOffsetY + lead;
        this.transform.position.x = Math.clamp(Methods.lerp(0, target.transform.position.x, 0.1), -maxOffsetX, maxOffsetX);
        this.transform.position.z = zoom;

        Vector3 newOffset = cameraOffset();
        currentOffset = new Vector3(
                Methods.lerp(currentOffset.x, newOffset.x, 0.2),
                Methods.lerp(currentOffset.y, newOffset.y, 0.2),
                0);
        this.transform.position = this.transform.position.add(currentOffset);

        cooldown = (long) (cooldown - Timing.deltaTime());
    }

    private Vector3 cameraOffset() {
        double offset = 25;
        Vector3 offsetDirection = new Vector3();
        switch(currentState){
            case TrackTopLeft -> offsetDirection = new Vector3(-offset, offset, 0);
            case TrackAhead -> offsetDirection = new Vector3(0, offset, 0);
            case TrackTopRight -> offsetDirection = new Vector3(offset, offset, 0);
            case TrackLeft -> offsetDirection = new Vector3(-offset, 0, 0);
            case NormalTracking -> offsetDirection = new Vector3(0, 0, 0);
            case TrackRight -> offsetDirection = new Vector3(offset, 0, 0);
            case TrackBackLeft -> offsetDirection = new Vector3(-offset, -offset, 0);
            case TrackBehind -> offsetDirection = new Vector3(0, -offset, 0);
            case TrackBackRight -> offsetDirection = new Vector3(offset, -offset, 0);
        }
        return offsetDirection;
    }

    private void createCameraGraphEdges(){
        //ArrayLists have a length of 4. 0 is up, 1 is down, 2 is left, 3 is right

        //region Top left
        cameraStates.addEdge(CameraState.TrackTopLeft, null);
        cameraStates.addEdge(CameraState.TrackTopLeft, CameraState.TrackLeft);
        cameraStates.addEdge(CameraState.TrackTopLeft, null);
        cameraStates.addEdge(CameraState.TrackTopLeft, CameraState.TrackAhead);
        //endregion

        //region Top
        cameraStates.addEdge(CameraState.TrackAhead, null);
        cameraStates.addEdge(CameraState.TrackAhead, CameraState.NormalTracking);
        cameraStates.addEdge(CameraState.TrackAhead, CameraState.TrackTopLeft);
        cameraStates.addEdge(CameraState.TrackAhead, CameraState.TrackTopRight);
        //endregion

        //region Top right
        cameraStates.addEdge(CameraState.TrackTopRight, null);
        cameraStates.addEdge(CameraState.TrackTopRight, CameraState.TrackRight);
        cameraStates.addEdge(CameraState.TrackTopRight, CameraState.TrackAhead);
        cameraStates.addEdge(CameraState.TrackTopRight, null);
        //endregion

        //region Left
        cameraStates.addEdge(CameraState.TrackLeft, CameraState.TrackTopLeft);
        cameraStates.addEdge(CameraState.TrackLeft, CameraState.TrackBackLeft);
        cameraStates.addEdge(CameraState.TrackLeft, null);
        cameraStates.addEdge(CameraState.TrackLeft, CameraState.NormalTracking);
        //endregion

        //region Center
        cameraStates.addEdge(CameraState.NormalTracking, CameraState.TrackAhead);
        cameraStates.addEdge(CameraState.NormalTracking, CameraState.TrackBehind);
        cameraStates.addEdge(CameraState.NormalTracking, CameraState.TrackLeft);
        cameraStates.addEdge(CameraState.NormalTracking, CameraState.TrackRight);
        //endregion

        //region Right
        cameraStates.addEdge(CameraState.TrackRight, CameraState.TrackTopRight);
        cameraStates.addEdge(CameraState.TrackRight, CameraState.TrackBackRight);
        cameraStates.addEdge(CameraState.TrackRight, CameraState.NormalTracking);
        cameraStates.addEdge(CameraState.TrackRight, null);
        //endregion

        //region Bottom left
        cameraStates.addEdge(CameraState.TrackBackLeft, CameraState.TrackLeft);
        cameraStates.addEdge(CameraState.TrackBackLeft, null);
        cameraStates.addEdge(CameraState.TrackBackLeft, null);
        cameraStates.addEdge(CameraState.TrackBackLeft, CameraState.TrackBehind);
        //endregion

        //region Behind
        cameraStates.addEdge(CameraState.TrackBehind, CameraState.NormalTracking);
        cameraStates.addEdge(CameraState.TrackBehind, null);
        cameraStates.addEdge(CameraState.TrackBehind, CameraState.TrackBackLeft);
        cameraStates.addEdge(CameraState.TrackBehind, CameraState.TrackBackRight);
        //endregion

        //region Back right
        cameraStates.addEdge(CameraState.TrackBackRight, CameraState.TrackRight);
        cameraStates.addEdge(CameraState.TrackBackRight, null);
        cameraStates.addEdge(CameraState.TrackBackRight, CameraState.TrackBehind);
        cameraStates.addEdge(CameraState.TrackBackRight, null);
        //endregion
    }
}

enum CameraState{
    TrackTopLeft, TrackAhead, TrackTopRight,
    TrackLeft,   NormalTracking, TrackRight,
    TrackBackLeft, TrackBehind, TrackBackRight
}

/**
 * A Graph class implemented manually to control the camera view
 * @param <CameraState> The camera view enum.
 */
class Graph<CameraState> {
    private final Map<CameraState, List<CameraState>> adjacencyList;

    public Graph() {
        adjacencyList = new HashMap<>();
    }

    public void addNode(CameraState node) {
        if(!adjacencyList.containsKey(node)) adjacencyList.put(node, new ArrayList<>());
    }

    public void addEdge(CameraState from, CameraState to) {
        if (!adjacencyList.containsKey(from)) addNode(from);
        if (!adjacencyList.containsKey(to)) addNode(to);
        adjacencyList.get(from).add(to);
    }

    public List<CameraState> getNeighbors(CameraState node) {
        return adjacencyList.get(node);
    }
}