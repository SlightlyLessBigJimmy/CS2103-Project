package backend;

import Main.Main;
import frontend.SoundManager;
import frontend.Sprite;

/**
 * A single-hit game prop which applies some random forces to vehicles that drive over it before destroying itself.
 */
public class BananaPeel extends GameObject implements TriggerListener {

    private double spinMultiplier = 100;
    public Hitbox hitbox = new Hitbox(Methods.polygonHitbox(0.2, 3), this, false, true);

    /**
     * Creates a new banana peel, which has a random size and orientation,
     * and adds it to the list of objects to be notified of trigger hits.
     */
    public BananaPeel(){
        this.sprite = new Sprite("images/JerseySlideSprites_Bananana .png", this, 10, 0);
        double scale = Methods.random.nextDouble(3,5);
        this.getTransform().size = new Vector3(scale,scale,1);
        this.getTransform().orientation = Methods.random.nextDouble(0,360);
        Hitbox.addTriggerListener(this);
    }

    /**
     * If a car collides with this banana peel, modify the car's movement according to its data and then destroy itself.
     *
     * @param e collision data
     */
    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (parent == this && this.active) {
            if (other instanceof Car) {
                RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
                double otherSpeed = otherRb.linearVelocity.magnitude();

                int direction = 1;
                if (Methods.random.nextBoolean()){
                    direction = -1;
                }
                otherRb.addAngularImpulse(direction * spinMultiplier * otherSpeed);

                this.active = false;
                if (other instanceof Player){
                    Main.soundManager.play(SoundManager.SoundEffect.SQUISH);
                }
            }
        }
    }

}
