package backend;

import frontend.Sprite;

import java.util.ArrayList;
import java.util.List;

public class GameManager implements GlobalUpdate {

    public Player player;

    public GameObject bush;

    public WorldGenManager worldGenManager;

    public void start(){
        //Create the player
        player = Methods.instantiate(new Player());
        player.transform.size = new Vector3(5, 9,1);
        player.sprite = new Sprite("images/Car_Green.png", player, 100, 0);

        Car car = Methods.instantiate(new Car());
        car.transform.size = new Vector3(5, 9, 1);
        car.sprite = new Sprite("images/JerseySlideSprites_Red.png", car, 100, 0);

        //Start world generation
        worldGenManager = Methods.instantiate(new WorldGenManager());

        //move the player to the starting position
        player.transform.position = worldGenManager.mapSegments.get(worldGenManager.numOfSegments/2).transform.position.copy();
        car.transform.position = player.transform.position.add(new Vector3(0, 20, 0));

        CollisionPhysicsManager collisionPhysicsManager = new CollisionPhysicsManager();
    }
}
