package backend;

public class CollisionPhysicsManager implements CollisionListener{

    public static CollisionPhysicsManager active;

    //Singleton manager
    public CollisionPhysicsManager() {
        if(active == null) {
            Hitbox.addCollisionListener(this);
            active = this;
        }
    }

    @Override
    public void collided(CollisionEvent e) {

    }

    private double coefficientsOfRestitution(double bouncinessA, double bouncinessB) {
        return bouncinessA * bouncinessB;
    }
}
