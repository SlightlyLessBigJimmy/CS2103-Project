package backend;

import frontend.Sprite;

public class NPC extends Car implements GlobalUpdate{
    public NPC(){
        this.transform.size = new Vector3(5, 9,1);
        this.sprite = new Sprite("images/Car_Green.png", this, 0, 0);
    }
}