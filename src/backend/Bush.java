package backend;

import frontend.Sprite;

public class Bush extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.7), this, false, true);
    boolean debounce = false;

    public Bush() {
        this.sprite = new Sprite("images/bush.png", this, 10, 0);
        double scale = Methods.random.nextDouble(5, 9);
        this.transform.size = new Vector3(scale, scale, 1);
        this.transform.orientation = Methods.random.nextDouble(0, 360);
        Hitbox.addTriggerListener(this);
    }

    @Override
    public void triggered(TriggerEvent e) {
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (parent == this) {
            if (other instanceof Car && !debounce) {
                parent.sprite.setImage("images/JerseySlideSprites_flattened bush.png");
                RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
                System.out.println(otherRb.linearVelocity.magnitude() * 0.05);
                this.transform.orientation = other.transform.orientation;
                ((Car) other).dealDamage(otherRb.linearVelocity.magnitude() * 0.5);

                debounce = true;
            }
        }
    }
}