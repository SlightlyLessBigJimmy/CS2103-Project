package backend;

import backend.GameManager;
import backend.Methods;
import backend.Vector3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameManagerTest {

    @Test
    void playerShouldStartAtSpecificPoint(){
        var gameManager = Methods.instantiate(new GameManager());
        gameManager.start();
        assert gameManager.player.transform.position.distance(new Vector3(0,170,0))<0.1;
    }

    @Test
    void playerShouldBeRightSize(){
        var gameManager = new GameManager();
        gameManager.start();
        Vector3 intendedSize = new Vector3(5, 9, 1);
        assert gameManager.player.transform.size.x == intendedSize.x && gameManager.player.transform.size.y == intendedSize.y && gameManager.player.transform.size.z == intendedSize.z;
    }
}