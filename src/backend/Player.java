package backend;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Player extends Car implements KeyListener, GlobalUpdate {
    private boolean upHeld = false;
    private boolean downHeld = false;
    private boolean rightHeld = false;
    private boolean leftHeld = false;
    //TODO: get the key pressed connected to the panel listeners

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        upHeld = e.getKeyCode() == KeyEvent.VK_W;
        downHeld = e.getKeyCode() == KeyEvent.VK_S;
        leftHeld = e.getKeyCode() == KeyEvent.VK_A;
        rightHeld = e.getKeyCode() == KeyEvent.VK_D;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) {
            if(upHeld)
                upHeld = false;
        }
        if (e.getKeyCode() == KeyEvent.VK_S) {
            if(downHeld)
                downHeld = false;
        }
        if (e.getKeyCode() == KeyEvent.VK_A) {
            if(leftHeld)
                leftHeld = false;
        }
        if (e.getKeyCode() == KeyEvent.VK_D) {
            if(rightHeld)
                rightHeld = false;
        }
    }

    public void update() {
        super.update();
        int steering;
        int acceleration;
        if(upHeld){
            acceleration = 1;
        }
        else if(downHeld)
            acceleration = -1;
        else{
            acceleration = 0;
        }
        if(leftHeld)
            steering = -1;
        else if(rightHeld)
            steering = 1;
        else{
            steering = 0;
        }

        updateInputs(acceleration, steering);
    }
}

