package frontend;
import backend.Transform;
import javax.swing.*;
import java.util.ArrayList;

/**
 * a custom JPanel that is the paused menu
 */
public class PausedMenu extends Screen{
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private final JButton _continue;
    private final JButton exit;

    /**
     * an instance of the paused menu, containing a button to return to the game and a button to exit to the
     * main menu. Only one paused menu should ever be created.
     * @param frame the custom JFrame that serves as the game's window.
     */
    public PausedMenu(Renderer frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);
        setIgnoreRepaint(false);
        setDoubleBuffered(true);

        _continue = new JButton("Continue");
        _continue.setVerticalTextPosition(AbstractButton.CENTER);
        _continue.setHorizontalTextPosition(AbstractButton.CENTER);
        _continue.setVisible(false);
        _continue.setEnabled(false);
        _continue.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        _continue.setSize(200, 30);
        _continue.addActionListener(e -> {
            frame.setGameState(Renderer.GameState.PLAYING);
        });
        buttons.add(_continue);
        add(_continue);

        exit = new JButton("Exit to Main Menu");
        add(exit);
        exit.setVerticalTextPosition(AbstractButton.CENTER);
        exit.setHorizontalTextPosition(AbstractButton.CENTER);
        exit.setLocation(getWidth() / 2 - 100, getHeight() / 2 + 50);
        exit.setSize(200, 30);
        exit.setEnabled(false);
        exit.setVisible(false);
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
        //does nothing for now. would be nice if there was an animation.
    }
}
