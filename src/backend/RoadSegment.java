package backend;

import frontend.Sprite;

import java.util.ArrayList;

public class RoadSegment extends GameObject{
    public ArrayList<GameObject> props = new ArrayList<>();//objects that should be spawned with each road segment, and destroyed with them too.

    public void addProp(GameObject prop){
        props.add(prop);
        prop.transform.position = this.transform.position.copy();
    }

    public void init(){
        addProp(Methods.instantiate(new Bush()));
    }

    public RoadSegment(){
        this.sprite = new Sprite("images/RoadSegment.png", this, -10, 0);
        this.transform.size = new Vector3(60,60,1);
    }

    public void unload(){
        for (GameObject prop : props){
            prop.destroy();
        }
        this.destroy();
    }
}
