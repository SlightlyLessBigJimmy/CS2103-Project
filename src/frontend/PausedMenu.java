package frontend;

import Main.Main;
import backend.Transform;

import javax.swing.*;
import java.util.ArrayList;

public class PausedMenu extends Screen{
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private final JButton _continue;
    private final JButton exit;

    public PausedMenu(Renderer frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);
        //setVisible(false);
        setIgnoreRepaint(false);
        setDoubleBuffered(true);

        _continue = new JButton("Continue");
        add(_continue);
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
