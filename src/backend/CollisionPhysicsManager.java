package backend;

import Main.Main;
import frontend.Sound;
import frontend.SoundManager;

/**
 * A singleton class which handles the collision physics of two colliding non-trigger type hitboxes.
 */
public class CollisionPhysicsManager implements CollisionListener, GlobalUpdate {

    public static CollisionPhysicsManager active;

    /**
     * Creates a singleton collision physics manager, if there isn't one already, to calculate and apply collision physics.
     */
    public CollisionPhysicsManager() {
        if(active == null) {
            Hitbox.addCollisionListener(this);
            System.out.println("I exist now!");
            active = this;
        }
    }

    /**
     * Does the math in order to bounce two colliding objects with non-trigger hitboxes.
     * @param e collision data
     */
    @Override
    public void collided(CollisionEvent e) {
        RigidBody sourceRB = e.source.getRigidBody();
        RigidBody otherRB = e.other.getRigidBody();
        double cor = Math.max(sourceRB.getBounciness(), otherRB.getBounciness());


//        if(e.source.getParentObject() instanceof Player player){
//            player.dealDamage(25);
//            Main.soundManager.play(SoundManager.SoundEffect.CRASH,0.2f);
//        }
//
//        if(e.other.getParentObject() instanceof Player player){
//            player.dealDamage(25);
//            Main.soundManager.play(SoundManager.SoundEffect.CRASH,0.2f);
//        }

        Vector3 normal = e.collisionNormal.normalized();

        //Relative velocity of source with respect to other, along the collision's normal vector
        //source rigidbody's point velocity
        Vector3 sourceVelocity = pointSpeed(sourceRB, e.sourceHitPosition);
        Vector3 otherVelocity = pointSpeed(otherRB, e.otherHitPosition);
        Vector3 relativeVelocity = sourceVelocity.subtract(otherVelocity);

        double velocityAlongNormal = relativeVelocity.dot(normal);

        if (velocityAlongNormal > 0) return; //return early because they're not approaching each other

        double inverseMassSum = 1.0 / sourceRB.getMass() + 1.0 / otherRB.getMass();
        double impulseMagnitude = -(1 + cor) * velocityAlongNormal / inverseMassSum;

        Vector3 impulse = normal.multiply(impulseMagnitude);

        sourceRB.addLocationalImpulse(impulse, e.sourceHitPosition, normal);
        otherRB.addLocationalImpulse(impulse.multiply(-1), e.otherHitPosition, normal);

    }

    /**
     * Takes a RigidBody and a point on it in its local space.
     * @param rb the RigidBody to get the point velocity of
     * @param point the point on the rigid body
     * @return The point's velocity vector.
     */
    private Vector3 pointSpeed(RigidBody rb, Vector3 point) {

        double velocityFromAngular = rb.angularVelocity * point.distance(new Vector3());

        Vector3 angularVelocityDirection = point.line(new Vector3()).rotate2D(90).normalized();

        Vector3 linearVelocityDueToAngular = angularVelocityDirection.multiply(velocityFromAngular);

        return rb.linearVelocity.add(linearVelocityDueToAngular);
    }
}
