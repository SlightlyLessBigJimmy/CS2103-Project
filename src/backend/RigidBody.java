package backend;

public class RigidBody implements GlobalUpdate{
    private final GameObject gameObject;
    private Vector3 centerOfMass;

    protected double angularVelocity;
    protected Vector3 linearVelocity;
    protected double linearDrag = 0;
    protected double angularDrag = 0;

    private double inverseMass = 1;
    private double inverseInertia = 1;

    private Vector3 forceAccumulator = new Vector3();
    private double torqueAccumulator = 0;

    private double rotationTarget = Double.NaN;

    public RigidBody(GameObject gameObject){
        //Initialize the rigidbody to its parent backend.GameObject
        this.gameObject = gameObject;
        this.linearVelocity = new Vector3();
        this.angularVelocity = 0;
        this.centerOfMass = new Vector3();
    }

    /**
     * Update is called once every frame:      false but brody fixed it
     */
    @Override
    public void update() {
       // System.out.println("AM I BEIGN CLLAED AT ALLLLLL");
        updateLinear();
        updateAngular();
    }

    /**
     * Updates linear-related physics of this RigidBody.
     */
    private void updateLinear(){
        Vector3 linearAcceleration = forceAccumulator.multiply(inverseMass);
        linearVelocity = linearVelocity.add(linearAcceleration.multiply(Timing.deltaTime()));

        linearVelocity = linearVelocity.multiply(Math.exp(-linearDrag * Timing.deltaTime()));

        gameObject.transform.position = gameObject.transform.position.add(linearVelocity.multiply(Timing.deltaTime()));

        forceAccumulator = new Vector3(); //TODO: This method makes instantaneous forces less impactful at higher frame rates.
    }

    /**
     * Updates the angular-related physics of this RigidBody.
     */
    private void updateAngular(){

        // If the angle for the object was marked this frame, set it to that. Otherwise, proceed with angular physics.
        if (!Double.isNaN(rotationTarget)) {
            gameObject.transform.orientation = rotationTarget;
            angularVelocity = 0;
            torqueAccumulator = 0;
            rotationTarget = Double.NaN;
            return;
        }

        angularVelocity += (torqueAccumulator * inverseInertia) * Timing.deltaTime();
        angularVelocity *= Math.exp(-angularDrag * Timing.deltaTime());

        gameObject.transform.orientation = ((gameObject.transform.orientation + angularVelocity * Timing.deltaTime()) % 360 + 360) % 360;//wrap around to 0-360

        torqueAccumulator = 0; //TODO: This method makes instantaneous forces less impactful at higher frame rates.
    }

    /**
     * Sets the total mass of this object.
     * @param mass the new mass of the object.
     */
    public void setMass(double mass) {
        if (mass <= 0 || Double.isInfinite(mass)) {
            inverseMass = 0;
        } else {
            inverseMass = 1.0 / mass;
        }
    }

    /**
     * Sets the rotational inertia of this object.
     * @param inertia the new rotational intertia of the object.
     */
    public void setInertia(double inertia) {
        if (inertia <= 0 || Double.isInfinite(inertia)) {
            inverseInertia = 0;
        } else {
            inverseInertia = 1.0 / inertia;
        }
    }

    /**
     * Get the mass of this object.
     * @return the mass of this object.
     */
    public double getMass() {
        if (inverseMass == 0) {
            return Double.POSITIVE_INFINITY;
        }
        return 1.0 / inverseMass;
    }

    /**
     * Add a force to this object.
     * @param force the force to add this frame.
     */
    public void addForce(Vector3 force) {
        forceAccumulator = forceAccumulator.add(force);
    }

    /**
     * Immediately add a change in momentum for this object.
     * @param impulse the instantaneous change to add.
     */
    public void addImpulse(Vector3 impulse) {
        linearVelocity = linearVelocity.add(impulse.multiply(inverseMass));
    }

    /**
     * Add a torque to this object.
     * @param torque the torque to add, where positive is clockwise.
     */
    public void addTorque(double torque) {
        torqueAccumulator += torque;
    }

    /**
     * Add an instantaneous change to the angular momentum.
     * @param impulse the instantaneous change to add.
     */
    public void addAngularImpulse(double impulse) {
        angularVelocity += impulse * inverseInertia;
    }

    /**
     * Directly set the angle of the object in the next frame.
     * @param orientation
     */
    public void setAngle(double orientation) {
        rotationTarget = ((orientation % 360) + 360) % 360;
    }
}
