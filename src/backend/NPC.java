package backend;
import Main.Main;
import frontend.Sprite;

/**
 * A non-player car which automatically aligns itself to the closest lane and drives forward as long as it is alive.
 */
public class NPC extends Car implements GlobalUpdate{
    private final double maxSpeed;
    private final double despawnDistance;
    private static boolean hardMode = (int)(Math.random()*10)==9;
    public double[] lanes = Main.gameManager.worldGenManager.lanes;

    /**
     * makes a new NPC car on the road that will drive constantly at its assigned maxSpeed and correct itself if driving off the lanes
     */
    public NPC(){
        this.getTransform().size = new Vector3(5, 9,1);
        maxSpeed = (Math.random()*30)+30;

        String carImage = switch (Methods.random.nextInt(0,6)) {
            case 0 -> "images/JerseySlideSprites_Blue.png";
            case 1 -> "images/JerseySlideSprites_Cyan.png";
            case 2 -> "images/JerseySlideSprites_Green.png";
            case 3 -> "images/JerseySlideSprites_White.png";
            case 4 -> "images/JerseySlideSprites_Yellow.png";
            default -> "images/JerseySlideSprites_Red.png";
        };
        this.sprite = new Sprite(carImage, this, 15, 0);
        despawnDistance = 500;

        if(Methods.random.nextInt(0,100) == 50){
            getTransform().orientation = 180;
        }
    }

    /**
     * finds the X pos of the closest lane to the NPC car on the road
     * @return the X position of the lane
     */
    private double findClosestLane(){
        double x = getTransform().position.x;

        double closest = lanes[0];
        double minDiff = Math.abs(lanes[0] - x);

        for (int i = 1; i < lanes.length; i++) {
            double diff = Math.abs(lanes[i] - x);
            if (diff < minDiff) {
                minDiff = diff;
                closest = lanes[i];
            }
        }

        return closest;
    }

    /**
     * Update is called every frame
     */
    public void update() {
        double speed = ((RigidBody) this.getComponent(ComponentReference.RIGIDBODY)).getSpeed();
        double lane = findClosestLane();

        double offset = lane - getTransform().position.x;

        double targetHeading = Math.max(-15, Math.min(15, -offset * 3));
        if(hardMode){
            targetHeading = 180 - targetHeading;
        }
        double error = ((targetHeading - getTransform().orientation) % 360 + 540) % 360 - 180;

        if (error > 3) {
            steeringInput = -1;
        } else if (error < -10) {
            steeringInput = 1;
        } else {
            steeringInput = 0;
        }

        if(speed <= maxSpeed)
            accelerationInput = 1;
        else{
            accelerationInput = 0;
        }

        if (getTransform().position.distance(Main.gameManager.player.getTransform().position) > despawnDistance){
            this.destroy();
        }

        super.update();
    }
}