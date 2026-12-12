package backend;

/**
 * A class which is updated every frame to hold the change in time since the last frame, which helps normalize physics across devices.
 */
public class Timing{

    private static long lastFrameTime = System.nanoTime();

    private static float deltaTime = 1f; // change in time between rendered frames, in seconds

    /**
     * Get the change in time since the last frame.
     * @return change in time since the last frame.
     */
    public static float deltaTime() {return deltaTime;}

    /**
     * Main calls this method every time a frame is finished. DO NOT CALL THIS METHOD.
     */
    public static void updateTime(){
        long now = System.nanoTime();
        deltaTime = Math.min((float) ((now-lastFrameTime) / 1000000000f), 1f/30f);
        lastFrameTime = now;
    }

    /**
     * Sets a static framerate for the game.
     * @param frameRate the expected framerate.
     */
    public static void updateTime(int frameRate) {
        deltaTime = (float) (1.0 / frameRate);
    }
}