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
            GameObject newObj = new GameObject(new Vector3(0,0,0),new Vector3(5,10,1),0.0);
            newObj.sprite = new Sprite("images/Car_Green.png",newObj);//really should have a setsprite function
            CustomMath.instantiate(newObj);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        while (isRunning){
            System.out.println(Timing.deltaTime());
            if(!fixedTime) Timing.updateTime(); else Timing.updateTime(fixedFrameRate);
            GlobalUpdate[] listeners = updateListeners.getListeners(GlobalUpdate.class);

            ArrayList<Sprite> sprites = new ArrayList<>();
            for(GlobalUpdate listener : listeners){
                listener.update();
                if (listener instanceof GameObject go && go.active && go.sprite != null){
                    go.transform.position.y +=0.01;
                    go.transform.position.x -=0.01;

                    sprites.add(go.sprite);
                }
            }
            renderer.renderNextFrame(sprites, camera);
        }
    }
}