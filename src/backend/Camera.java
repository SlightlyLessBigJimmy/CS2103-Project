package backend;

public class Camera extends GameObject{
    private final Car target;
    private final double maxZoom = 0.7;
    private final double minZoom = 0.3;
    private final double maxSpeedForZoom = 150;
    private final double baseOffsetY = 10;
    private final double maxLeadDistance = 40;

    public Camera(Car target){
        this.target = target;
    }


    public void lateUpdate(){
        double speed = target.rigidBody.linearVelocity.magnitude();
        double normalizedSpeed = Math.min(speed / maxSpeedForZoom, 1);
        double zoom = maxZoom - normalizedSpeed * (maxZoom - minZoom);

        double lead = normalizedSpeed * maxLeadDistance;

        this.transform.position.y = target.transform.position.y + baseOffsetY + lead;
        this.transform.position.z = zoom;
    }
}
