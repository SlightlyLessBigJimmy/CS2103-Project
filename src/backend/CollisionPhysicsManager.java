package backend;

public class CollisionPhysicsManager implements CollisionListener{

    public static CollisionPhysicsManager active;

    //Singleton manager
    public CollisionPhysicsManager() {
        if(active == null) {
            Hitbox.addCollisionListener(this);
            System.out.println("I exist now!");
            active = this;
        }
    }

    @Override
    public void collided(CollisionEvent e) {
        RigidBody sourceRB = e.source.getRigidBody();
        RigidBody otherRB = e.other.getRigidBody();
        double cor = coefficientOfRestitution(sourceRB.getBounciness(), otherRB.getBounciness());

        Vector3 normal = e.collisionNormal.normalized();

        // Relative velocity of source with respect to other, along the collision normal
        //source rigidbody's point velocity
        Vector3 sourceVelocity = pointSpeed(sourceRB, e.sourceHitPosition);
        Vector3 otherVelocity = pointSpeed(otherRB, e.otherHitPosition);
        Vector3 relativeVelocity = sourceVelocity.subtract(otherVelocity);
        double velocityAlongNormal = relativeVelocity.dot(normal);

        if (velocityAlongNormal > 0) return; // already separating

        double inverseMassSum = 1.0 / sourceRB.getMass() + 1.0 / otherRB.getMass();
        double impulseMagnitude = -(1 + cor) * velocityAlongNormal / inverseMassSum;

        Vector3 impulse = normal.multiply(impulseMagnitude);
        sourceRB.addLocationalImpulse(impulse, e.sourceHitPosition, normal);
        otherRB.addLocationalImpulse(impulse.multiply(-1), e.otherHitPosition, normal);
    }

    private double coefficientOfRestitution(double bouncinessA, double bouncinessB) {
        return Math.max(bouncinessA, bouncinessB);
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
