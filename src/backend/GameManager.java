package backend;

import frontend.Sprite;

public class GameManager implements GlobalUpdate {

    public Player player;

    public WorldGenManager worldGenManager;

    public GameManager(){
        //Start world generation
        worldGenManager = Methods.instantiate(new WorldGenManager());

        //Create the player
        player = Methods.instantiate(new Player());
        player.transform.size = new Vector3(5, 9,1);
        player.sprite = Methods.instantiate(new Sprite("images/Car_Green.png", player, 0, 0));
    }

}
