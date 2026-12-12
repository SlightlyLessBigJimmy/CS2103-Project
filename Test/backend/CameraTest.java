package backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CameraTest {
    @Test
    void carYAtSpecificValueShouldHaveCameraBeAtCertainValue(){
        Car car = Methods.instantiate(new Car());
        var cam = Methods.instantiate(new Camera(car));
        car.getTransform().position = new Vector3(
                car.getTransform().position.x,
                2000,
                0
        );
        cam.lateUpdate();
        assert cam.getTransform().position.y == 2010;
    }


}