package backend;

public class Timing{

    private static long lastFrameTime = System.nanoTime();

    private static float deltaTime; // change in time between rendered frames, in seconds

    /**
     * Get the change in time since the last frame.
     * @return change in time since the last frame.
     */
    public static float deltaTime() {return Math.min(deltaTime, 1f/30f);}

    /**
     * Main calls this method every time a frame is finished. DO NOT CALL THIS METHOD.
     */
    public static void updateTime(){
        long now = System.nanoTime();
        deltaTime = (float) ((now-lastFrameTime) / 1000000000);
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
