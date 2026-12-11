package backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CameraTest {
    @Test
    void carYAtSpecificValueShouldHaveCameraBeAtCertainValue(){
        Car car = Methods.instantiate(new Car());
        var cam = Methods.instantiate(new Camera(car));
        car.transform.position.y = 2000;
        cam.lateUpdate();
        assert cam.transform.position.y == 2010;
    }


}