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

    public enum GameState {
        PLAYING,
        MAINMENU,
        PAUSED,
        SETTINGS
    }

    public static GameState getGameState() {
        return gameState;

    }

    public static void setState(GameState newVal) {
        currScreen.dismiss();
        gameState = newVal;
        switch(newVal) {
            case MAINMENU -> {
                currScreen = mainMenu;
                mainMenu.display();
                renderer.clearGraphics();
            }
            case PLAYING -> {
                currScreen = ui;
                ui.display();
            }
            case PAUSED -> {
                currScreen = pausedMenu;
                pausedMenu.display();
            }
            case SETTINGS -> {
                currScreen = settingsMenu;
                settingsMenu.display();
            }

        }
    }
    //probably wanna change this later for proper encapsulation
    public static void addToUpdateListeners(GlobalUpdate listener){
        listener.start();
        updateListeners.add(GlobalUpdate.class, listener);
    }

    public static void removeFromUpdateListeners(GlobalUpdate listener) {
        updateListeners.remove(GlobalUpdate.class, listener);
    }

    public static GlobalUpdate[] getUpdateListeners(){
        return updateListeners.getListeners(GlobalUpdate.class);
    }

    private static void setUpMenus(JFrame renderer){
        mainMenu = new MainMenu(renderer);
        settingsMenu = new SettingsMenu(renderer);
        pausedMenu = new PausedMenu(renderer);
        ui = new InGameUI();
        currScreen = mainMenu;
        setState(GameState.MAINMENU);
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

        setUpMenus(renderer);

        //TODO for the the following few lines do what each in-line comment asks
        renderer.addKeyListener(inputManager); //do this at init of each screen
        renderer.setFocusable(true);//do this at init of each screen
        renderer.requestFocus();//do this in screenManager every time its set
        inputManager.addListener(renderer);// has to stay here
        inputManager.addListener(soundManager);// handles the horn key

        while(true) {
            switch (gameState) {
                case PLAYING: {
                    if (!fixedTime) Timing.updateTime();
                    else Timing.updateTime(fixedFrameRate);
                    GlobalUpdate[] listeners = updateListeners.getListeners(GlobalUpdate.class);
                    inputManager.runActions();
                    ArrayList<Sprite> sprites = new ArrayList<>();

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
                    renderer.renderNextFrame(sprites, camera.transform);
                    break; //previously fell through into the menu cases every frame
                }
                case MAINMENU:
                    //TODO:display background animation loop?
                case SETTINGS:
                case PAUSED: {
                    //Nothing to simulate in menus, so sleep briefly instead of spinning a CPU core at 100%.
                    //(gameState is volatile, so the loop still notices when a button changes the state.)
                    idle();
                    break;
                }
            }
        }
    }
}