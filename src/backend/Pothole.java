package backend;

import frontend.Sprite;

public class Pothole extends GameObject implements CollisionListener {

    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(), this, false, true);

    public Pothole(){
        this.sprite = new Sprite("images/pothole.png", this, 10, 0);
        this.transform.size = new Vector3(10,10,1);
        Hitbox.addCollisionListener(this);
    }

    @Override
    public void collided(CollisionEvent e){
        //System.out.println("collided");
    }

}
