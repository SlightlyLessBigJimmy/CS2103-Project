package backend;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class HitboxTest {

    // Constructor tests

    @Test
    void triangleHitbox() {
        GameObject obj = new GameObject(new Transform(new Vector3(0, 0, 0), new Vector3(1, 1, 1), 0));
        ArrayList<Vector3> vertices = new ArrayList<>();
        vertices.add(new Vector3(0, 0, 0));
        vertices.add(new Vector3(1, 0, 0));
        vertices.add(new Vector3(0, 1, 0));
        
        Hitbox hitbox = new Hitbox(vertices, obj);
        assertNotNull(hitbox);
    }

    @Test
    void testMinimumVerticesEnforcement() {
        GameObject obj = new GameObject(new Transform(new Vector3(0, 0, 0), new Vector3(1, 1, 1), 0));
        ArrayList<Vector3> vertices = new ArrayList<>();
        vertices.add(new Vector3(0, 0, 0));
        vertices.add(new Vector3(1, 0, 0));
        
        assertThrows(IllegalArgumentException.class, () -> new Hitbox(vertices, obj));
    }

    // getCenter tests

    @Test
    void getParentPositionTest() {
        GameObject obj = new GameObject(new Transform(new Vector3(10, 20, 0), new Vector3(1, 1, 1), 0));
        Hitbox hitbox = new Hitbox(Methods.polygonHitbox(1, 4), obj);
        Vector3 center = hitbox.getCenter();
        
        assertEquals(10.0, center.x);
        assertEquals(20.0, center.y);
    }

    // getRigidBody tests

    @Test
    void getThePlaceholderRB() {
        GameObject obj = new GameObject(new Transform(new Vector3(0, 0, 0), new Vector3(1, 1, 1), 0));
        Hitbox hitbox = new Hitbox(Methods.polygonHitbox(1, 4), obj);
        RigidBody rb = hitbox.getRigidBody();
        
        assertNotNull(rb);
    }

    @Test
    void getActualRBIfPresent() {
        GameObject obj = new GameObject(new Transform(new Vector3(0, 0, 0), new Vector3(1, 1, 1), 0));
        RigidBody rb = new RigidBody(obj);
        
        Hitbox hitbox = new Hitbox(Methods.polygonHitbox(1, 4), obj);
        RigidBody found = hitbox.getRigidBody();
        
        assertSame(rb, found);
    }

    // Listener tests

    @Test
    void addAndRemoveCollisionListener() {
        assertDoesNotThrow(() -> {
            Hitbox.addCollisionListener(new CollisionListener() {
                @Override
                public void collided(CollisionEvent e) {}
            });
            Hitbox.removeCollisionListener(null);
        });
    }

    @Test
    void addAndRemoveTriggerListener() {
        assertDoesNotThrow(() -> {
            Hitbox.addTriggerListener(new TriggerListener() {
                @Override
                public void triggered(TriggerEvent e) {}
            });
            Hitbox.removeTriggerListener(null);
        });
    }
}