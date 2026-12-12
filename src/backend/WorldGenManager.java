package backend;

import Main.Main;
import frontend.Sprite;

import java.lang.invoke.MethodHandle;
import java.util.ArrayList;

/**
 * Manages the generation of the roads, so only 7 exist at any given time around the player.
 * Holds the road's layout data for spawning props.
 */
public class WorldGenManager implements GlobalUpdate {

    public ArrayList<RoadSegment> mapSegments = new ArrayList<RoadSegment>();
    public int numOfSegments = 7; //the number of segments to keep loaded at a given time

    //TODO: this is like a really stupid way of determining where to put what props...
    // but since the road is one sprite idk what else to do, please give ideas
    public double[] lanes = {-21.6, -12, -2.5, 7.8};//the x values of the center of each lane
    public double[] roadBounds = {-30.57, 22.95};//the x values of the start and end of the concrete part of the road
    public double maxDistanceFromRoad = 25;//the max distance to spawn grass props away from the edge of the road

    private Player player;

    /**
     * Creates a new road segment and removes one from the other side of the road.
     *
     * @param forward whether to generate the segment ahead of the last one or the other side.
     * @param shouldSpawnNPCs whether NPCs can spawn on this segment
     */
    private void generateSegment(boolean forward, boolean shouldSpawnNPCs) {
        RoadSegment newSegment = Methods.instantiate(new RoadSegment());

        if (mapSegments.isEmpty()) {//spawn at the origin if there are no other segments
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
        double distance = previous.transform.size.y / 2 + newSegment.transform.size.y / 2 - overlap;

        newSegment.transform.position = previous.transform.position.add(previous.transform.up().multiply(distance * direction));

        newSegment.init(this, shouldSpawnNPCs);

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

    /**
     * Creates the manager and generates the initial road the player starts on.
     * @param player the player
     */
    public WorldGenManager(Player player) {
        //generate initial road segments
        for (int i = 0; i <= numOfSegments - 1; i++) {
            generateSegment(true, false);
        }
    }

    /**
     * Update is called every frame.
     *
     * Finds the segment closest to the player and generates a new segment in whichever direction
     * has less segments loaded.
     */
    public void update() {
        Vector3 playerPosition = Main.gameManager.player.transform.position;
        int closestSegmentIndex = -1;
        double closestDistance = Double.MAX_VALUE;
        int index = 0;
        for (RoadSegment segment : mapSegments) {
            double distance = segment.transform.position.distance(playerPosition);
            if (distance < closestDistance) {
                closestSegmentIndex = index;
                closestDistance = distance;
            }
            index++;
        }

        if (closestSegmentIndex < 0) throw new IllegalStateException("should be unreachable, no closest segment found");
        int numBehind = closestSegmentIndex;
        int numAhead = mapSegments.size() - closestSegmentIndex - 1;

        if (numAhead < numBehind) {
            generateSegment(true, true);
        } else if (numBehind < numAhead) {
            generateSegment(false, true);
        }
    }

    /**
     * A segment of road with a reference to its props so it can destroy them as it is unloaded
     */
    private class RoadSegment extends GameObject {
        private WorldGenManager manager;
        public ArrayList<GameObject> props = new ArrayList<>();//objects that should be spawned with each road segment, and destroyed with them too.

        //TODO: this is like a really stupid way of determining where to put what props...
        // but since the road is one sprite idk what else to do, please give ideas
        private double[] laneAxis = {-21.6, -12, -2.5, 7.8};//the x values of the center of each lane
        private double[] roadBounds = {-30.57, 22.95};//the x values of the start and end of the concrete part of the road
        private double maxDistanceFromRoad = 25;//the max distance to spawn grass props away from the edge of the road


        /**
         * Adds a prop to this segment's list, so it will be destroyed when the segment unloads.
         * @param prop the prop to add to this segment.
         */
        private void addProp(GameObject prop) {
            props.add(prop);
        }

        /**
         * generates a random selection of props given a number of each type of prop
         *
         * @param numLaneProps  lane props are props that are locked to each individual lane
         * @param numGrassProps grass props are props that only spawn off the road (on the grass)
         * @param numRoadProps  road props can spawn anywhere on the road (not locked to lanes)
         */
        private void generateRandomProps(int numLaneProps, int numGrassProps, int numRoadProps) {
            for (int i = 0; i < numLaneProps; i++) {
                GameObject prop = PropRegistry.getRandom(PropRegistry.Category.LANE);
                prop.transform.position = new Vector3(
                        manager.lanes[Methods.random.nextInt(0, manager.lanes.length)],
                        Methods.random.nextDouble(transform.position.y - transform.size.y / 2, transform.position.y + transform.size.y / 2),
                        0
                );
                addProp(Methods.instantiate(prop));
            }
            for (int i = 0; i < numGrassProps; i++) {
                GameObject prop = PropRegistry.getRandom(PropRegistry.Category.GRASS);

                double x;
                if (Methods.random.nextBoolean()) {
                    x = Methods.random.nextDouble(manager.roadBounds[1], manager.roadBounds[1] + manager.maxDistanceFromRoad);
                } else {
                    x = Methods.random.nextDouble(manager.roadBounds[0] - manager.maxDistanceFromRoad, manager.roadBounds[0]);
                }


                prop.transform.position = new Vector3(
                        x,
                        Methods.random.nextDouble(transform.position.y - transform.size.y / 2, transform.position.y + transform.size.y / 2),
                        0
                );
                addProp(Methods.instantiate(prop));
            }
            for (int i = 0; i < numRoadProps; i++) {
                GameObject prop = PropRegistry.getRandom(PropRegistry.Category.ROAD);
                prop.transform.position = new Vector3(
                        Methods.random.nextDouble(manager.roadBounds[0], manager.roadBounds[1]),
                        Methods.random.nextDouble(transform.position.y - transform.size.y / 2, transform.position.y + transform.size.y / 2),
                        0
                );
                addProp(Methods.instantiate(prop));
            }

        }

        /**
         * Spawns an NPC at a random lane
         */
        private void generateRandomNPCs(){
            NPC npc = Methods.instantiate(new NPC());
            double offset = Methods.random.nextDouble(-0.5,0.5);
            npc.transform.position = new Vector3(lanes[Methods.random.nextInt(0, lanes.length)] + offset,this.transform.position.y,0);
        }

        /**
         * Initializes the segment.
         *
         * @param manager the WorldGenManager that created this segment.
         * @param shouldSpawnNPCs whether an NPC car should spawn on this segment.
         */
        public void init(WorldGenManager manager, boolean shouldSpawnNPCs) {
            this.manager = manager;
            generateRandomProps(0,Methods.random.nextInt(0,7),Methods.random.nextInt(-2,3));
            if(shouldSpawnNPCs){
                generateRandomNPCs();
            }
        }

        /**
         * Creates a new road segment with its sprite and default size.
         */
        public RoadSegment() {
            this.sprite = new Sprite("images/RoadSegment.png", this, -10, 0);
            this.transform.size = new Vector3(60, 60, 1);
        }


        /**
         * Destroys all of this segment's props and then this segment,
         */
        public void unload() {
            for (GameObject prop : props) {
                prop.destroy();
            }
            props.clear(); //drop references to the destroyed props
            this.destroy();
        }
    }
}
