package backend;

import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class GameManagerTest {

    @Test
    void playerShouldStartAtSpecificPoint(){
        var gameManager = new GameManager();
        gameManager.start();
        assert gameManager.player.transform.position.distance(new Vector3(0,170,0))<0.1;
    }


}