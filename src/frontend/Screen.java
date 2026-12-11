package frontend;

import backend.Transform;

import javax.swing.*;
import java.util.ArrayList;

/**
 * abstract class for different entirely different screens the game could be on, such as the
 * main menu screen or the gameplay screen
 */
public abstract class Screen extends JPanel {
    //a list of all the other screens that can be accessed from this one
    public ArrayList<Screen> getsTo = new ArrayList<>(2);;
    /**
     * shows this screen
     */
    public abstract void display();

    /**
     * hides this screen
     */
    public abstract void dismiss();

    /**
     * renders a new frame of animation for animated screens
     * @param renderableSprites a list of every Sprite that could appear on screen
     * @param camera a vector that informs the positions of the Sprites relative to the screen
     */
    public abstract void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera);
}
