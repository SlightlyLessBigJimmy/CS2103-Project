import Main.Main;
import backend.*;
import org.junit.jupiter.api.Test;

class NPCTest {
    void setUp(){
        Main.gameManager = new GameManager();
    }
    @Test
    void onLeftFindClosestLaneShouldBeLeftmostLane(){
        GameManager gameManager = Methods.instantiate(new GameManager());
        Player player = Methods.instantiate(new Player());
        WorldGenManager worldGenManager = Methods.instantiate(new WorldGenManager(player));
        var npc = Methods.instantiate(new NPC());
        npc.update();
    }
}