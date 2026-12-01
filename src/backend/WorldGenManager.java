package backend;

import Main.Main;

import java.util.ArrayList;

public class WorldGenManager implements GlobalUpdate {

    public ArrayList<MapSegment> mapSegments = new ArrayList<MapSegment>();
    public int numOfSegments = 5; //the number of segments to keep loaded at a given time
    public MapSegment currentSegment; //the current road segment the player is located in
    private void generateSegment(){
        MapSegment newSegment = Methods.instantiate(new MapSegment());
        if (mapSegments.isEmpty()){//if there are no segments, we must be making the initial segment, just place it at the origin and continue
            newSegment.transform.position = new Vector3(0, 0, 0);
            mapSegments.add(newSegment);
            System.out.println(newSegment.transform.position);
            return;
        }

        MapSegment previous = mapSegments.getLast();//the last element is the most recently added, therefore, the previous segment

        //find the position for the new segment and place it there
        double distance = previous.transform.size.y/2 + newSegment.transform.size.y/2;//add half the length of each segment together to get the distance between their centers
        newSegment.transform.position = previous.transform.position.add(previous.transform.up().multiply(distance));//set the position of the new segment by moving in the direction the previous one is facing by the distance

        //add the new segment to the list and remove old ones if there's an overflow
        mapSegments.add(newSegment);
        if (mapSegments.size() > numOfSegments){
            mapSegments.removeFirst();
        }
        System.out.println(newSegment.transform.position);
    }

    public WorldGenManager(){
        System.out.println("e");
        //generate initial road segments
        for (int i = 0; i <= numOfSegments-1; i++){
            generateSegment();
        }
    }

    public void update(){

    }
}
