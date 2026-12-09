package backend;

import frontend.Sprite;

import java.util.ArrayList;
import java.util.Random;

public class RoadSegment extends GameObject{
    int potentialNpcsPerRoad = 3;
    private WorldGenManager manager;
    public ArrayList<GameObject> props = new ArrayList<>();//objects that should be spawned with each road segment, and destroyed with them too.
    public ArrayList<NPC> npcs = new ArrayList<>(); //NPC's should be spawned with each road segment like props, but not be destroyed with them too.
    public ArrayList<Car> allCars = new ArrayList<>();

    //TODO: this is like a really stupid way of determining where to put what props...
    // but since the road is one sprite idk what else to do, please give ideas
    private double[] laneAxis = {-21.6,-12,-2.5,7.8};//the x values of the center of each lane
    private double[] roadBounds = {-30.57,22.95};//the x values of the start and end of the concrete part of the road
    private double maxDistanceFromRoad = 25;//the max distance to spawn grass props away from the edge of the road


    private void addProp(GameObject prop){
        props.add(prop);
    }

    /**
     * generates a random selection of props given a number of each type of prop
     * @param numLaneProps lane props are props that are locked to each individual lane
     * @param numGrassProps grass props are props that only spawn off the road (on the grass)
     * @param numRoadProps road props can spawn anywhere on the road (not locked to lanes)
     */
    private void generateRandomProps(int numLaneProps, int numGrassProps, int numRoadProps){
        for (int i = 0; i < numLaneProps; i++){
            GameObject prop = PropRegistry.getRandom(PropRegistry.Category.LANE);
            prop.transform.position = new Vector3(
                    manager.laneAxis[Methods.random.nextInt(0,manager.laneAxis.length)],
                    Methods.random.nextDouble(transform.position.y - transform.size.y/2, transform.position.y + transform.size.y/2),
                    0
            );
            addProp(Methods.instantiate(prop));
        }
        for (int i = 0; i < numGrassProps; i++){
            GameObject prop = PropRegistry.getRandom(PropRegistry.Category.GRASS);

            double x;
            if (Methods.random.nextBoolean()){
                x = Methods.random.nextDouble(manager.roadBounds[1], manager.roadBounds[1]+manager.maxDistanceFromRoad);
            }
            else {
                x = Methods.random.nextDouble(manager.roadBounds[0]-manager.maxDistanceFromRoad, manager.roadBounds[0]);
            }


            prop.transform.position = new Vector3(
                    x,
                    Methods.random.nextDouble(transform.position.y - transform.size.y/2, transform.position.y + transform.size.y/2),
                    0
            );
            addProp(Methods.instantiate(prop));
        }
        for (int i = 0; i < numRoadProps; i++){
            GameObject prop = PropRegistry.getRandom(PropRegistry.Category.ROAD);
            prop.transform.position = new Vector3(
                    Methods.random.nextDouble(manager.roadBounds[0], manager.roadBounds[1]),
                    Methods.random.nextDouble(transform.position.y - transform.size.y/2, transform.position.y + transform.size.y/2),
                    0
            );
            addProp(Methods.instantiate(prop));
        }

    }

    public void init(WorldGenManager manager){
        this.manager = manager;
        generateRandomProps(0,Methods.random.nextInt(0,7),Methods.random.nextInt(0,2));

    }

    public RoadSegment(){
        this.sprite = new Sprite("images/RoadSegment.png", this, -10, 0);
        this.transform.size = new Vector3(60,60,1);
    }
    //lot of randomization for more dynamic NPC spawning
    public void createNPCS() {
        int numberOfNPCS = (int)(Math.random()*potentialNpcsPerRoad); //might change this number later depending if there are too many NPC's or too few
        for (int i = 0; i < numberOfNPCS; i++) {
            double npcSpawnX = 0;
            double npcSpawnY = 0;
            NPC npc = Methods.instantiate(new NPC());
            do {
            npcSpawnX = switch ((int) (Math.random() * 4)) { //choosing a random lane for the npc to appear in
                case 0 -> -21;
                case 1 -> -11.5;
                case 2 -> -2;
                case 3 -> 7.5;
                default -> npcSpawnX;
            };
                npcSpawnY = (Math.random() * 50) + this.transform.position.y;
            }while(npcSpawnTaken(npc, npcSpawnX, npcSpawnY)); //making sure NPC's don't spawn on top of each other (this doesn't work in the case of an NPC from an existing road overlapping with a spawn location, due to the List of NPC's being per roadSegment, TODO: make npc list be for all roadSegments together)
            npcs.add(npc);
            npc.transform.position.x = npcSpawnX;
            npc.transform.position.y = npcSpawnY;
        }
    }

    private boolean npcSpawnTaken(NPC npc, double npcSpawnX, double npcSpawnY){
        for (NPC value : npcs) {
            if ((npcSpawnX >= value.transform.position.x - 5 && npcSpawnX <= value.transform.position.x + 5) && (npcSpawnY >= value.transform.position.y - 10 && npcSpawnY <= value.transform.position.y + 10))
                return true;
        }
        for (Car value : allCars){
            if ((npcSpawnX >= value.transform.position.x - 5 && npcSpawnX <= value.transform.position.x + 5) && (npcSpawnY >= value.transform.position.y - 10 && npcSpawnY <= value.transform.position.y + 10))
                return true;
        }
        return false;
    }

    public void unload(){
        for (GameObject prop : props){
            prop.destroy();
        }
        props.clear(); //drop references to the destroyed props
        this.destroy();
    }

    public void setAllCars(ArrayList<Car> allCars) {
        this.allCars = allCars;
        for (NPC npc : npcs) {
            npc.allCars = allCars;
        }
    }
}
