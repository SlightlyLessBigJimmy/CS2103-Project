package backend;

import frontend.Sprite;

import java.awt.image.renderable.RenderedImageFactory;

public class Pothole extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.7), this, false, true);
    boolean debounce = false;
    public Pothole(){
        this.sprite = new Sprite("images/pothole.png", this, 10, 0);
        double scale = Methods.random.nextDouble(5,9);
        this.transform.size = new Vector3(scale,scale,1);
        this.transform.orientation = Methods.random.nextDouble(0,360);
        Hitbox.addTriggerListener(this);
    }

    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (parent == this) {
            if (other instanceof Car) {
                RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
                otherRb.addAngularImpulse(Methods.random.nextDouble(-5, 5) * otherRb.linearVelocity.magnitude());
                if (!debounce){
                    ((Car) other).dealDamage(otherRb.linearVelocity.magnitude() * 0.05);
                    debounce = true;
                }
            }
        }
    }

}
