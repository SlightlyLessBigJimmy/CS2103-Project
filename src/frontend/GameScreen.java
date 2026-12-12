package frontend;

import Main.Main;
import backend.ComponentReference;
import backend.RigidBody;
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

/**
 * Custom JPanel that handles the rendering of the gameplay.
 */
public class GameScreen extends Screen implements InputListener {
    private Color backgroundColor = new Color(48, 95, 12);
    private double basePxPerGameUnit;//informs how big GameObjects appear on the screen
    private static final double GAME_UNITS_TALL = 40; //arbitrary number of game units from bottom to top of the screen
    private BufferedImage frontBuffer;
    private BufferedImage backBuffer;
    //apparently it's best practice to have a dedicated object for synchronization purposes
    private final Object swapLock = new Object();

    //GUI elements
    private JLabel score;
    private JProgressBar healthBar;
    private BufferedImage speedDial;
    private BufferedImage finger;
    private int fingerX,fingerY;
    private double fingerAngle; // radians
    private JButton retry;
    private JButton exit;

    /**
     * Constructor for GameScreen
     * @param frame the JFrame this object will be displayed inside of
     */
    public GameScreen(JFrame frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);
        setVisible(false);
        setIgnoreRepaint(false);//this object should only repaint itself when the program tells it too so it doesn't repaint while halfway done flipping the back buffer to the front buffer
        backBuffer = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_4BYTE_ABGR);
        frontBuffer = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_4BYTE_ABGR);
        basePxPerGameUnit = (double) this.getHeight() / GAME_UNITS_TALL;
        initUserInterface();
    }

    /**
     * makes this component visible. It's only here because of the interface; this Screen doesn't need it
     */
    @Override
    public void display() {
        setVisible(true);
    }

    /**
     * makes this component invisible. It's only here because of the interface; this Screen doesn't need it
     */
    @Override
    public void dismiss() {
        setVisible(false);
    }

    /**
     * Overloads the default paintComponent method to implement synchronized manual double buffering
     * @param g the <code>Graphics</code> object to protect
     */
    @Override
    protected void paintComponent(Graphics g) {
        synchronized (swapLock) {
            if (frontBuffer != null) {
                g.drawImage(frontBuffer, 0,0,null);
                updateUserInterface();
            }
        }

    }

    /**
     * Renders one frame of gameplay
     * @param renderableSprites a list of every Sprite that could appear on screen
     * @param camera a vector that informs what region of game space will appear on screen
     */
    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        //should handle window resizing? unfortunately the rest of the rendering process doesn't resize at the moment
        if(getWidth() > 0 && getHeight() > 0 && backBuffer.getWidth() != getWidth() || backBuffer.getHeight() != getHeight()) {
            basePxPerGameUnit = (double) this.getHeight() / GAME_UNITS_TALL;//if the window resizes this should change
            backBuffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_4BYTE_ABGR);
        }

        Graphics2D g = backBuffer.createGraphics();
        try {
            Insets in = getInsets();
            int viewW = getWidth() - in.left - in.right;
            int viewH = getHeight() - in.top - in.bottom;

            //JFrame buffers start at the window's top-left corner (under the title bar) - shift into the content area
            g.translate(in.left, in.top);
            //draw all the sprites
            drawFrame(g, renderableSprites, camera, viewW, viewH, basePxPerGameUnit, backgroundColor);
            //draw the GUI
            drawUserInterface(g);
            //release the memory space for the graphics - backBuffer still remembers them but we don't need the variable g anymore
            g.dispose();

            //sychronized with the paintComponent method so this object can't be repainted mid-flip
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

    /**
     * Draws just the gameplay of a single frame (not the GUI)
     * @param g the graphics object to draw the frame on
     * @param sprites a list of all the sprites that might appear on screen
     * @param camera a vector that informs what region of game space will appear on screen
     * @param viewW the width in pixels of the area that's visible to the player
     * @param viewH the height in pixels of the area that's visible to the player
     * @param pxPerGameUnit the ratio of on-screen pixels to backend game units
     * @param backgroundColor the color of the background
     */
    private static void drawFrame(Graphics2D g, ArrayList<Sprite> sprites, Transform camera,
                          int viewW, int viewH, double pxPerGameUnit, Color backgroundColor) {
        //clear the previous frame, otherwise moving/rotating sprites smear
        g.setColor(backgroundColor);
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

    /**
     * Draws a single Sprite centered on its transform position, rotated by its orientation,
     * scaled to its size
     * @param g the graphics object to draw the Sprite on
     * @param sprite the Sprite to draw, which has a position, orientation, and size
     * @param camera a vector that informs what region of game space will appear on screen
     * @param viewW the width in pixels of the area that's visible to the player
     * @param viewH the height in pixels of the area that's visible to the player
     * @param pxPerGameUnit the ratio of on-screen pixels to backend game units
     */
    private static void drawSprite(Graphics2D g, Sprite sprite, Transform camera, int viewW, int viewH, double pxPerGameUnit) {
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

    //

    /**
     * calculates where on the X axis the object with transform t is drawn on screen based off of
     * relative position to the camera and adjusted to game scale via game units. The camera sits
     * in the middle of the screen; game y goes up, screen y goes down
     * @param camera a vector that informs what region of game space will appear on screen
     * @param t the vector Transfom of an object
     * @param viewW the width in pixels of the area that's visible to the player
     * @param pxPerGameUnit the ratio of on-screen pixels to backend game units
     * @return the X value of where the object with Transform t should be drawn
     */
    private static double projectX(Transform camera, Transform t, int viewW, double pxPerGameUnit){
        double camX = (camera == null) ? 0 : camera.position.x;
        return viewW / 2.0 + (t.position.x - camX) * pxPerGameUnit;
    }

    /**
     * calculates where on the Y axis the object with transform t is drawn on screen based off of
     * relative position to the camera and adjusted to game scale via game units. The camera sits
     * in the middle of the screen; game y goes up, screen y goes down
     * @param camera a vector that informs what region of game space will appear on screen
     * @param t the vector Transfom of an object
     * @param viewH the Height in pixels of the area that's visible to the player
     * @param pxPerGameUnit the ratio of on-screen pixels to backend game units
     * @return the Y value of where the object with Transform t should be drawn
     */
    private static double projectY(Transform camera, Transform t, int viewH, double pxPerGameUnit){
        double camY = (camera == null) ? 0 : camera.position.y;
        return viewH / 2.0 - (t.position.y - camY) * pxPerGameUnit;
    }

    /**
     * Initializes the GUI elements.
     */
    private void initUserInterface() {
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
            Main.startGame();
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

    /**
     * Updates the UserInterface to reflect the player's speed and score.
     */
    private void updateUserInterface(){

        //update finger math
        fingerX = getWidth()-speedDial.getWidth()-10  + (speedDial.getWidth()/2)  + 60;
        fingerY = getHeight()-speedDial.getHeight()-10  + (speedDial.getHeight()/2) + 30;
        double speed = ((RigidBody) Main.gameManager.getPlayer().getComponent(ComponentReference.RIGIDBODY)).getSpeed();
        //we will find the ratio 0-1 and that is where our finger will point
        double ratio = speed/100;
        ratio = Math.clamp(ratio,0,1);
        fingerAngle = Math.toRadians(-80 + 110 * ratio+15);
        //                    -negative start degress + end degrees * ratio(how far in speed) + any offset

        //updateHealth
        healthBar.setValue((int)Main.gameManager.getPlayer().getHealth());


    }

    /**
     * draws all the GUI that's visible while the game is running
     * @param g the graphics object to draw on.
     */
    private void drawUserInterface(Graphics2D g){
        healthBar.setVisible(true);
        healthBar.setString("Health: " + healthBar.getValue() );
        score.setVisible(true);
        score.setText("Score: " + String.valueOf((int)(Main.gameManager.getPlayer().getTransform().position.y)));
        g.setColor(new Color(255, 251, 118,50));
        g.fillOval(getWidth()-speedDial.getWidth()-20,getHeight()-speedDial.getHeight()-40,speedDial.getWidth()*2,speedDial.getHeight()*2);
        g.drawImage(speedDial,null,(getWidth()-speedDial.getWidth()-15),getHeight()-speedDial.getHeight()-30);

        g.translate(fingerX,fingerY);
        g.rotate(fingerAngle);
        g.scale(0.2,0.2);
        g.drawImage(finger,-400,-420,null);

        if ( !Main.gameManager.getPlayer().isAlive()) {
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


    @Override
    public void onAction(String action, boolean pressed) {
        if (action.equals("esc")) {
            if (pressed) {
                Main.renderer.setGameState(Renderer.GameState.PAUSED);
            }
        }
    }
}
