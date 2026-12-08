package frontend;

import backend.GameObject;
import backend.Transform;
import backend.Vector3;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Swing component specifically for rendering a list of GameObjects based on their 3D transforms.
 * It handles Z-sorting (with random tie-breaking) and coordinate projection from game units to screen pixels.
 */
public class GameObjectRenderer extends JPanel {
    private List<GameObject> gameObjects;
    private Transform camera;
    private double pxPerGameUnit = 40.0;
    private int viewW, viewH;

    public GameObjectRenderer(List<GameObject> gameObjects, Transform camera) {
        this.gameObjects = gameObjects;
        this.camera = camera;
        this.setBackground(Color.BLACK);
    }

    /**
     * Updates the list of objects to render.
     */
    public void setGameObjects(List<GameObject> gameObjects) {
        this.gameObjects = gameObjects;
    }

    /**
     * Updates the camera transform.
     */
    public void setCamera(Transform camera) {
        this.camera = camera;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (gameObjects == null || gameObjects.isEmpty()) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        viewW = getWidth();
        viewH = getHeight();

        // 1. Prepare list for rendering: Copy and shuffle to handle random tie-breaking safely.
        // Shuffling first ensures that when we perform a stable sort by Z, 
        // objects with the same Z maintain a randomized relative order from the shuffle.
        List<GameObject> renderList = new ArrayList<>(gameObjects);
        Collections.shuffle(renderList);
        
        // 2. Sort by Z position (Stable sort preserves the random order for equal Z)
        renderList.sort((a, b) -> Double.compare(a.transform.position.z, b.transform.position.z));

        // 3. Render each object
        for (GameObject obj : renderList) {
            drawObject(g2d, obj);
        }
    }

    private void drawObject(Graphics2D g2d, GameObject obj) {
        Transform t = obj.transform;
        
        // Calculate screen position based on camera projection
        double camX = (camera == null) ? 0 : camera.position.x;
        double camY = (camera == null) ? 0 : camera.position.y;
        
        // Screen X: Center of view + relative X offset * scale
        double screenX = viewW / 2.0 + (t.position.x - camX) * pxPerGameUnit;
        // Screen Y: Center of view - relative Y offset * scale (Y is up in game, down in Swing)
        double screenY = viewH / 2.0 - (t.position.y - camY) * pxPerGameUnit;

        AffineTransform oldTransform = g2d.getTransform();

        // Apply transformations
        g2d.translate(screenX, screenY);
        // Swing rotates clockwise for positive angles, while game space is typically counter-clockwise.
        // We negate the orientation to match standard mathematical/game expectations.
        g2d.rotate(-Math.toRadians(t.orientation));
        
        double drawW = t.size.x * pxPerGameUnit;
        double drawH = t.size.y * pxPerGameUnit;
        // Scaling is secondary, but we'll implement it to show the objects correctly sized in game units.
        g2d.scale(drawW, drawH);

        // Draw a placeholder: A simple unit square centered at the origin using Path2D for precision
        Path2D rect = new Path2D.Double();
        rect.moveTo(-0.5, -0.5);
        rect.lineTo(0.5, -0.5);
        rect.lineTo(0.5, 0.5);
        rect.lineTo(-0.5, 0.5);
        rect.closePath();

        g2d.setColor(Color.CYAN);
        g2d.fill(rect);
        
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke((float)(1.0 / drawW))); // Keep border visible regardless of scale
        g2d.draw(rect);

        g2d.setTransform(oldTransform);
    }
}
