package backend;
import Main.Main;
import frontend.AnimatedSprite;
import frontend.SoundManager;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;

/**
 * A standard vehicle which handles the frame-by-frame changes in forces and states of both players and NPCs.
 */
public class Car extends GameObject implements CollisionListener{
    private final double accelerationFactor;
    private final double driftFactor;
    private final double maxDragResistance;
    private final double baseAngularDragResistance;
    private final double slowingThreshold;
    private final double slowingMultiplier;
    private final double turnFactor;
    private final double brakingFactor;
    private final double maxDistanceFromRoad;

    public int accelerationInput;
    public int steeringInput;

    public double health;
    protected double crashDamageMultiplier = 1;

    private double temporaryDriftFactor;
    private double temporaryDriftTimer;

    public final RigidBody rigidBody = new RigidBody(this);

    public final Hitbox hitbox = new Hitbox(Methods.polygonHitbox(0.9, 4), this);

    private boolean isDead = false;
    private boolean crashDebounce = false;
    private double crashTimer = 0;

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
        maxDistanceFromRoad = 50;

        accelerationInput = 0;
        steeringInput = 0;

        temporaryDriftFactor = 1;
        temporaryDriftTimer = 0;

        health = 100;
        this.rigidBody.setMass(500);
        hitbox.addCollisionListener(this);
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
        if (!isDead){//No driving when dead
            applyEngineForce();
            applySteering();
        }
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

        if (crashTimer > 0){
            crashTimer -= Timing.deltaTime();
        }
        else {
            crashDebounce = false;
        }

        if(transform.position.x > roadBounds[1] + maxDistanceFromRoad || transform.position.x < roadBounds[0] - maxDistanceFromRoad && health > 0){
            dealDamage(1000);
        }
    }

    /**
     * decreases an amount of health, and explodes the car when health <= 0
     * @param amount the amount of damage to deal
     */
    public void dealDamage(double amount){
        health -= amount;
        if (health <= 0 && !isDead){
            isDead = true;
            if (this instanceof Player){
                System.out.println("game over");
                //Main.renderer.setGameState(Renderer.GameState.GAMEOVER);
                Main.gameManager.player.isAlive = false;
                try {
                    GameObject explosionHost = new GameObject(this.transform);
                    explosionHost.sprite = new AnimatedSprite("images/explosion.gif",explosionHost, sprite.getZindex()+1,0.0, true );;
                    Main.addToUpdateListeners(explosionHost);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }


            }
            try {
                Graphics2D g = (Graphics2D) this.sprite.getImage().getGraphics();
                g.drawImage(ImageIO.read(new File("images/JerseySlideSprites_Damage overlay.png")), 0 ,0, null);
            } catch (IOException e) {
                //who cares
            }
        }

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

    /**
     * Deal damage to the car when it collides based on its speed.
     * @param e collision data
     */
    @Override
    public void collided(CollisionEvent e){
        GameObject hitObject = e.source.getParentObject() == this ? e.source.getParentObject() : e.other.getParentObject();
        if (hitObject == this){
            if(!crashDebounce){
                crashTimer = 4;
                Vector3 relativeVelocity = e.source.getRigidBody().linearVelocity.subtract(e.other.getRigidBody().linearVelocity);
                ((Car) hitObject).dealDamage(relativeVelocity.magnitude() * crashDamageMultiplier);
                crashDebounce = true;
                crashTimer = 0.5;
            }
            if (hitObject instanceof Player){
                Main.soundManager.play(SoundManager.SoundEffect.CRASH);
            }
        }
    }

}