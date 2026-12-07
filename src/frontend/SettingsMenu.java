package frontend;

import Main.Main;
import backend.Transform;

import javax.swing.*;
import java.util.ArrayList;

public class SettingsMenu extends Screen {
    private final JButton exit;
    private final ArrayList<JButton> buttons = new ArrayList<>();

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

    @Override
    public void display() {
        setVisible(true);
        for (JButton b : buttons) {
            b.setEnabled(true);
            b.setVisible(true);
        }

    }

    @Override
    public void dismiss() {
        setVisible(false);
        for (JButton b : buttons) {
            b.setEnabled(false);
            b.setVisible(false);
        }
    }

    @Override
    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        //does nothing for now. would be nice if there was an animation.
    }
}
