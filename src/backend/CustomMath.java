package backend;
import Main.Main;

/**
 * A class built to extend upon the capabilities of the Math class to prevent repetition of frequently used math.
 */
public class CustomMath {//this name is really stupid but idk what to call this
    /**
     * Linear interpolation between two values.
     *
     * @param start the start of the linear estimation, used as t = 0
     * @param end the end of the line segment, used as t = 1
     * @param t the value between the start and end at a constant rate of change at the specified point
     * @return the value of the linear interpolation at time t in the range [0,1].
     */
    public static double lerp(double start, double end, double t){
        return start + (end - start) * t;
    }

    /**
     * Initialize an object which must receive updates every frame.
     * @param object The object to instantiate
     * @return The input object as confirmation.
     */
    public static GlobalUpdate instantiate(GlobalUpdate object){
        Main.addToUpdateListeners(object);
        return object;
        //TODO: Consider moving this to the Methods.java class?
    }
}
