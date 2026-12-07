package frontend;

import Main.Main;
import backend.Transform;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class MainMenu extends Screen {
    private final JButton play;
    private final JButton settings;
    private final JButton quit_game;
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private static Image logo;

    static {
        try {
            logo = ImageIO.read(new File("images/Logo.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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

    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(logo, (this.getWidth() - logo.getWidth(null))/2 - 30, 30, logo.getWidth(null), logo.getHeight(null), null);
    }

    public MainMenu(Renderer frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);


        play = new JButton("Play");
        play.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        play.setSize(200, 30);
        play.addActionListener(e -> {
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
