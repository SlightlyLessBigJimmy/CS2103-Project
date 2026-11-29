package backend;
import Main.Main;

public class Methods {//this name is really stupid but idk what to call this
    //this class is just a spot to put all our math functions that might be needed anywhere and dont fit in one class.

    public static double lerp(double start, double end, double t){
        return start + (end - start) * t;
    }

    public static <T extends GlobalUpdate> T instantiate(T object){
        Main.addToUpdateListeners(object);
        return object;
    }
}
