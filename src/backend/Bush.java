package backend;

import frontend.Sprite;

/**
 * A game prop which changes its appearance when collided with by a car to appear run over,
 * while dealing damage to that car.
 */
public class Bush extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.7), this, false, true);
    boolean debounce = false;

    /**
     * Creates a new bush with random scale and orientation,
     * and adds it to the list of objects to be notified of trigger hits.
     */
    public Bush() {
        this.sprite = new Sprite("images/bush.png", this, 10, 0);
        double scale = Methods.random.nextDouble(5, 9);
        this.transform.size = new Vector3(scale, scale, 1);
        this.transform.orientation = Methods.random.nextDouble(0, 360);
        Hitbox.addTriggerListener(this);
    }

    /**
     * Modify this bush's sprite and deal damage to the car that interacted with it, unless this has already been interacted with before.
     *
     * @param e collision data
     */
    @Override
    public void triggered(TriggerEvent e) {
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();
        if (parent == this) {
            if (other instanceof Car && !debounce) {
                parent.sprite.setImage("images/JerseySlideSprites_flattened bush.png");
                RigidBody otherRb = (RigidBody) other.getComponent(ComponentReference.RIGIDBODY);
                //System.out.println(otherRb.linearVelocity.magnitude() * 0.05);
                this.transform.orientation = other.transform.orientation;
                ((Car) other).dealDamage(otherRb.linearVelocity.magnitude() * 0.5);

                debounce = true;
            }
        }
    }
}