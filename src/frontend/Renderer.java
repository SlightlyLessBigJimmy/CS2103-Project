package frontend;
import java.awt.*;
import java.util.ArrayList;

import Main.Main;
import backend.Player;
import backend.Transform;

import javax.swing.*;

/**
 * This class is a JFrame that handles the which Screen(s) should be rendered at any time and keeps
 * track of whether the game is playing, paused, or on a menu screen. It also handles player controls
 * for some reason.
 */
public class Renderer extends JFrame implements InputListener {
    //volatility ensures everything that accesses this value will immediately see when another thread changes it
    private volatile GameState gameState;
    private MainMenu mainMenu;
    private SettingsMenu settingsMenu;
    private GameScreen gameScreen;
    private PausedMenu pausedMenu;
    private Screen currScreen;

    public enum GameState {
        PLAYING,
        MAINMENU,
        PAUSED,
        SETTINGS
    }

    /**
     * gets the gameState
     * @return an enum representing whether the game is playing, paused, or in a menu
     */
    public GameState getGameState() {
        return gameState;

    }

    /**
     * Sets the gameState to a different gameState and handles the resulting screen changes. Does
     * nothing if the game already had that state
     * @param newVal the desired GameState
     */
    public void setGameState(GameState newVal) {
        if (newVal == gameState) {return;}
        switch(newVal) {
            case MAINMENU -> {
                currScreen.dismiss();
                currScreen = mainMenu;
                mainMenu.display();
            }
            case PLAYING -> {
                if(gameState != GameState.PAUSED) Main.startGame();
                currScreen.dismiss();
                currScreen = gameScreen;
                gameScreen.display();
            }
            case PAUSED -> {
                currScreen = pausedMenu;
                pausedMenu.display();
            }
            case SETTINGS -> {
                currScreen.dismiss();
                currScreen = settingsMenu;
                settingsMenu.display();
            }
        }
        gameState = newVal;
    }

    /**
     * Initializes all the screens and sets the gameState to "MAINMENU"
     */
    private void setUpScreens(){
        mainMenu = new MainMenu(this);
        settingsMenu = new SettingsMenu(this);
        pausedMenu = new PausedMenu(this);
        gameScreen = new GameScreen(this);
        currScreen = mainMenu; //necessary to prevent a NullPointerException
        setGameState(GameState.MAINMENU);
    }

    /**
     * Constructs a renderer with the specified dimensions
     * @param width the width of the renderer
     * @param height the height of the renderer
     */
    public Renderer(int width, int height){
        this.setTitle("Jersey Slide");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);// TODO Change later
        this.setSize(new Dimension(width, height));
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        setUpScreens();
    }

    /**
     * tells the current screen to render a new frame
     * @param renderableSprites a list of all sprites that might appear on screen (if currScreen is gameScreen)
     * @param camera  vector that informs what region of game space will appear on screen (if currScreen is gameScreen)
     */
    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        currScreen.renderNextFrame(renderableSprites, camera);
    }

    /**
     * Handles player controls
     * @param action a String representing the action the corresponds to the key the player pressed
     *               or released, such as "honk" or "drive."
     * @param pressed boolean whether the action was a keyPressed or keyReleased event
     */
    @Override
    public void onAction(String action, boolean pressed){//we just detect the move on each screen in the frontend and let the backend know
        Player player = Main.gameManager.player;
        SoundManager soundManager = Main.soundManager;
        if (player == null) return;
        switch (action){
            case "drive" ->{
                player.accelerate(pressed);
               // soundManager.getSound("engine").setTargetPitch();
               // soundManager.getSound("engine").setTargetVolume();
            }
            case "brake" ->{
                player.brake(pressed);
            }
            case "left" -> {
                player.turningLeft(pressed);
            }
            case "right" ->{
                player.turningRight(pressed);
            }
            case "esc" ->{
                    //this only happens while the game is playing
                    if (pressed) {
                        setGameState(GameState.PAUSED);
                    }
            }
            case "die" -> {
                //for testing purposes
                if (pressed) {
                    //setGameState(GameState.GAMEOVER);
                    Main.gameManager.player.isAlive = false;
                }
                 }
            default -> {}//we don't care about this input
        }
    }
}