package backend;

import java.util.ArrayList;
import java.util.List;

public class Car extends GameObject{
    private final double accelerationFactor;
    private final double driftFactor;
    private final double maxDragResistance;
    private final double slowingThreshold;
    private final double slowingMultiplier;
    private final double turnFactor;
    private final double brakingFactor;
    private double rotationAngle;


    protected int accelerationInput;
    protected int steeringInput;

    protected double health;
    protected double damageResistance = 0.1;

    public final RigidBody rigidBody = new RigidBody(this);

    public final Hitbox hitbox = new Hitbox(
            new ArrayList<Vector3>(List.of(
                    new Vector3(-0.5,-0.5,0),
                    new Vector3(-0.5,0.5, 0),
                    new Vector3(0.5,-0.5,0),
                    new Vector3(0.5,0.5, 0)
                    )),
            this
    );

    public Car() {
        turnFactor = 55;
        accelerationFactor = 25;
        driftFactor = 0.99;
        maxDragResistance = 0.1;
        slowingThreshold = 15;
        slowingMultiplier = 0.999;
        brakingFactor = 5;

        accelerationInput = 0;
        steeringInput = 0;
        rotationAngle = 0;

        health = 100;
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

        // System.out.println("car update");
        applyEngineForce();
        applySteering();
    }

    /**
     * Applies linear changes for the car
     */
    private void applyEngineForce(){
        //used to check if breaking
        double forwardSpeed = rigidBody.linearVelocity.dot(this.transform.up());

        //adjust the drag that slows down the car as it changes
        rigidBody.linearDrag = Methods.lerp(rigidBody.linearDrag, maxDragResistance, Timing.deltaTime() * maxDragResistance);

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
        rigidBody.linearVelocity = forwardVelocity.add(rightVelocity.multiply(driftFactor));

        //limit turning with low speed
        double minSpeedBeforeAllowTurningFactor = (rigidBody.linearVelocity.magnitude() / 8);
        minSpeedBeforeAllowTurningFactor = Math.clamp(minSpeedBeforeAllowTurningFactor, 0, 1);

        // invert steering while reversing
        int direction = rigidBody.linearVelocity.dot(this.transform.up()) >= 0 ? 1 : -1;

        // update the rotation angle based on input
        rotationAngle -= steeringInput * turnFactor * minSpeedBeforeAllowTurningFactor * direction * Timing.deltaTime();

        // apply steering by rotating the car object
        rigidBody.setAngle(rotationAngle);
    }

    /**
     * decreases an amount of health, and explodes the car when health <= 0
     * @param amount the amount of damage to deal
     */
    public void dealDamage(double amount){
        health -= amount;
        if (health <= 0){
            //TODO: make the car explode and end the game when the player does
            System.out.println("kaboom!!!");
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
}