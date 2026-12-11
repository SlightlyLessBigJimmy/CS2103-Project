package backend;

import Main.Main;
import backend.WorldGenManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NPCTest {
    void setUp(){
        Main.gameManager = new GameManager();
    }
    @Test
    void onLeftFindClosestLaneShouldBeLeftmostLane(){
        Main.gameManager = new GameManager();
        Main.gameManager.worldGenManager = new WorldGenManager();
    }
}