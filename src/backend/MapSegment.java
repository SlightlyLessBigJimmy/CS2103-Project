package backend;

import frontend.Sprite;

import java.util.ArrayList;

public class MapSegment extends GameObject{
    public ArrayList<GameObject> props;

    public MapSegment(){
        System.out.println("created segment");
        this.sprite = Methods.instantiate(new Sprite("images/Road.png", this, -10, 0));
        this.transform.size = new Vector3(40,40,1);

    }
}
