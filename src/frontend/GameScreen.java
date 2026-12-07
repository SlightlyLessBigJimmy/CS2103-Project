package frontend;

import backend.Transform;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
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
    }

    @Override
    public void display() {
        setVisible(true);
    }

    @Override
    public void dismiss() {
        setVisible(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        synchronized (swapLock) {
            if (frontBuffer != null) {
                g.drawImage(frontBuffer, 0,0,null);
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
}
