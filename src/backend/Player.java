package backend;

import Main.Main;
import frontend.InputListener;
import frontend.Renderer;
import frontend.SoundManager;

/**
 * A class representing the player, adding the functionality of input-based movement to the car and camera.
 */
public class Player extends Car implements InputListener {
    private boolean isAlive = true;
    private boolean wPressed = false;
    private boolean sPressed = false;
    private boolean dPressed = false;
    private boolean aPressed = false;
    private int cameraSwitch = -1;

    /**
     * Handles user inputs
     * @param action a String representing the key the player pressed or released, such as "w" or "s."
     * @param pressed boolean whether the action was a keyPressed or keyReleased event
     */
    @Override
    public void onAction(String action, boolean pressed){
        switch (action){
            case "w" ->{
                wPressed = pressed;
            }
            case "s" ->{
                sPressed = pressed;
            }
            case "a" -> {
                aPressed = pressed;
            }
            case "d" ->{
                dPressed = pressed;
            }
            case "0" -> cameraSwitch = 0;
            case "1" -> cameraSwitch = 1;
            case "2" -> cameraSwitch = 2;
            case "3" -> cameraSwitch = 3;
            default -> {}//we don't care about this input
        }
    }

    /**
     * update is called once every frame
     */
    public void update() {
        if(isAlive){
            int steeringInput;
            int accelerationInput;
            if(wPressed){
                accelerationInput = 1;
            }
            else if(sPressed)
                accelerationInput = -1;
            else{
                accelerationInput = 0;
            }
            if(aPressed)
                steeringInput = -1;
            else if(dPressed)
                steeringInput = 1;
            else{
                steeringInput = 0;
            }
            updateInputs(accelerationInput, steeringInput);

            Main.camera.switchCameraPerspective(cameraSwitch);
            cameraSwitch = -1;
            super.update();
        }
    }

    /**
     * Get whether the player is alive
     * @return whether the player is alive
     */
    public boolean isAlive() {
        return this.isAlive;
    }

    /**
     * Set whether the player is alive
     * @param alive whether the player should be alive
     */
    public void setAlive(boolean alive){
        isAlive = alive;
    }
    /**
     * Used exclusively to enable testing in PlayerTest.java
     */
    public void testingUpdate(){
        if(isAlive){
            int steeringInput;
            int accelerationInput;
            if(wPressed){
                accelerationInput = 1;
            }
            else if(sPressed)
                accelerationInput = -1;
            else{
                accelerationInput = 0;
            }
            if(aPressed)
                steeringInput = -1;
            else if(dPressed)
                steeringInput = 1;
            else{
                steeringInput = 0;
            }
            updateInputs(accelerationInput, steeringInput);
        }
    }


}

