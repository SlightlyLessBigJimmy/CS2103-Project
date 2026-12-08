package backend;

import frontend.Sprite;

import java.awt.image.renderable.RenderedImageFactory;

public class Pothole extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.5), this, false, true);

    public Pothole(){
        this.sprite = new Sprite("images/pothole.png", this, 10, 0);
        this.transform.size = new Vector3(10,10,1);
        Hitbox.addTriggerListener(this);
    }

    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (other instanceof Car && parent instanceof Pothole){
            RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
            otherRb.addAngularImpulse(Methods.random.nextDouble(-3, 3) * otherRb.linearVelocity.magnitude());
        }
    }

}
