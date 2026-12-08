package backend;

import frontend.Sprite;

public class Bush extends GameObject implements TriggerListener {

    public Hitbox hitbox = new Hitbox(Methods.squareHitbox(0.5), this, false, true);

    public Bush(){
        this.sprite = new Sprite("images/bush.png", this, 10, 0);
        this.transform.size = new Vector3(10,10,1);
        Hitbox.addTriggerListener(this);
    }

    @Override
    public void triggered(TriggerEvent e){
        GameObject parent = e.source.getParentObject();
        if (e.other.getParentObject() instanceof Car && parent instanceof Bush){
            parent.sprite.setImage("images/Bush_Flattened.png");
        }
    }

}
