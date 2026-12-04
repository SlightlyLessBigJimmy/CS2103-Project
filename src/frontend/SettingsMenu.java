package frontend;

import Main.Main;

import javax.swing.*;
import java.util.ArrayList;

public class SettingsMenu extends Screen {
    private final JButton exit;
    private final ArrayList<JButton> buttons = new ArrayList<>();

    public SettingsMenu(JFrame frame) {
        frame.add(this);
        setSize(frame.getSize());
        frame.setComponentZOrder(this, 0);

        exit = new JButton("Exit");

        exit.setVerticalTextPosition(AbstractButton.CENTER);
        exit.setHorizontalTextPosition(AbstractButton.CENTER);
        exit.setEnabled(false);
        exit.setVisible(false);
        exit.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        exit.setSize(200, 30);
        exit.addActionListener(e -> {
            Main.setState(Main.GameState.MAINMENU);
        });
        buttons.add(exit);
        add(exit);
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
