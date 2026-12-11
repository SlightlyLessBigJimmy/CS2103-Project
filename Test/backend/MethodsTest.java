package backend;

import static backend.Methods.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MethodsTest {

    // lerp

    @Test
    void lerp1() {
        assertEquals(10.0, lerp(10, 20, 0.0));
        assertEquals(20.0, lerp(10, 20, 1.0));
    }

    @Test
    void lerp2() {
        assertEquals(15.0, lerp(10, 20, 0.5));
    }

    @Test
    void lerp3() {
        assertEquals(7.5, lerp(10, 0, 0.25));
    }

    // polygonHitbox

    @Test
    void polygonHitbox1() {
        assertEquals(3, polygonHitbox(1, 3).size());
        assertEquals(8, polygonHitbox(1, 8).size());
    }

    @Test
    void polygonHitbox2() {
        for (Vector3 v : polygonHitbox(3, 6)) {
            assertTrue(Math.abs(v.x) <= 1.5);
            assertTrue(Math.abs(v.y) <= 1.5);
            assertEquals(0.0, v.z);
        }
    }

    @Test
    void polygonHitbox3() {
        assertThrows(IllegalArgumentException.class, () -> polygonHitbox(1, 2));
        assertThrows(IllegalArgumentException.class, () -> polygonHitbox(1, 0));
    }

    // randomDirection

    @Test
    void randomDirection1() {
        for (int i = 0; i < 500; i++) {
            Vector3 v = randomDirection();
            assertTrue(Math.abs(v.x) <= 1.0);
            assertTrue(Math.abs(v.y) <= 1.0);
            assertEquals(0.0, v.z);
        }
    }
}