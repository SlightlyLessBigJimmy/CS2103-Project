package backend;

import Main.Main;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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


}