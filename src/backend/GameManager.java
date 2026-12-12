package backend;

import frontend.Sprite;

import java.util.ArrayList;
import java.util.List;

/**
 * A class which handles initialization for all things that require it, such as the player on game startup.
 */
public class GameManager implements GlobalUpdate {

    protected Player player;

    protected WorldGenManager worldGenManager;

    /**
     * Start is called once upon game initialization.
     *
     * Create the player and begin world generation.
     */
    public void start(){
        System.out.println("GameStarted");
        //Create the player
        player = Methods.instantiate(new Player());
        player.getTransform().size = new Vector3(5, 9,1);
        player.sprite = new Sprite("images/Car_Green.png", player, 100, 0);

        //Start world generation
        worldGenManager = Methods.instantiate(new WorldGenManager());

        //move the player to the starting position
        Vector3 playerStartingPos = new Vector3(0,170,0);
        player.getTransform().position = playerStartingPos;


        /*
        NPC npcTest = Methods.instantiate(new NPC());
        npcTest.transform.position = playerStartingPos.add(new Vector3(0,-20,0));
*/
        new CollisionPhysicsManager();
    }

    /**
     * Get the player reference
     * @return a reference to the player
     */
    public Player getPlayer() {
        return this.player;
    }
}
