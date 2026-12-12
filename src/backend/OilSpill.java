package backend;

import Main.Main;
import frontend.Sound;
import frontend.SoundManager;
import frontend.Sprite;

/**
 * a prop that will apply a "slippery" effect to any car that touches it, with a debounce to avoid playing sound effects multiple times
 */
public class OilSpill extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.polygonHitbox(0.7, 6), this, false, true);
    boolean debounce = false;
    double debounceTimer = 0;

    /**
     * creates a new oil spill with a randomized size and orientation
     */
    public OilSpill(){
        this.sprite = new Sprite("images/OilSpill.png", this, 10, 0);
        double scale = Methods.random.nextDouble(15,20);
        this.getTransform().size = new Vector3(scale,scale,1);
        this.getTransform().orientation = Methods.random.nextDouble(0,360);
        Hitbox.addTriggerListener(this);
        debounce = false;

    }


    /**
     * update is called once every frame
     */
    public void update(){
        if (debounceTimer > 0){
            debounceTimer -= Timing.deltaTime();
        }
        else{
            debounce = false;
        }
    }

    /**
     * detects when an object touches the prop, and applies the slippery effect if it's a car.
     * if it's a player, play the sound as well and start the debounce timer to avoid multiple sounds playing from one touch.
     * @param e collision data
     */
    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();

        if (parent == this) {
            if (other instanceof Car) {
                ((Car) other).setTemporaryDriftFactor(9, 4);

                if (other instanceof Player){
                    if(!debounce){
                        debounce = true;
                        debounceTimer = 2;
                        Main.soundManager.play(SoundManager.SoundEffect.SQUISH);
                    }
                }

            }
        }
    }

}
