package backend;

import Main.Main;

import java.util.ArrayList;
import java.util.Collection;
import java.util.NoSuchElementException;

public class WorldGenManager implements GlobalUpdate {

    public ArrayList<RoadSegment> mapSegments = new ArrayList<RoadSegment>();
    public int numOfSegments = 7; //the number of segments to keep loaded at a given time

    //TODO: this is like a really stupid way of determining where to put what props...
    // but since the road is one sprite idk what else to do, please give ideas
    public double[] laneAxis = {-21.6,-12,-2.5,7.8};//the x values of the center of each lane
    public double[] roadBounds = {-30.57,22.95};//the x values of the start and end of the concrete part of the road
    public double maxDistanceFromRoad = 25;//the max distance to spawn grass props away from the edge of the road

    private Player player;
    public ArrayList<Car> allCars = new ArrayList<>();

    private Queue<RoadSegment> deletionQueue = new Queue<>();

    private void generateSegment(boolean forward){
        RoadSegment newSegment = Methods.instantiate(new RoadSegment());

        if (mapSegments.isEmpty()){//spawn at the origin if there are no other segments
            newSegment.transform.position = new Vector3(0, 0, 0);
            mapSegments.add(newSegment);
            return;
        }

        double overlap = 0.05;
        RoadSegment previous;
        double direction;

        if (forward) {
            direction = 1;
            previous = mapSegments.getLast();
        } else {
            direction = -1;
            previous = mapSegments.getFirst();
        }

        //distance is calculated from half the size of each of the two relevant segments (previous and new)
        double distance = previous.transform.size.y/2 + newSegment.transform.size.y/2 - overlap;

        newSegment.transform.position = previous.transform.position.add(previous.transform.up().multiply(distance * direction));

        newSegment.init(this);
        newSegment.createNPCS();
        allCars.addAll(newSegment.npcs);
        newSegment.setAllCars(allCars);
        if (forward) {
            mapSegments.addLast(newSegment);
            if (mapSegments.size() > numOfSegments) {
                RoadSegment removed = mapSegments.removeFirst();
                removed.unload();
            }
        } else {
            mapSegments.addFirst(newSegment);
            if (mapSegments.size() > numOfSegments) {
                RoadSegment removed = mapSegments.removeLast();
                removed.unload();
            }
        }
    }

    public WorldGenManager(Player player){
        //generate initial road segments
        for (int i = 0; i <= numOfSegments-1; i++){
            generateSegment(true);
        }
        allCars.add(player);
    }

    public void update(){
        Vector3 playerPosition = Main.gameManager.player.transform.position;
        int closestSegmentIndex = -1;
        double closestDistance = Double.MAX_VALUE;
        int index = 0;
        for (RoadSegment segment : mapSegments){
            double distance = segment.transform.position.distance(playerPosition);
            if (distance < closestDistance){
                closestSegmentIndex = index;
                closestDistance = distance;
            }
            index++;
        }

        if (closestSegmentIndex < 0) throw new IllegalStateException("should be unreachable, no closest segment found");
        int numBehind = closestSegmentIndex;
        int numAhead = mapSegments.size()-closestSegmentIndex-1;

        if (numAhead < numBehind){
            generateSegment(true);
        }
        else if(numBehind < numAhead){
            generateSegment(false);
        }
    }

    private static class Queue<T>{
        private final ArrayList<T> list = new ArrayList<>(); //was never initialized, so any use threw a NullPointerException

        public void add(T item){
            list.addLast(item);
        }

        public T remove(){
            if(list.isEmpty()) throw new NoSuchElementException("backend.Queue is empty! " + this);
            //the old version shifted elements down but never removed the last slot, so the queue never shrank
            //and kept a duplicate reference to the last element
            return list.removeFirst();
        }

        public T peek() {
            if(list.isEmpty()) throw new NoSuchElementException("backend.Queue is empty! " + this);
            return list.getFirst();
        }
    }
}
