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
        player.sprite = new Sprite("images/Car_Green.png", player, 0, 0);

        //Start world generation
        worldGenManager = Methods.instantiate(new WorldGenManager());

        //move the player to the starting position
        player.transform.position = worldGenManager.mapSegments.get(worldGenManager.numOfSegments/2).transform.position.copy();

        //Create the player
        bush = new GameObject(new Transform(
                new Vector3(0,190,0),
                new Vector3(10,10,1),
                0
        ));

        bush.sprite = new Sprite("images/bush.png", bush, 0, 0);
        bush.addComponent(new Hitbox(
                new ArrayList<Vector3>(List.of(
                        new Vector3(-0.5,-0.5,0),
                        new Vector3(-0.5,0.5, 0),
                        new Vector3(0.5,0.5, 0),
                        new Vector3(0.5,-0.5,0)
                )),
                bush
        ));
        bush.addComponent(new RigidBody(bush));
        Main.Main.addToUpdateListeners(bush);

        CollisionPhysicsManager collisionPhysicsManager = new CollisionPhysicsManager();
    }

    public void update(){
        System.out.println(bush.transform.position);
    }
}
