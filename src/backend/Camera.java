package backend;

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
    private final double maxLeadDistance = 40;

    /**
     * Creates a camera which follows a target to act as a reference point for rendering.
     * @param target the target the camera should follow
     */
    public Camera(Car target){
        this.target = target;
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
        this.transform.position.x = Math.clamp(CustomMath.lerp(0, target.transform.position.x, 0.1), -maxOffsetX, maxOffsetX);
        this.transform.position.z = zoom;
    }
}
