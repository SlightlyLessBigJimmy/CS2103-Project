package backend;

import Main.Main;
import frontend.SoundManager;
import frontend.Sprite;

/**
 * A game prop which applies some random forces to vehicles that drive over it with a debounce.
 */
public class Pothole extends GameObject implements TriggerListener {

    private double impulseMultiplier = 100;
    public Hitbox hitbox = new Hitbox(Methods.polygonHitbox(0.2, 3), this, false, true);
    private boolean debounce = false;
    private double debounceTimer = 0;

    /**
     * Creates a new pothole, which has a random size and orientation,
     * and adds it to the list of objects to be notified of trigger hits.
     */
    public Pothole(){
        this.sprite = new Sprite("images/JerseySlideSprites_Pothole.png", this, 10, 0);
        double scale = Methods.random.nextDouble(3,5);
        this.getTransform().size = new Vector3(scale,scale,1);
        this.getTransform().orientation = Methods.random.nextDouble(0,360);
        Hitbox.addTriggerListener(this);
    }

    /**
     * update is called every frame
     */
    public void update(){
        if (debounceTimer > 0){
            debounceTimer -= Timing.deltaTime();
        }
        else {
            debounce = false;
        }
    }

    /**
     * If a car collides with this pothole, modify the car's movement according to its data, and then start the timer before it can do it again.
     *
     * @param e collision data
     */
    @Override
    public void triggered(TriggerEvent e){

        if(debounce) return;

        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (other instanceof Car && parent == this) {
            RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
            double otherSpeed = otherRb.linearVelocity.magnitude();

            otherRb.addImpulse(Methods.randomDirection().multiply(impulseMultiplier * otherSpeed));

            if (other instanceof Player){
                Main.soundManager.play(SoundManager.SoundEffect.CRASH);
            }

            debounce = true;
            debounceTimer = 4;
        }
    }

}
