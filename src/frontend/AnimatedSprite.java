package frontend;

import backend.GameObject;
import backend.Transform;
import backend.Vector3;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class AnimatedSprite extends Sprite{
    private final GameObject parentObj; // points to the sprites GameObject
    private BufferedImage[] spriteFrames;
    private int currFrame = 0;
    private int maxFrames;
    private int framesSince= 0;
    private int frameDuration = 3; // how long each frame stays on the game gitframe for before getting next one
    private int zIndex = 3; //higher draws on top
    private double rotationOffset = 0; //degrees; use if the image art does not face "up" (+y) at orientation 0
    private boolean loops = false;
    private boolean finished = false;


    /**
     * Constructor for AniatedSprite
     * @param imgFileName the source file of this sprite's image
     * @param parentObj the GameObject this sprite belongs to
     * @param zIndex the layer this sprite should be drawn on
     * @param rotationOffset the difference between the default orientation of the sprite and the orientation of the image
     * @throws IOException if the image file cannot be loaded
     */
    public AnimatedSprite(String imgFileName, GameObject parentObj, int zIndex, double rotationOffset) throws IOException {
        super(imgFileName,parentObj,zIndex,rotationOffset);
        this.parentObj = parentObj;
        this.zIndex = zIndex;
        this.rotationOffset = rotationOffset;
        loadFramesFromGif(imgFileName);
    }
    public AnimatedSprite(String imgFileName, GameObject parentObj, int zIndex, double rotationOffset, int frameDuration) throws IOException {
        super(imgFileName,parentObj,zIndex,rotationOffset);
        this.parentObj = parentObj;
        this.zIndex = zIndex;
        this.rotationOffset = rotationOffset;
        this.frameDuration = frameDuration;
        loadFramesFromGif(imgFileName);
    }
    public AnimatedSprite(String imgFileName, GameObject parentObj, int zIndex, double rotationOffset, boolean loops) throws IOException {
        super(imgFileName,parentObj,zIndex,rotationOffset);
        this.parentObj = parentObj;
        this.zIndex = zIndex;
        this.rotationOffset = rotationOffset;
        this.loops = loops;
        loadFramesFromGif(imgFileName);
    }

    public AnimatedSprite(String imgFileName, GameObject parentObj, int zIndex, double rotationOffset, int frameDuration, boolean loops) throws IOException {
        super(imgFileName,parentObj,zIndex,rotationOffset);
        this.parentObj = parentObj;
        this.zIndex = zIndex;
        this.rotationOffset = rotationOffset;
        this.frameDuration = frameDuration;
        this.loops = loops;
        loadFramesFromGif(imgFileName);
    }

    public void destroy(){
        Main.Main.removeFromUpdateListeners(this.parentObj);
    }

    private void loadFramesFromGif(String filePath){
        try{
            ImageInputStream stream = ImageIO.createImageInputStream(new File(filePath));

            ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
            reader.setInput(stream);
            int size = reader.getNumImages(true);
            spriteFrames = new BufferedImage[size-1];
            maxFrames = size-1;
            for(int i = 0; i < maxFrames; i++){

                spriteFrames[i] = reader.read(i);
            }
            reader.dispose();
            stream.close();
        } catch (Exception e) {
            System.err.println("Couldnt load gif from " + filePath + " error: " + e.getMessage());
        }
    }


    /**
     * Returns a real copy of the parent's transform. Changing this copy will not affect the parent's transform
     * (Transform's copy constructor currently copies position into size, so it is not used here.)
     * @return a copy of this sprite's parent's transform (position vector)
     */
    public Transform getTransformPos(){
        Transform src = parentObj.getTransform();
        return new Transform(
                new Vector3(src.position.x, src.position.y, src.position.z),
                new Vector3(src.size.x, src.size.y, src.size.z),
                src.orientation);
    }

    /**
     * @return the image file associated with this sprite
     */
    @Override
    public Image getImage() {
        framesSince++;
        if(framesSince % frameDuration == 0){
            currFrame++;
        }
            if (currFrame >= maxFrames){
                if(loops){
                    currFrame = 0;
                    framesSince = 0;
                }else {
                    destroy();
                    return null;
                }
            }
        return spriteFrames[currFrame];
    }


    /**
     * sets the image of the sprite from a filepath
     * @param imgFileName the path to the PNG image
     */
    public void setImage(String imgFileName){
        loadFramesFromGif(imgFileName);
    }

    //Every image is decoded from disk once and then shared by every sprite that uses it.
    //Before this, each sprite (every road segment, bush, pothole...) decoded its own copy, and setImage() re-read the file every call.
    //Images are never modified after loading, so sharing them is safe. Failed loads are cached as null so they aren't retried every call.
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    private static synchronized Image loadImage(String imgFileName){
        if (IMAGE_CACHE.containsKey(imgFileName)) return IMAGE_CACHE.get(imgFileName);

        Image image = null;
        try{
            BufferedImage loaded = ImageIO.read(new File(imgFileName));
            if (loaded == null) System.err.println("Sprite: unsupported image format: " + imgFileName);
            else image = toCompatibleImage(loaded);
        }
        catch (IOException e){
            System.err.println("Sprite: could not load '" + imgFileName + "' (working dir: " + System.getProperty("user.dir") + ")");
        }
        IMAGE_CACHE.put(imgFileName, image);
        return image;
    }

    //ImageIO often returns image formats (e.g. 16-bit PNGs) that Java2D can only draw through slow software paths.
    //Converting once to the screen's native format makes every drawImage call afterwards much cheaper.
    private static Image toCompatibleImage(BufferedImage src){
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