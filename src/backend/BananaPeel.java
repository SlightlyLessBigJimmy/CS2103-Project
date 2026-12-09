package backend;

import frontend.Sprite;

public class BananaPeel extends GameObject implements TriggerListener {

    private double spinMultiplier = 100;
    private double linearMultiplier = 100;
    public Hitbox hitbox = new Hitbox(Methods.polygonHitbox(0.2, 3), this, false, true);

    public BananaPeel(){
        this.sprite = new Sprite("images/JerseySlideSprites_Bananana .png", this, 10, 0);
        double scale = Methods.random.nextDouble(3,5);
        this.transform.size = new Vector3(scale,scale,1);
        this.transform.orientation = Methods.random.nextDouble(0,360);
        Hitbox.addTriggerListener(this);
    }

    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (parent == this && this.active) {
            if (other instanceof Car) {
                RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
                int direction = 1;
                if (Methods.random.nextBoolean()){
                    direction = -1;
                }
                otherRb.addAngularImpulse(direction * spinMultiplier * otherRb.linearVelocity.magnitude());
                otherRb.addImpulse(new Vector3(Methods.random.nextDouble(-linearMultiplier, linearMultiplier),Methods.random.nextDouble(-linearMultiplier, linearMultiplier),0));
                this.active = false;
            }
        }
    }

}
