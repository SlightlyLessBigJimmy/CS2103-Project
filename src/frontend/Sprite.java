package frontend;

import backend.GameObject;
import backend.GlobalUpdate;
import backend.Transform;
import backend.Vector3;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.io.File;
import java.io.IOException;
import java.nio.Buffer;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class Sprite {
    private final GameObject parentObj; // points to the sprites GameObject
    private BufferedImage sprite; //might be good to hold a list of images as one sprite and just render them in order for shadows
    private int zIndex = 1; //higher draws on top
    private double rotationOffset = 0; //degrees; use if the image art does not face "up" (+y) at orientation 0

    //Every image is decoded from disk once and then copied to every sprite that uses it.
    //Before this, each sprite (every road segment, bush, pothole...) decoded its own copy, and setImage() re-read the file every call.
    //Images are modified after loading, so sharing them is not safe. Failed loads are cached as null so they aren't retried every call.
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();


    public Sprite(String imgFileName, GameObject parentObj) throws IOException {
        this(imgFileName, parentObj, 1, 0);
    }

    /**
     * Constructor for Sprite
     * @param imgFileName the source file of this sprite's image
     * @param parentObj the GameObject this sprite belongs to
     * @param zIndex the layer this sprite should be drawn on
     * @param rotationOffset the difference between the default orientation of the sprite and the orientation of the image
     * @throws IOException if the image file cannot be loaded
     */
    public Sprite(String imgFileName, GameObject parentObj, int zIndex, double rotationOffset) {
        this.parentObj = parentObj;
        this.zIndex = zIndex;
        this.rotationOffset = rotationOffset;
        setImage(imgFileName);
    }


    /**
     * Returns a real copy of the parent's transform. Changing this copy will not affect the parent's transform
     * (Transform's copy constructor currently copies position into size, so it is not used here.)
     * @return a copy of this sprite's parent's transform (position vector)
     */
    public Transform getTransformPos(){
        Transform src = parentObj.transform;
        return new Transform(
                new Vector3(src.position.x, src.position.y, src.position.z),
                new Vector3(src.size.x, src.size.y, src.size.z),
                src.orientation);
    }

    /**
     * @return the image file associated with this sprite
     */
    public Image getImage() {
        return sprite;
    }


    /**
     * sets the image of the sprite from a filepath
     * @param imgFileName the path to the PNG image
     */
    public void setImage(String imgFileName){
        this.sprite = (BufferedImage)loadImage(imgFileName);
    }


    private static synchronized Image loadImage(String imgFileName){
        if (IMAGE_CACHE.containsKey(imgFileName)) {
            BufferedImage oldImage = (BufferedImage) IMAGE_CACHE.get(imgFileName);
            ColorModel cm = oldImage.getColorModel();
            return new BufferedImage(cm, oldImage.copyData(null), cm.isAlphaPremultiplied(), null);
        }

        BufferedImage image = null;
        try{
            BufferedImage loaded = ImageIO.read(new File(imgFileName));
            if (loaded == null) System.err.println("Sprite: unsupported image format: " + imgFileName);
            else image = toCompatibleImage(loaded);
        }
        catch (IOException e){
            System.err.println("Sprite: could not load '" + imgFileName + "' (working dir: " + System.getProperty("user.dir") + ")");
        }
        IMAGE_CACHE.put(imgFileName, image);
        //make a copy of the image in the cache to give to the sprite
        assert image != null;
        ColorModel cm = image.getColorModel();
        return new BufferedImage(cm, image.copyData(null), cm.isAlphaPremultiplied(), null);
    }

    //ImageIO often returns image formats (e.g. 16-bit PNGs) that Java2D can only draw through slow software paths.
    //Converting once to the screen's native format makes every drawImage call afterwards much cheaper.
    private static BufferedImage toCompatibleImage(BufferedImage src){
        if (GraphicsEnvironment.isHeadless()) return src;
        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
        if (src.getColorModel().equals(gc.getColorModel(src.getTransparency()))) return src;

        BufferedImage converted = gc.createCompatibleImage(src.getWidth(), src.getHeight(), src.getTransparency());
        Graphics2D g = converted.createGraphics();
        try {
            g.drawImage(src, 0, 0, null);
        } finally {
            g.dispose();
        }
        return converted;
    }

    /**
     * @return the layer this sprite should be drawn on
     */
    public int getZindex() { return zIndex; }

    /**
     * sets the layer the sprite belongs to. 0 is bottom, 1 is where most sprites go
     * @param zIndex the layer this sprite should be drawn on
     */
    public void setZindex(int zIndex) { this.zIndex = zIndex; }

    /**
     * @return the difference between the default orientation of the sprite and the orientation of the image
     */
    public double getRotationOffset() { return rotationOffset; }

    /**
     * I guess this permanently rotates a sprite. We should probaly never use it.
     * @param degrees the new difference between the default orientation of the sprite and the orientation of the image
     */
    public void setRotationOffset(double degrees) { this.rotationOffset = degrees; }

}