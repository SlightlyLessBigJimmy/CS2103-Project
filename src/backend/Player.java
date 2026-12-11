package backend;

import Main.Main;
import frontend.InputListener;
import frontend.Renderer;
import frontend.SoundManager;

public class Player extends Car implements InputListener {
    public boolean isAlive = true;
    private boolean wPressed = false;
    private boolean sPressed = false;
    private boolean dPressed = false;
    private boolean aPressed = false;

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
            super.update();
        }
    }

    //exclusively meant for PlayerTest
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

    public Boolean isAccelerating(){
        return wPressed;
    }

}

