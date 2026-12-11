/*
package backend.JunitTests;
import backend.Player;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void wPressedShouldHaveAccelInputBe1(){
        var player = new Player();
        player.accelerate(true);
        player.testingUpdate();
        assert player.accelerationInput == 1;
    }

    @Test
    void sPressedShouldHaveAccelInputBeNegative1(){
        var player = new Player();
        player.brake(true);
        player.testingUpdate();
        assert player.accelerationInput == -1;
    }

    @Test
    void nothingPressedShouldHaveAccelInputBe0(){
        var player = new Player();
        player.testingUpdate();
        assert player.accelerationInput == 0;
    }

    @Test
    void aPressedShouldHaveSteeringInputBeNegative1(){
        var player = new Player();
        player.turningLeft(true);
        player.testingUpdate();
        assert player.steeringInput == -1;
    }

    @Test
    void dPressedShouldHaveSteeringInputBe1(){
        var player = new Player();
        player.turningRight(true);
        player.testingUpdate();
        assert player.steeringInput == 1;
    }
}
 */