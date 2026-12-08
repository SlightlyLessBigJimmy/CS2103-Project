package backend;

public class RigidBody extends Component {
    private final GameObject gameObject;

    protected double angularVelocity;
    protected Vector3 linearVelocity;
    protected double linearDrag = 0;
    protected double angularDrag = 3;

    protected double bounciness = 0.2; //bounciness for collisions, should be between 0 and 1 unless you want weirdness

    private double inverseMass = 1;
    private double inverseInertia = 1f/35f;

    private Vector3 forceAccumulator = new Vector3();
    private double torqueAccumulator = 0;

    private double rotationTarget = Double.NaN;

    public RigidBody(GameObject gameObject){
        //Initialize the rigidBody to its parent backend.GameObject
        this.gameObject = gameObject;
        this.linearVelocity = new Vector3();
        this.angularVelocity = 0;
        this.gameObject.addComponent(this);
    }

    /**
     * Dummy rigid body for physics that require rigidbodies on objects that were not given one.
     */
    public RigidBody(){
        this.gameObject = new GameObject();
        this.linearVelocity = new Vector3();
        this.angularVelocity = 0;
        this.setMass(1);
        this.setInertia(1);
        this.bounciness = 1;
    }

    /**
     * Update is called once every frame.
     */
    @Override
    public void update() {
        updateLinear();
        updateAngular();
    }

    /**
     * Updates linear-related physics of this RigidBody.
     */
    private void updateLinear(){
        Vector3 acceleration = forceAccumulator.multiply(inverseMass);

        linearVelocity = linearVelocity.add(acceleration.multiply(Timing.deltaTime()));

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

    public double getInertia() {
        return inverseInertia == 0 ? Double.POSITIVE_INFINITY : 1/inverseInertia;
    }

    /**
     * Get the bounciness (coefficient of restitution) of this object.
     * @return the bounciness, normally between 0 and 1.
     */
    public double getBounciness() {
        return bounciness;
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

    public void addLocationalImpulse(Vector3 impulse, Vector3 location, Vector3 _normal) {
        //All impulse gets added to linear because that's how physics works
        addImpulse(impulse);
        //Torque cross product
        addAngularImpulse(location.x * impulse.y - location.y * impulse.x);
    }

    /**
     * Directly set the angle of the object in the next frame.
     * @param orientation the orientation to set the angle next frame
     */
    public void setAngle(double orientation) {
        rotationTarget = ((orientation % 360) + 360) % 360;
    }

    public double getMagnitude(){
        return linearVelocity.magnitude();
    }

    public Vector3 getCenter(){
        return this.gameObject.transform.position;
    }
}
