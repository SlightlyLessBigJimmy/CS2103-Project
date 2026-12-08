package Main;

import backend.*;
import frontend.*;
import frontend.Renderer;

import javax.swing.*;
import javax.swing.event.EventListenerList;
import java.lang.reflect.Array;
import java.util.ArrayList;

public class Main {

    //volatile: menu buttons change this on the Swing event thread while the game loop reads it on the main thread.
    //Without volatile the loop thread is allowed to never see the change (that's why the loop needed the System.out.print hack).
    private static volatile GameState gameState;
    private static MainMenu mainMenu;
    private static SettingsMenu settingsMenu;
    private static InGameUI ui;
    private static PausedMenu pausedMenu;
    private static Screen currScreen;
    private static Renderer renderer;
    private static EventListenerList updateListeners = new EventListenerList();

    private static boolean fixedTime = false;
    private static int fixedFrameRate = 60;

    public static SoundManager soundManager;
    public static GameObject camera;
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

    public static void main() {
        renderer = new Renderer(900,600);
        renderer.setVisible(true);

        gameManager = Methods.instantiate(new GameManager());
        camera = Methods.instantiate(new Camera(gameManager.player));
        inputManager = new InputManager();
        soundManager = new SoundManager(gameManager.player);



        //TODO for the the following few lines do what each in-line comment asks
        renderer.addKeyListener(inputManager); //do this at init of each screen
        renderer.setFocusable(true);//do this at init of each screen
        renderer.requestFocus();//do this in screenManager every time its set
        inputManager.addListener(renderer);// has to stay here
        inputManager.addListener(soundManager);// handles the horn key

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
            System.out.println("dont you dare optimize me");
            renderer.renderNextFrame(sprites, camera.transform);

        }
    }
}