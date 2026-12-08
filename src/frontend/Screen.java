package frontend;

import backend.Transform;

import javax.swing.*;
import java.util.ArrayList;

public abstract class Screen extends JPanel {
    public abstract void display();
    public abstract void dismiss();
    public abstract void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera);
}
