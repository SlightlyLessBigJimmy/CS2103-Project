package backend;

public class Camera extends GameObject{
    private final Car target;
    private final double maxZoom = 1;
    private final double minZoom = 0.7;
    private final double maxSpeedForZoom = 150;
    private final double offsetBySpeedMultiplier = 10;

    public Camera(Car target){
        this.target = target;
    }
    public void lateUpdate(){
        double speed = target.rigidBody.linearVelocity.magnitude();
        double normalizedSpeed = Math.min(speed / maxSpeedForZoom, 1);
        double zoom = maxZoom - normalizedSpeed * (maxZoom - minZoom);
        Vector3 newPos = new Vector3();
        newPos.y = target.transform.position.y + 20 - (offsetBySpeedMultiplier * zoom);
        newPos.z = zoom;
        this.transform.position = newPos;
    }
}
