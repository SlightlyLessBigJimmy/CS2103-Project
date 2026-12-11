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

    /**
     * makes a list of vertices for a hitbox of any regular polygon
     * @param scale the size of the hitbox relative to its parent object after giving it these vertices
     * @param vertices the number of vertices that should be in the polygon
     * @return a list of all the vertices positions to be used in the Hitbox constructor
     */
    public static ArrayList<Vector3> polygonHitbox(double scale, int vertices){
        if (vertices < 3) {
            throw new IllegalArgumentException("must have at least 3 vertices");
        }

        ArrayList<Vector3> result = new ArrayList<>(vertices);
        double radius = 0.5 * scale;
        double step = 2 * Math.PI / vertices;
        double offset = Math.PI / 4;

        for (int i = 0; i < vertices; i++) {
            double angle = offset + i * step;
            result.add(new Vector3(radius * Math.cos(angle), radius * Math.sin(angle), 0));
        }
        return result;
    }

    /**
     * makes a vector with a length of 1 pointing in a random direction
     * @return the made vector
     */
    public static Vector3 randomDirection() {
        double angle = Math.random() * 2 * Math.PI;
        return new Vector3(Math.cos(angle), Math.sin(angle), 0);
    }

    /**
     * a publicly accessible Random class so that we don't need to make more.
     */
    public static final Random random = new Random();
}
