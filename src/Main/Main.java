package Main;

import backend.*;
import frontend.*;

import javax.swing.event.EventListenerList;
import java.io.IOException;
import java.util.ArrayList;

public class Main {
    private static boolean isRunning = true;
    private static EventListenerList updateListeners = new EventListenerList();

    private static boolean fixedTime = false;
    private static int fixedFrameRate = 60;

    public static Transform camera;
    public static Player player;

    //problably wanna change this later for proper encapsulation
    public static void addToUpdateListeners(GlobalUpdate listener){
        updateListeners.add(GlobalUpdate.class, listener);
    }

    public static void removeFromUpdateListeners(GlobalUpdate listener) {
        updateListeners.remove(GlobalUpdate.class, listener);
    }

    public static void main() {

        Renderer renderer = new Renderer(900,600);
        renderer.setVisible(true);
        renderer.setVisible(true);
        camera = new Transform();

        try {
            GameObject testObj = (GameObject) CustomMath.instantiate(new Player());
            testObj.transform.size = new Vector3(0.1, 0.1,1);
            Sprite testSprite = (Sprite) CustomMath.instantiate(new Sprite("images/Car_Green.png", testObj, 0, 30));


            //This is a much better way to have the objects load instead of instantiating sprites too we just instantiate the game objects
            player = new Player();
            player.sprite  =new Sprite("images/Car_Green.png",player);//really should have a setsprite function
            //GameObject newObj = new GameObject(new Vector3(0,0,0),new Vector3(5,10,1),0.0);
            player.transform.size = new Vector3(5,10,1);
            CustomMath.instantiate(player);
            //CustomMath.instantiate(newObj);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //TODO for the the following few lines do what each in-line comment asks
        InputManager inputs = new InputManager();//has to stay here
        renderer.addKeyListener(inputs); //do this at init of each screen
        renderer.setFocusable(true);//do this at init of each screen
        renderer.requestFocus();//do this in screenManager every time its set
        inputs.addListener(renderer);// has to stay here

        while (isRunning){
            // System.out.println(Timing.deltaTime());
            if(!fixedTime) Timing.updateTime(); else Timing.updateTime(fixedFrameRate);
            GlobalUpdate[] listeners = updateListeners.getListeners(GlobalUpdate.class);

            inputs.runActions();//check for any inputs

            ArrayList<Sprite> sprites = new ArrayList<>();

            for(GlobalUpdate listener : listeners){
                listener.update();
                if (listener instanceof GameObject go && go.active && go.sprite != null){
                    sprites.add(go.sprite);
                }
            }
            renderer.renderNextFrame(sprites, camera);
        }
    }
}