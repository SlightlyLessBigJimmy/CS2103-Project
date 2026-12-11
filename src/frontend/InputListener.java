package frontend;

/**
 * Interface for objects that would be affected by player inputs. Each InputListener is put in a
 * list and sent strings representing what actions the player inputted every frame. This way, the
 * InputListeners never see what keys the player pressed, only what actions are represented by
 * those keys.
 */
public interface InputListener {
    /**
     * Tells the object that the player has made a relevant input
     * @param action a String representing the action the corresponds to the key the player pressed
     *               or released, such as "honk" or "drive."
     * @param pressed boolean whether the action was a keyPressed or keyReleased event
     */
    void onAction(String action, boolean pressed);
}