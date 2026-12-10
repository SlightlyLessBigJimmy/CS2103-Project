package backend;

import frontend.Sprite;

public class Pothole extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.5), this, false, true);
    boolean debounce = false;
    double debounceTimer = 0;

    private final double spinMultiplier = 0;
    private final double linearMultiplier = 100;
    private final double damageMultiplier = 0.5;

    public Pothole(){
        this.sprite = new Sprite("images/JerseySlideSprites_Pothole.png", this, 10, 0);
        double scale = Methods.random.nextDouble(5,9);
        this.transform.size = new Vector3(scale,scale,1);
        Hitbox.addTriggerListener(this);
    }

    public void update(){
        if (debounceTimer > 0){
            debounceTimer -= Timing.deltaTime();
        }
        else{
            debounce = false;
        }
    }

    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (parent == this) {
            if (other instanceof Car) {
                if (!debounce){
                    RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
                    double otherMagnitude = otherRb.linearVelocity.magnitude();
                    int direction = 1;
                    if (Methods.random.nextBoolean()){
                        direction = -1;
                    }
                    otherRb.addAngularImpulse(direction * spinMultiplier * otherMagnitude);
                    otherRb.addImpulse(new Vector3(Methods.random.nextDouble(-linearMultiplier, linearMultiplier) * otherMagnitude, Methods.random.nextDouble(-linearMultiplier, linearMultiplier) * otherMagnitude,0));
                    ((Car) other).dealDamage(otherRb.linearVelocity.magnitude() * damageMultiplier);
                    debounce = true;
                    debounceTimer = 2;
                }
            }
        }
    }

}
