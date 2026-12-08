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

        if(sourceRB == null) {
            sourceRB = new RigidBody();
            e.sourceHitPosition = new Vector3();
        }
        if(otherRB == null) {
            otherRB = new RigidBody();
            e.otherHitPosition = new Vector3();
        }



        Vector3 sourceMomentum = pointMomentum(sourceRB, e.sourceHitPosition);
        Vector3 otherMomentum = pointMomentum(otherRB, e.otherHitPosition);

        sourceRB.addLocationalImpulse(sourceMomentum.multiply(-1), e.sourceHitPosition, e.collisionNormal.multiply(-1));
        otherRB.addLocationalImpulse(otherMomentum.multiply(-1), e.otherHitPosition, e.collisionNormal.multiply(-1));

    }

    private double coefficientOfRestitution(double bouncinessA, double bouncinessB) {
        return bouncinessA * bouncinessB;
    }

    /**
     * Takes a RigidBody and a point on it in its local space.
     * @param rb the RigidBody to get the point velocity of
     * @param point the point on the rigid body
     * @return The point's velocity vector.
     */
    private Vector3 pointMomentum(RigidBody rb, Vector3 point) {

        double velocityFromAngular = rb.angularVelocity * point.distance(new Vector3());

        Vector3 angularVelocityDirection = point.line(new Vector3()).rotate2D(90).normalized();

        Vector3 linearVelocityDueToAngular = angularVelocityDirection.multiply(velocityFromAngular);

        return rb.linearVelocity.add(linearVelocityDueToAngular).multiply(rb.getMass());
    }
}
