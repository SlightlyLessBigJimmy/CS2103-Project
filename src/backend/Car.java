package backend;
import Main.Main;
import frontend.AnimatedSprite;
import frontend.SoundManager;

/**
 * A standard vehicle which handles the frame-by-frame changes in forces and states of both players and NPCs.
 */
public class Car extends GameObject{
    private double accelerationFactor;
    private final double driftFactor;
    private final double maxDragResistance;
    private final double baseAngularDragResistance;
    private final double slowingThreshold;
    private final double slowingMultiplier;
    private final double turnFactor;
    private final double brakingFactor;

    protected int accelerationInput;
    protected int steeringInput;

    protected double health;
    protected double damageResistance = 0.1;

    private double temporaryDriftFactor;
    private double temporaryDriftTimer;

    public final RigidBody rigidBody = new RigidBody(this);

    public final Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.9), this);

    /**
     * Creates a new car with default stats.
     */
    public Car() {
        turnFactor = 10500;
        accelerationFactor = 12500;
        driftFactor = 0.09;
        maxDragResistance = 0.25;
        baseAngularDragResistance = 3;
        slowingThreshold = 30;
        slowingMultiplier = 1;
        brakingFactor = 3;

        accelerationInput = 0;
        steeringInput = 0;

        temporaryDriftFactor = 1;
        temporaryDriftTimer = 0;
        health = 100;
        this.rigidBody.setMass(500);
    }

    /**
     * Changes the inputs based on the player's actions.
     * @param acceleration the linear input
     * @param steering the angular input
     */
    public void updateInputs(int acceleration, int steering){
        this.accelerationInput = acceleration;
        this.steeringInput = steering;
    }

    /**
     * Update is called every frame.
     */
    @Override
    public void update(){
        //System.out.println("Health: " + health);
        applyEngineForce();
        applySteering();
        applyEnvironment();
    }

    /**
     * Applies linear changes for the car
     */
    private void applyEngineForce(){
        //used to check if breaking
        double forwardSpeed = rigidBody.linearVelocity.dot(this.transform.up());

        //prevents the car from sliding for a long time with no input
        if (accelerationInput == 0 && rigidBody.linearVelocity.magnitude() <= slowingThreshold){
            rigidBody.linearVelocity = rigidBody.linearVelocity.multiply(slowingMultiplier);
        }

        Vector3 engineForce = this.transform.up().multiply(accelerationInput).multiply(accelerationFactor);

        if (accelerationInput * forwardSpeed < 0){//breaking
            engineForce = engineForce.multiply(brakingFactor);
        }

        rigidBody.addForce(engineForce);
    }

    /**
     * Applies angular changes for the car
     */
    private void applySteering()
    {
        // get forward and right velocity of the car
        Vector3 forwardVelocity = this.transform.up().multiply(rigidBody.linearVelocity.dot(this.transform.up()));
        Vector3 rightVelocity = this.transform.right().multiply(rigidBody.linearVelocity.dot(this.transform.right()));

        // remove the orthogonal velocity based on the drift factor
        rigidBody.linearVelocity = forwardVelocity.add(rightVelocity.multiply(Math.pow(driftFactor * temporaryDriftFactor, Timing.deltaTime())));

        //limit turning with low speed
        double minSpeedBeforeAllowTurningFactor = (rigidBody.linearVelocity.magnitude() / 8);
        minSpeedBeforeAllowTurningFactor = Math.clamp(minSpeedBeforeAllowTurningFactor, 0.01, 1);

        // invert steering while reversing
        int direction = rigidBody.linearVelocity.dot(this.transform.up()) >= 0 ? -1 : 1;

        // apply steering by rotating the car object with torque
        rigidBody.addTorque(steeringInput * turnFactor * minSpeedBeforeAllowTurningFactor * direction);
    }


    /**
     * applies changes in movement based on the environment
     * (like slow down when driving off-road)
     */
    private void applyEnvironment(){
        double[] roadBounds = Main.gameManager.worldGenManager.roadBounds;
        double targetDrag;//the max drag
        double rate;//how fast to approach the max

        if (transform.position.x > roadBounds[0] && transform.position.x < roadBounds[1]){
            //on-road
            targetDrag = maxDragResistance;
            rigidBody.angularDrag = baseAngularDragResistance;
            rate = 3;
        }
        else {
            // off-road
            rigidBody.angularDrag = baseAngularDragResistance*4;
            targetDrag = maxDragResistance*2;
            rate = 100;
        }

        double t = 1 - Math.exp(-rate * Timing.deltaTime());
        rigidBody.linearDrag = Methods.lerp(rigidBody.linearDrag, targetDrag, t);

        if (temporaryDriftTimer > 0){
            temporaryDriftTimer -= Timing.deltaTime();
        }
        else{
            temporaryDriftFactor = 1;
        }
    }

    /**
     * decreases an amount of health, and explodes the car when health <= 0
     * @param amount the amount of damage to deal
     */
    public void dealDamage(double amount){
        health -= amount;
        if (health <= 0){
            //TODO: make the car explode and end the game when the player does
            //sets new animatedSprite to create an explosion
            try{
                GameObject host =  new GameObject(new Transform(this.transform));
                host.sprite= new AnimatedSprite("images/explosion.gif", host,this.sprite.getZindex()+1,0.0);
                host.transform.size = new Vector3(15,15,0);
                Main.addToUpdateListeners(host);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

                Main.soundManager.play(SoundManager.SoundEffect.CRASH, (float) (Math.random() * 0.5));

            if(this instanceof Player){
                ((Player) this).isAlive = false;
            }
        }
    }

    /**
     * deals damage to the car based on its velocity and of the velocity of the object it hit.
     * @param other the rigidbody of the object that it crashed into
     */
    public void crash(RigidBody other){
        Vector3 relativeVelocity = this.rigidBody.linearVelocity.subtract(other.linearVelocity);
        dealDamage(relativeVelocity.magnitude() * damageResistance);
    }

    /**
     * deals damage to the car based on its velocity.
     * this one is for when you hit an object with no rigidbody, so it obviously won't be moving
     */
    public void crash(){
        dealDamage(rigidBody.linearVelocity.magnitude() * damageResistance);
    }

    public double getHealth(){
        return health;
    }

    /**
     * Sets a game-unit factor to allow cars to drift for a certain duration.
     *
     * @param factor The strength of the drifting.
     * @param duration How long the strong drift should be allowed for.
     */
    public void setTemporaryDriftFactor(double factor, double duration){
        temporaryDriftFactor = factor;
        temporaryDriftTimer = duration;
    }

    public void setAccelerationFactor(double accelerationFactor) {
        this.accelerationFactor = accelerationFactor;
    }
}