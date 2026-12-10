package backend;
import Main.Main;
import frontend.Sprite;

public class NPC extends Car implements GlobalUpdate{
    private final double maxSpeed;
    private final static boolean hardMode = Math.random()<0.1;
    private final double despawnDistance;

    public NPC(){
        this.transform.size = new Vector3(5, 9,1);
        String carImage = switch ((int) (Math.random() * 6)) {
            case 0 -> "images/JerseySlideSprites_Blue.png";
            case 1 -> "images/JerseySlideSprites_Cyan.png";
            case 2 -> "images/JerseySlideSprites_Green.png";
            case 3 -> "images/JerseySlideSprites_White.png";
            case 4 -> "images/JerseySlideSprites_Yellow.png";
            default -> "images/JerseySlideSprites_Red.png";
        };
        this.sprite = new Sprite(carImage, this, 15, 0);
        if((int)(Math.random()*5)==4) {
            maxSpeed = 10000; //Reckless Driver
        }
        else
            maxSpeed = (Math.random()*30)+30;
        if((int)(Math.random()*500)==499||hardMode){
            this.transform.orientation = 180; //funny
        }
        this.sprite = new Sprite("images/JerseySlideSprites_Red.png", this, 0, 0);
        despawnDistance = 500;
    }

    /**
     * finds the X pos of the closest lane to the NPC car on the road
     * @return the X position of the lane
     */
    private double findClosestLane(){
        double x = transform.position.x;
        double[] lanes = Main.gameManager.worldGenManager.laneAxis;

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
        double speed = rigidBody.linearVelocity.magnitude();
        double lane = findClosestLane();

        double offset = lane - transform.position.x;

        double targetHeading = Math.max(-30, Math.min(30, offset * 3));

        double error = ((targetHeading - transform.orientation) % 360 + 540) % 360 - 180;

        if (error > 3) {
            steeringInput = -1;
        } else if (error < -3) {
            steeringInput = 1;
        } else {
            steeringInput = 0;
        }

        if(speed <= maxSpeed)
            accelerationInput = 1;
        else{
            accelerationInput = 0;
        }

        if (transform.position.distance(Main.gameManager.player.transform.position) > despawnDistance){
            destroy();
        }

        super.update();
    }
}