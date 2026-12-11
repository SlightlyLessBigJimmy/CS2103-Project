package backend;

import backend.Player;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void wPressedShouldHaveAccelInputBe1(){
        var player = new Player();
        player.onAction("w", true);
        player.testingUpdate();
        assert player.accelerationInput == 1;
    }

    @Test
    void sPressedShouldHaveAccelInputBeNegative1(){
        var player = new Player();
        player.onAction("s", true);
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
        player.onAction("a", true);
        player.testingUpdate();
        assert player.steeringInput == -1;
    }

    @Test
    void dPressedShouldHaveSteeringInputBe1(){
        var player = new Player();
        player.onAction("d", true);
        player.testingUpdate();
        assert player.steeringInput == 1;
    }
}
