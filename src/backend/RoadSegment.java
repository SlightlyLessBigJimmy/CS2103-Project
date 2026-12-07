package backend;

import frontend.Sprite;

import java.util.ArrayList;
import java.util.Random;

public class RoadSegment extends GameObject{
    public ArrayList<GameObject> props = new ArrayList<>();//objects that should be spawned with each road segment, and destroyed with them too.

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
                    laneAxis[Methods.random.nextInt(0,laneAxis.length)],
                    Methods.random.nextDouble(transform.position.y - transform.size.y/2, transform.position.y + transform.size.y/2),
                    0
            );
            addProp(Methods.instantiate(prop));
        }
        for (int i = 0; i < numGrassProps; i++){
            GameObject prop = PropRegistry.getRandom(PropRegistry.Category.GRASS);

            double x;
            if (Methods.random.nextBoolean()){
                x = Methods.random.nextDouble(roadBounds[1], roadBounds[1]+maxDistanceFromRoad);
            }
            else {
                x = Methods.random.nextDouble(roadBounds[0]-maxDistanceFromRoad, roadBounds[0]);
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
                    Methods.random.nextDouble(roadBounds[0], roadBounds[1]),
                    Methods.random.nextDouble(transform.position.y - transform.size.y/2, transform.position.y + transform.size.y/2),
                    0
            );
            addProp(Methods.instantiate(prop));
        }

    }

    public void init(){
        generateRandomProps(0,Methods.random.nextInt(1,3),1);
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
