package Main;

import backend.*;
import frontend.*;
import frontend.Renderer;

import javax.swing.*;
import javax.swing.event.EventListenerList;
import java.awt.*;
import java.util.ArrayList;

public class Main {

    public static Renderer renderer;
    private static EventListenerList updateListeners = new EventListenerList();

    private static boolean fixedTime = false;
    private static int fixedFrameRate = 60;

    public static SoundManager soundManager;
    public static Camera camera;
    public static InputManager inputManager;
    public static GameManager gameManager;

    //probably wanna change this later for proper encapsulation
    public static void addToUpdateListeners(GlobalUpdate listener){
        listener.start();
        updateListeners.add(GlobalUpdate.class, listener);
    }

    public static void removeFromUpdateListeners(GlobalUpdate listener) {
        updateListeners.remove(GlobalUpdate.class, listener);
    }

    private static void idle() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void startGame() {
        updateListeners = new EventListenerList();
        gameManager = Methods.instantiate(new GameManager());
        soundManager = new SoundManager(gameManager.getPlayer());
        camera = Methods.instantiate(new Camera(gameManager.getPlayer()));
        inputManager = new InputManager();
        inputManager.addListener(gameManager.getPlayer());// has to stay here
        inputManager.addListener(soundManager);// handles the horn key
        inputManager.addListener(renderer.getGameScreen());
        renderer.addKeyListener(inputManager);
    }

    public static void main() {
        renderer = new Renderer(900,600);
        renderer.setVisible(true);

        //TODO for the the following few lines do what each in-line comment asks
        renderer.setFocusable(true);//do this at init of each screen
        renderer.requestFocus();//do this in screenManager every time its set


        ArrayList<Sprite> sprites = new ArrayList<>();

        while(true) {
            if (!fixedTime) Timing.updateTime();
            else Timing.updateTime(fixedFrameRate);
            if (renderer.getGameState() == Renderer.GameState.PLAYING) {
                GlobalUpdate[] listeners = updateListeners.getListeners(GlobalUpdate.class);
                inputManager.runActions();

                sprites = new ArrayList<>();

                soundManager.update();

                for (GlobalUpdate listener : listeners) {
                    listener.update();
                    listener.hiddenUpdate();
                    if (listener instanceof GameObject go && go.active && go.sprite != null) {
                        sprites.add(go.sprite);
                    }
                }
                for (GlobalUpdate listener : listeners) {
                    listener.lateUpdate();
                }
            }

            idle();

            if (camera != null){
                renderer.renderNextFrame(sprites, camera.getTransform());
            }


        }

    }
}

