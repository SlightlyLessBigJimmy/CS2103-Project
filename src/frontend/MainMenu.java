package frontend;

import Main.Main;

import javax.swing.*;
import java.util.ArrayList;

public class MainMenu extends Screen {
    private final JButton play;
    private final JButton settings;
    private final ArrayList<JButton> buttons = new ArrayList<>();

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

    public MainMenu(JFrame frame) {
        frame.add(this);
        setSize(frame.getSize());
        play = new JButton("Play");
        play.setVerticalTextPosition(AbstractButton.CENTER);
        play.setHorizontalTextPosition(AbstractButton.CENTER);
        play.setVisible(true);
        add(play);
        play.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        play.setSize(200, 30);
        play.addActionListener(e -> {
            Main.setState(Main.GameState.GAME);
            dismiss();
        });
        buttons.add(play);

        settings = new JButton("Settings");
        add(settings);
        settings.setLocation(getWidth() / 2 - 100, getHeight() / 2 + 40);
        settings.setSize(200, 30);
        settings.addActionListener(e -> {
            Main.setState(Main.GameState.SETTINGS);
        });
        buttons.add(settings);


    }
}
