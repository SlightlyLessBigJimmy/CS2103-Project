package backend;

public class Car extends Vehicle {

    //TODO: What actually needs to be in this class, and what can we move to the Vehicle class?

    //this class is mostly for the player movement, but could be used for NPC cars as well if that's how we want to do things

    //region car specifications
    private final double accelerationFactor;
    private final double driftFactor;
    private final double maxDragResistance;
    private final double maxReverseSpeed;
    private final double maxSpeed;
    private final double turnFactor;
    private double rotationAngle;

    protected int accelerationInput;
    protected int steeringInput;

    private RigidBody rigidBody = Methods.instantiate(new RigidBody(this));
    private Hitbox hitbox;
    //endregion

    //region Constructors

    public Car() {
        turnFactor = 0.1;
        accelerationFactor = 60;
        driftFactor = 0.95;
        maxSpeed = 50;
        maxReverseSpeed = this.maxSpeed/2;
        maxDragResistance = 3;

        //input values are either 0, 1, or -1, and are used just to determine whether we should be moving/what direction.
        accelerationInput = 0;
        steeringInput = 0;

        rotationAngle = 0;
    }

    public Car(double turnFactor, double accelerationFactor, double driftFactor, double maxSpeed,
               double maxReverseSpeed, double maxDragResistance,
               int accelerationInput, int steeringInput, double rotationAngle) {
        //TODO: Improve this because it's horrible to use
        this.turnFactor = turnFactor;
        this.accelerationFactor = accelerationFactor;
        this.driftFactor = driftFactor;
        this.maxSpeed = maxSpeed;
        this.maxReverseSpeed = maxReverseSpeed;
        this.maxDragResistance = maxDragResistance;

        this.accelerationInput = accelerationInput;
        this.steeringInput = steeringInput;
        this.rotationAngle = rotationAngle;
    }

    //endregion

    public void updateInputs(int acceleration, int steering){
        this.accelerationInput = acceleration;
        this.steeringInput = steering;
    }

    public void update(){
        applyEngineForce();
        applySteering();
    }

    void applyEngineForce(){
        rigidBody.linearDrag = Methods.lerp(rigidBody.linearDrag, maxDragResistance, Timing.deltaTime() * maxDragResistance);

        if(speedConstraints()) return;

        Vector3 engineForce = this.transform.up().multiply(accelerationInput).multiply(accelerationFactor);
        rigidBody.addForce(engineForce);
    }

    void applySteering()
    {
        Vector3 forwardVelocity = this.transform.up().multiply(rigidBody.linearVelocity.dot(this.transform.up()));
        Vector3 rightVelocity = this.transform.right().multiply(rigidBody.linearVelocity.dot(this.transform.right()));

        rigidBody.linearVelocity = forwardVelocity.add(rightVelocity.multiply(driftFactor));

        double minSpeedBeforeAllowTurningFactor = (rigidBody.linearVelocity.magnitude() / 8);
        minSpeedBeforeAllowTurningFactor = Math.clamp(minSpeedBeforeAllowTurningFactor, 0, 1);

        int direction = rigidBody.linearVelocity.dot(this.transform.up()) >= 0 ? 1 : -1;

        rotationAngle -= steeringInput * turnFactor * minSpeedBeforeAllowTurningFactor * direction;

        rigidBody.setAngle(rotationAngle);
    }

    private boolean speedConstraints() {
        double velocityForwards = this.transform.up().dot(rigidBody.linearVelocity);
        if (velocityForwards < -maxReverseSpeed  && accelerationInput < 0) return true;
        return rigidBody.linearVelocity.magnitude() > maxSpeed && accelerationInput > 0;
    }
}