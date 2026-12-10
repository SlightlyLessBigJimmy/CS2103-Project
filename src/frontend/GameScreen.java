package frontend;

import Main.Main;
import backend.Transform;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;

public class GameScreen extends Screen {
    private Color clearColor = new Color(48, 95, 12);
    private double basePxPerGameUnit;
    private static final double GAME_UNITS_TALL = 40; //arbitrary number of game units from bottom to top of the screen
    private BufferedImage frontBuffer;
    private BufferedImage backBuffer;
    //apparently it's best practice to have a dedicated object for synchronization purposes
    private final Object swapLock = new Object();

    private JLabel score;
    private JProgressBar healthBar;
    private BufferedImage speedDial;
    private BufferedImage finger;
    private int fingerX,fingerY;
    private double fingerAngle; // radians
    private JButton retry;
    private JButton exit;

    public GameScreen(JFrame frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);
        setVisible(false);
        setIgnoreRepaint(false);
        setDoubleBuffered(true);
        //not sure which Image type is best
        backBuffer = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_4BYTE_ABGR);
        frontBuffer = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_4BYTE_ABGR);

        basePxPerGameUnit = (double) this.getHeight() / GAME_UNITS_TALL;
        initUserInterface();
    }

    @Override
    public void display() {
        setVisible(true);
    }

    @Override
    public void dismiss() {
    }

    @Override
    protected void paintComponent(Graphics g) {
        synchronized (swapLock) {
            if (frontBuffer != null) {
                g.drawImage(frontBuffer, 0,0,null);
                updateUserInterface();
            }
        }

    }


    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        //should handle window resizing?
        if(getWidth() > 0 && getHeight() > 0 && backBuffer.getWidth() != getWidth() || backBuffer.getHeight() != getHeight()) {
            backBuffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_4BYTE_ABGR);
        }

        Graphics2D g = backBuffer.createGraphics();
        try {
            Insets in = getInsets();
            int viewW = getWidth() - in.left - in.right;
            int viewH = getHeight() - in.top - in.bottom;

            //JFrame buffers start at the window's top-left corner (under the title bar) - shift into the content area
            g.translate(in.left, in.top);
            drawFrame(g, renderableSprites, camera, viewW, viewH, basePxPerGameUnit, clearColor);
            drawUserInterface(g);
            g.dispose();

            synchronized (swapLock) {
                BufferedImage temp = frontBuffer;
                frontBuffer = backBuffer;
                backBuffer = temp;
            }

            repaint();

        } catch (RuntimeException e) {
            System.out.println("Rendering error!!!" + e.getMessage());
        }
    }


    static void drawFrame(Graphics2D g, ArrayList<Sprite> sprites, Transform camera,
                          int viewW, int viewH, double pxPerGameUnit, Color clearColor) {
        //clear the previous frame, otherwise moving/rotating sprites smear
        g.setColor(clearColor);
        g.fillRect(0, 0, viewW, viewH);

        //smooth edges when images are scaled/rotated
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        //lowest zIndex drawn first (background), highest last (on top)
        sprites.sort(Comparator.comparingInt(Sprite::getZindex));


        AffineTransform base = g.getTransform();
        for (Sprite sprite : sprites) {
            drawSprite(g, sprite, camera, viewW, viewH, pxPerGameUnit*camera.position.z);//camera's Z position is the zoom
            g.setTransform(base); //undo this sprite's translate/rotate/scale before the next one
        }
    }

    //Draws a single sprite centered on its transform position, rotated by its orientation, scaled to its size
    static void drawSprite(Graphics2D g, Sprite sprite, Transform camera, int viewW, int viewH, double pxPerGameUnit) {
        Image img = sprite.getImage();
        if (img == null) return;
        int imgW = img.getWidth(null);
        int imgH = img.getHeight(null);
        if (imgW <= 0 || imgH <= 0) return;

        Transform t = sprite.getTransformPos();

        //size in game units -> size in pixels
        double drawW = t.size.x * pxPerGameUnit;
        double drawH = t.size.y * pxPerGameUnit;

        //1. move the origin to the sprite's centre on screen
        g.translate(projectX(camera, t, viewW, pxPerGameUnit), projectY(camera, t, viewH, pxPerGameUnit));
        //2. rotate around that centre.
        //   Game space is y-up with counter-clockwise-positive degrees (see Transform.up()),
        //   screen space is y-down where Graphics2D.rotate(+) turns clockwise, so the angle is negated.
        g.rotate(-Math.toRadians(t.orientation + sprite.getRotationOffset()));
        //3. scale image pixels to the object's size in game units
        g.scale(drawW / imgW, drawH / imgH);
        //4. draw with the image's centre on the origin (not its top-left corner)
        g.drawImage(img, -imgW / 2, -imgH / 2, null);
    }

    //calculates where obj is drawn on screen based off of relative position to the camera and adjusted to game scale via game units
    //the camera sits in the middle of the screen; game y goes up, screen y goes down
    public static double projectX(Transform camera, Transform obj, int viewW, double pxPerGameUnit){
        double camX = (camera == null) ? 0 : camera.position.x;
        return viewW / 2.0 + (obj.position.x - camX) * pxPerGameUnit;
    }
    public static double projectY(Transform camera, Transform obj, int viewH, double pxPerGameUnit){
        double camY = (camera == null) ? 0 : camera.position.y;
        return viewH / 2.0 - (obj.position.y - camY) * pxPerGameUnit;
    }

    private void initUserInterface(){
        healthBar = new JProgressBar(SwingConstants.HORIZONTAL,0,100);
        healthBar.setValue(healthBar.getMaximum());
        healthBar.setString("Health: " + healthBar.getValue());
        healthBar.setBounds(10,10,100,20);
        healthBar.setStringPainted(true);
        healthBar.setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));
        healthBar.setBackground(new Color(255, 251, 118));
        add(healthBar);

        score = new JLabel();
        score.setText("0");
        score.setBounds(10,40,100,20);
        score.setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));
        add(score);

        try{
            speedDial = ImageIO.read(new File( "images/SpeedDial.png"));
            finger = ImageIO.read(new File("images/Finger.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        retry = new JButton("Play Again?");
        retry.setVisible(false);
        retry.setEnabled(false);
        retry.setLocation(getWidth() / 2 - 100, getHeight() / 2 - 15);
        retry.setSize(200, 30);
        retry.addActionListener(e -> {
            Main.renderer.setGameState(Renderer.GameState.PLAYING);
        });
        add(retry);

        exit = new JButton("Exit to Main");
        exit.setVisible(false);
        exit.setEnabled(false);
        exit.setLocation(getWidth() / 2 - 100, getHeight() / 2 + 40);
        exit.setSize(200, 30);
        exit.addActionListener(e -> {
            Main.renderer.setGameState(Renderer.GameState.MAINMENU);
        });
        add(exit);

    }

    private void updateUserInterface(){

        //update finger math
        fingerX = getWidth()-speedDial.getWidth()-10  + (speedDial.getWidth()/2)  + 60;
        fingerY = getHeight()-speedDial.getHeight()-10  + (speedDial.getHeight()/2) + 30;
        double speed = Main.gameManager.player.rigidBody.getMagnitude();
        //we will find the ratio 0-1 and that is where our finger will point
        double ratio = speed/100;
        ratio = Math.clamp(ratio,0,1);
        fingerAngle = Math.toRadians(-80 + 110 * ratio+15);
        //                    -negative start degress + end degrees * ratio(how far in speed) + any offset

        //updateHealth
        healthBar.setValue((int)Main.gameManager.player.health);


    }
    private void drawUserInterface(Graphics2D g){
        healthBar.setVisible(true);
        healthBar.setString("Health: " + healthBar.getValue() );
        score.setVisible(true);
        score.setText("Score: " + String.valueOf((int)(Main.gameManager.player.transform.position.y)));
        g.setColor(new Color(255, 251, 118,50));
        g.fillOval(getWidth()-speedDial.getWidth()-20,getHeight()-speedDial.getHeight()-40,speedDial.getWidth()*2,speedDial.getHeight()*2);
        g.drawImage(speedDial,null,(getWidth()-speedDial.getWidth()-15),getHeight()-speedDial.getHeight()-30);

        g.translate(fingerX,fingerY);
        g.rotate(fingerAngle);
        g.scale(0.2,0.2);
        g.drawImage(finger,-400,-420,null);

        if ( !Main.gameManager.player.isAlive) {
            retry.setVisible(true);
            retry.setEnabled(true);
            retry.repaint();

            exit.setEnabled(true);
            exit.setVisible(true);
            exit.repaint();
        } else {
            retry.setVisible(false);
            retry.setEnabled(false);

            exit.setEnabled(false);
            exit.setVisible(false);
        }
    }
}
