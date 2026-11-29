package backend;

import frontend.Sprite;

import java.util.ArrayList;

public class GameManager implements GlobalUpdate {//idk what to call this class, its just where im handling the road generation and spawning the player object

    private Player player;

    private ArrayList<RoadSegment> road;
    private final int loadedSegments;//the number of road segments that should be loaded at one given time.
    private RoadSegment currentSegment;//the segment that the player is currently in

    public GameManager(){
        loadedSegments = 5;
        init();
    }

    public void generateRandomSegment(){
        RoadSegment segment = new RoadSegment();
        if (road.isEmpty()){
            segment.transform.position = new Vector3(0,0,0);
            road.add(Methods.instantiate(segment));
            return;
        }
        RoadSegment previous = road.getFirst();

        double distance = previous.transform.size.y/2 + segment.transform.size.y/2;
        segment.transform.position = previous.transform.position.add(previous.transform.up().multiply(distance));

        road.add(Methods.instantiate(segment));
    }

    public void init(){
        player = Methods.instantiate(new Player());
        player.transform.size = new Vector3(5, 9,1);
        player.transform.orientation = 0;
        player.sprite = new Sprite("images/Car_Green.png", player, 0, 0);

        road = new ArrayList<>();
        for (int i = 0; i<= loadedSegments; i++){
            generateRandomSegment();
        }

    }

    public void update(){
        //apply player inputs TEMPORARY until we make actual keyboard input to move the player
        player.updateInputs(-1,1);


    }
}
