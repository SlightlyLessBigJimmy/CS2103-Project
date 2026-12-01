package backend;

public class Camera extends GameObject{
    public GameObject target;

    public Camera(GameObject target){
        this.target = target;
    }

    public void update(){
        this.transform.position = target.transform.position.copy();
    }
}
