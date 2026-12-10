package frontend;
import java.awt.*;
import java.util.ArrayList;

import Main.Main;
import backend.Player;
import backend.Transform;

import javax.swing.*;


//This class is a JFrame that handles the rendering of each sprite
public class Renderer extends JFrame implements InputListener{

    private volatile GameState gameState;
    private MainMenu mainMenu;
    private SettingsMenu settingsMenu;
    private GameScreen gameScreen;
    private PausedMenu pausedMenu;
    private DeathScreen deathScreen;
    private Screen currScreen;

    public enum GameState {
        PLAYING,
        MAINMENU,
        PAUSED,
        SETTINGS,
        //GAMEOVER
    }

    public GameState getGameState() {
        return gameState;

    }

    public void setGameState(GameState newVal) {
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
//            case GAMEOVER -> {
//                currScreen = deathScreen;
//                deathScreen.display();
//            }
        }
        gameState = newVal;
    }

    private void setUpScreens(){
        mainMenu = new MainMenu(this);
        settingsMenu = new SettingsMenu(this);
        pausedMenu = new PausedMenu(this);
        gameScreen = new GameScreen(this);
        deathScreen = new DeathScreen(this);
        currScreen = mainMenu;
        setGameState(GameState.MAINMENU);
    }


    public Renderer(int width, int height){
        this.setTitle("Jersey Slide");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);// TODO Change later
        this.setSize(new Dimension(width, height));
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        setUpScreens();
    }

    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        currScreen.renderNextFrame(renderableSprites, camera);
    }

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