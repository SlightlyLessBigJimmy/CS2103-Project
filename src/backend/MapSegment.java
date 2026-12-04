package backend;

import frontend.Sprite;

import java.util.ArrayList;

public class MapSegment extends GameObject{
    public ArrayList<GameObject> props = new ArrayList<>();//objects that should be spawned with each road segment, and destroyed with them too.

    public MapSegment(){
        this.sprite = new Sprite("images/MapSegmentBackgroud.png", this, -10, 0);
        this.transform.size = new Vector3(60,60,1);
    }

    public void unload(){
        for (GameObject prop : props){
            prop.destroy();
        }
        this.destroy();
    }
}
