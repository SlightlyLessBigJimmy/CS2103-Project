package backend;

public class Camera extends GameObject{
    private final GameObject target;
    private final Vector3 offset = new Vector3(0,10,0);
    public Camera(GameObject target){
        this.target = target;
    }

    public void lateUpdate(){
        this.transform.position = target.transform.position.add(offset);
    }
}
