package backend;

import Main.Main;
import frontend.Sound;
import frontend.SoundManager;
import frontend.Sprite;

public class OilSpill extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.polygonHitbox(0.7, 6), this, false, true);
    boolean debounce;
    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.7), this, false, true);

    public OilSpill(){
        this.sprite = new Sprite("images/OilSpill.png", this, 10, 0);
        double scale = Methods.random.nextDouble(15,20);
        this.transform.size = new Vector3(scale,scale,1);
        this.transform.orientation = Methods.random.nextDouble(0,360);
        Hitbox.addTriggerListener(this);
        debounce = false;

    }

    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        GameObject other = e.other.getParentObject();


        if (parent == this) {
            if (other instanceof Car) {
                ((Car) other).setTemporaryDriftFactor(9, 4);

                if(!debounce){
                    debounce= true;
                    Main.soundManager.play(SoundManager.SoundEffect.SQUISH);
                    debounce= false;
                }
            }
        }
    }

}
