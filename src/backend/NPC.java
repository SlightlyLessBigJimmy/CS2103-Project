package backend;

import Main.Main;
import frontend.Sprite;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.awt.geom.Line2D;
import java.util.Objects;

public class NPC extends Car implements GlobalUpdate{
    private final double maxSpeed;
    private final double despawnDistance;

    public NPC(){
        this.transform.size = new Vector3(5, 9,1);
        this.sprite = new Sprite("images/JerseySlideSprites_Red.png", this, 0, 0);
        maxSpeed = (Math.random()*30)+30;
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