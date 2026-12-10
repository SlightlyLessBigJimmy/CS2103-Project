package backend;

import Main.Main;
import frontend.Sound;
import frontend.SoundManager;
import frontend.Sprite;

public class OilSpill extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.polygonHitbox(0.7, 6), this, false, true);
    boolean debounce = false;
    double debounceTimer = 0;

    public OilSpill(){
        this.sprite = new Sprite("images/OilSpill.png", this, 10, 0);
        double scale = Methods.random.nextDouble(15,20);
        this.transform.size = new Vector3(scale,scale,1);
        this.transform.orientation = Methods.random.nextDouble(0,360);
        Hitbox.addTriggerListener(this);
        debounce = false;

    }

    @Override
    public void update(){
        if (debounceTimer > 0){
            debounceTimer -= Timing.deltaTime();
        }
        else{
            debounce = false;
        }
    }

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
