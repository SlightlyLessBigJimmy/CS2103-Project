package backend;

import frontend.Sprite;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.awt.geom.Line2D;

public class NPC extends Car implements GlobalUpdate{
    //Rectangle detection = new Rectangle((int)(this.transform.position.x), (int)(this.transform.position.y), (int)(this.transform.size.x), -10);
    private Line2D detection = new Line2D.Double(this.transform.position.x + this.transform.size.x/2, this.transform.position.y, this.transform.position.x + this.transform.size.x/2, this.transform.position.y - 10);
    public ArrayList<Car> allCars;
    private final double maxSpeed;
    private final static boolean hardMode = Math.random()<0.1;

    public NPC(){
        this.transform.size = new Vector3(5, 9,1);
        this.sprite = new Sprite("images/JerseySlideSprites_Red.png", this, 15, 0);
        maxSpeed = (Math.random()*30)+30;
        if((int)(Math.random()*500)==499||hardMode){
            this.transform.orientation = 180; //funny
        }
    }


    //private boolean detectObstacles(Car other){
    //}

    public void update() {
        int accelerationInput;
         if(this.rigidBody.linearVelocity.magnitude() <= maxSpeed)
            accelerationInput = 1; //TODO: Add Detection once rayCasting gets added, right now they just move forward
        else
            accelerationInput = 0;
        updateInputs(accelerationInput, steeringInput);
        super.update();
    }
}