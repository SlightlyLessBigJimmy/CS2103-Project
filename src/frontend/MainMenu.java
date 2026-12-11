package frontend;

import Main.Main;
import backend.Transform;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * custom JPanel representing the main menu screen
 */
public class MainMenu extends Screen {
    private final JButton play;
    private final JButton settings;
    private final JButton quit_game;
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private static Image logo;
    private final Color bgColor = new Color(255, 251, 118);

    static {
        try {
            logo = ImageIO.read(new File("images/Logo.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Makes this menu and its components visible
     */
    @Override
    public void display() {
        setVisible(true);
        for (JButton b : buttons) {
            b.setEnabled(true);
            b.setVisible(true);
        }
    }

    /**
     * Hides this menu
     */
    @Override
    public void dismiss() {
        for (JButton b : buttons) {
            b.setEnabled(false);
            b.setVisible(false);
        }
    }

    /**
     * displays the next animation frame for this menu
     * (currently just repaints because this menu doesn't have any animation)
     * @param renderableSprites a list of all the sprites to be rendered this frame
     * @param camera a vector that represents the relates the positions of the sprites to their
     * positions on the screen
     */
    @Override
    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        repaint();
    }

    /**
     * Overrides the default rendering operation to include drawing the logo on a yellow background.
     * @param g the <code>Graphics</code> object to protect
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(bgColor);
        g.fillRect(0,0,getWidth(),getHeight());
        g.drawImage(logo, (this.getWidth() - logo.getWidth(null))/2 - 30, 30, logo.getWidth(null), logo.getHeight(null), null);

    }

    /**
     * an instance of the main menu, containing a "play" button, a "settings" button, and a "quit" button.
     * The functions of those buttons are self-explanatory.
     * Only one main menu should ever exist.
     * @param frame the custom JFrame that is the game's window
     */
    public MainMenu(Renderer frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);


        play = new JButton("Play");
        play.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        play.setSize(200, 30);
        play.addActionListener(e -> {
            if(Main.soundManager != null){
                Main.soundManager.stopAllSounds();//Need to stop sounds from a bug
            }
            frame.setGameState(Renderer.GameState.PLAYING);
        });
        buttons.add(play);
        add(play);

        settings = new JButton("Settings");
        settings.setLocation(getWidth() / 2 - 100, getHeight() / 2 + 40);
        settings.setSize(200, 30);
        settings.addActionListener(e -> {
            frame.setGameState(Renderer.GameState.SETTINGS);
        });
        buttons.add(settings);
        add(settings);

        quit_game = new JButton("Quit");
        quit_game.setLocation(getWidth() / 2 - 100, getHeight() / 2 + 95);
        quit_game.setSize(200, 30);
        quit_game.addActionListener(e -> {
            System.exit(0);
        });
        buttons.add(quit_game);
        add(quit_game);

    }
}
