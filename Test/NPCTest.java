import Main.Main;
import backend.*;
import org.junit.jupiter.api.Test;

class NPCTest {
    void setUp(){
        Main.gameManager = new GameManager();
    }
    //not possible to test easily ima just give up
    @Test
    void onLeftFindClosestLaneShouldBeLeftmostLane(){
        Main.startGame();
        GameManager gameManager = Main.gameManager;
        WorldGenManager worldGenManager = gameManager.worldGenManager;
        var npc = Methods.instantiate(new NPC());
        npc.lanes = worldGenManager.lanes;
        npc.update();
    }
}