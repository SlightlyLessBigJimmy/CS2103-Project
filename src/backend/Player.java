package backend;

public class Player extends Car implements GlobalUpdate {
    private boolean wPressed = false;
    private boolean sPressed = false;
    private boolean dPressed = false;
    private boolean aPressed = false;

    public void accelerate(boolean isPressed){
        wPressed = isPressed;
    }
    public void brake(boolean isPressed){
        sPressed = isPressed;
    }
    public void turningLeft(boolean isPressed){
        aPressed = isPressed;
    }
    public void turningRight(boolean isPressed){
        dPressed = isPressed;
    }

    @Override
    public void update() {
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
        super.update();//calls the update method for car

    }

    public Boolean isAccelerating(){
        return wPressed;
    }
}

