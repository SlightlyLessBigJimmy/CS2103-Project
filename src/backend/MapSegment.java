package backend;

import frontend.Sprite;

import java.util.ArrayList;

public class MapSegment extends GameObject{
    public ArrayList<GameObject> props;

    public MapSegment(){
        this.sprite = new Sprite("images/MapSegmentBackgroud.png", this, -10, 0);
        this.transform.size = new Vector3(60,60,1);
    }
}
