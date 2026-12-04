package frontend;

import Main.Main;

import javax.swing.*;
import java.util.ArrayList;

public class PausedMenu extends Screen{
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private final JButton _continue;
    private final JButton exit;

    public PausedMenu(JFrame frame) {
        frame.add(this);
        setSize(frame.getSize());
        frame.setComponentZOrder(this, 0);
        this.setVisible(false);

        _continue = new JButton("Continue");
        _continue.setVerticalTextPosition(AbstractButton.CENTER);
        _continue.setHorizontalTextPosition(AbstractButton.CENTER);
        _continue.setVisible(false);
        _continue.setEnabled(false);
        _continue.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        _continue.setSize(200, 30);
        _continue.addActionListener(e -> {
            Main.setState(Main.GameState.PLAYING);
        });
        add(_continue);
        buttons.add(_continue);

        exit = new JButton("Exit to Main Menu");
        exit.setVerticalTextPosition(AbstractButton.CENTER);
        exit.setHorizontalTextPosition(AbstractButton.CENTER);
        exit.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 75);
        exit.setSize(200, 30);
        exit.setEnabled(false);
        exit.setVisible(false);
        exit.addActionListener(e -> {
            Main.setState(Main.GameState.MAINMENU);
        });
        add(exit);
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
}
