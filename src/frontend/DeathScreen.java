package frontend;

import backend.Transform;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class DeathScreen extends Screen {
    private final JButton exit;
    private final JButton retry;
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private final Color tintColor = new Color(205, 15, 15, 50);
//all the stuff for rendering the game in the background
    private Color clearColor = new Color(48, 95, 12);
    private double basePxPerGameUnit;
    private static final double GAME_UNITS_TALL = 40; //arbitrary number of game units from bottom to top of the screen
    private BufferedImage frontBuffer;
    private BufferedImage backBuffer;
    //apparently it's best practice to have a dedicated object for synchronization purposes
    private final Object swapLock = new Object();


    @Override
    public void display() {
        setVisible(true);
        for (JButton b : buttons) {
            b.setEnabled(true);
            b.setVisible(true);
            b.repaint();
        }

    }

    @Override
    public void dismiss() {
        for (JButton b : buttons) {
            b.setEnabled(false);
            b.setVisible(false);
        }
    }

    @Override
    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {

    }

//    @Override
//    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
//        //should handle window resizing?
//        if(getWidth() > 0 && getHeight() > 0 && backBuffer.getWidth() != getWidth() || backBuffer.getHeight() != getHeight()) {
//            backBuffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_4BYTE_ABGR);
//        }
//
//        Graphics2D g = backBuffer.createGraphics();
//        try {
//
//
//            Insets in = getInsets();
//            int viewW = getWidth() - in.left - in.right;
//            int viewH = getHeight() - in.top - in.bottom;
//            //JFrame buffers start at the window's top-left corner (under the title bar) - shift into the content area
//            g.translate(in.left, in.top);
//
//            GameScreen.drawFrame(g, renderableSprites, camera, viewW, viewH, basePxPerGameUnit, clearColor);
//            g.setColor(tintColor);
//            g.drawRect(0,0,getWidth(),getHeight());
//            g.dispose();
//
//            synchronized (swapLock) {
//                BufferedImage temp = frontBuffer;
//                frontBuffer = backBuffer;
//                backBuffer = temp;
//            }
//
//            //repaint();
//
//        } catch (RuntimeException e) {
//            System.out.println("Rendering error!!!" + e.getMessage());
//        }
//
//    }
//
//    @Override
//    public void paintComponent(Graphics g) {
//        super.paintComponent(g);
//        synchronized (swapLock) {
//            if (frontBuffer != null) {
//                g.setColor(tintColor);
//                g.fillRect(0,0,getWidth(),getHeight());
//                g.drawImage(frontBuffer, 0,0,null);
//            }
//        }
//
//    }


    public DeathScreen(Renderer frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);
        setIgnoreRepaint(true);
        setDoubleBuffered(true);

        retry = new JButton("Play Again?");
        retry.setVisible(false);
        retry.setEnabled(false);

        retry.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        retry.setSize(200, 30);
        retry.addActionListener(e -> {
            frame.setGameState(Renderer.GameState.PLAYING);
        });
        buttons.add(retry);
        add(retry);

        exit = new JButton("Exit to Main");
        exit.setVisible(false);
        exit.setEnabled(false);
        exit.setLocation(getWidth() / 2 - 100, getHeight() / 2 + 40);
        exit.setSize(200, 30);
        exit.addActionListener(e -> {
            frame.setGameState(Renderer.GameState.MAINMENU);
        });
        buttons.add(exit);
        add(exit);

    }
}
