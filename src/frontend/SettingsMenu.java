package frontend;
import backend.Transform;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * a custom JPanel that holds the settings menu. Currently, there are no settings.
 */
public class SettingsMenu extends Screen {
    private final JButton exit;
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private final Color bgColor = new Color(255, 251, 118);

    /**
     * An instance of the settings menu, which contains only a button to exit back to the main menu right now
     * @param frame the custom JFrame that is the game's window
     */
    public SettingsMenu(Renderer frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);

        exit = new JButton("Exit");
        add(exit);
        exit.setVerticalTextPosition(AbstractButton.CENTER);
        exit.setHorizontalTextPosition(AbstractButton.CENTER);
        exit.setEnabled(false);
        exit.setVisible(false);
        exit.setLocation(getWidth() / 2 - 100, getHeight()/2 - 15);
        exit.setSize(200, 30);
        exit.addActionListener(e -> {
            frame.setGameState(Renderer.GameState.MAINMENU);
        });
        buttons.add(exit);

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
     * (currently empty because this menu doesn't have any animation)
     * @param renderableSprites a list of all the sprites to be rendered this frame
     * @param camera a vector that represents the relates the positions of the sprites to their
     * positions on the screen
     */
    @Override
    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        repaint();
    }

    /**
     * Overrides the default rendering operation to include drawing a yellow background.
     * @param g the <code>Graphics</code> object to protect
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(bgColor);
        g.fillRect(0,0,getWidth(),getHeight());
    }
}
