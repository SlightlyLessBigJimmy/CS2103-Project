package backend;
import Main.Main;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Vector;

public class Methods {//this name is really stupid but idk what to call this
    //this class is just a spot to put all our math functions that might be needed anywhere and don't fit in one class.

    public static double lerp(double start, double end, double t){
        return start + (end - start) * t;
    }

    /**
     * Enables every-frame updates for any object that extends GlobalUpdate. Typically, this includes GameObjects.
     * @param object the object to enable updates for.
     * @return the object.
     */
    public static <T extends GlobalUpdate> T instantiate (T object){
        Main.addToUpdateListeners(object);
        return object;
    }

    /**
     * creates an array of vertices in a square shape for a hitbox
     * @return an arraylist of the vertices making up the square
     */
    public static ArrayList<Vector3> squareHitbox(){
        return new ArrayList<>(List.of(
                new Vector3(-0.5,-0.5,0),
                new Vector3(-0.5,0.5, 0),
                new Vector3(0.5,0.5, 0),
                new Vector3(0.5,-0.5,0)
        ));
    }

    /**
     * creates an array of vertices in a square shape for a hitbox
     * @return an arraylist of the vertices making up the square
     * @param scale the scale of the hitbox relative to the object it will be on
     */
    public static ArrayList<Vector3> squareHitbox(double scale){
        return new ArrayList<>(List.of(
                new Vector3(-0.5 * scale,-0.5 * scale,0),
                new Vector3(-0.5 * scale,0.5 * scale, 0),
                new Vector3(0.5 * scale,0.5 * scale, 0),
                new Vector3(0.5 * scale,-0.5 * scale,0)
        ));
    }

    public static final Random random = new Random();
}
