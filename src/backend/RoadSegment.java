package backend;

import frontend.Sprite;

import java.util.ArrayList;

public class RoadSegment extends GameObject{
    int potentialNpcsPerRoad = 4;
    public ArrayList<GameObject> props = new ArrayList<>();//objects that should be spawned with each road segment, and destroyed with them too.
    public ArrayList<NPC> npcs = new ArrayList<>(); //NPC's should be spawned with each road segment like props, but not be destroyed with them too.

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
        return false;
    }

    public void unload(){
        for (GameObject prop : props){
            prop.destroy();
        }
        this.destroy();
    }
}
