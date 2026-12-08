package backend;

import frontend.Sprite;

import java.util.ArrayList;

public class RoadSegment extends GameObject{
    public ArrayList<GameObject> props = new ArrayList<>();//objects that should be spawned with each road segment, and destroyed with them too.
    private WorldGenManager manager;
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
        generateRandomProps(0,Methods.random.nextInt(0,3),Methods.random.nextInt(-3,2));

    }

    public RoadSegment(){
        this.sprite = new Sprite("images/RoadSegment.png", this, -10, 0);
        this.transform.size = new Vector3(60,60,1);
    }

    public void unload(){
        for (GameObject prop : props){
            prop.destroy();
        }
        props.clear(); //drop references to the destroyed props
        this.destroy();
    }
}
