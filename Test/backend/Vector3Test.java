package backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Vector3Test {
    @Test
    void testConstructors() {
        assertTrue(
                new Vector3().equals(new Vector3(0,0,0))
        );
    }

    @Test
    void testArithmetic(){
        //addition
        assertTrue(
                new Vector3(1,1,1).add(2).equals(
                        new Vector3(3,3,3)
                )
        );
        assertTrue(
                new Vector3(1,1,1).add(new Vector3(2, 0, 3)).equals(
                        new Vector3(3,1,4)
                )
        );
        //subtraction
        assertTrue(
                new Vector3(1,1,1).subtract(2).equals(
                        new Vector3(-1,-1,-1)
                )
        );
        assertTrue(
                new Vector3(1,1,1).subtract(new Vector3(2, 0, 3)).equals(
                        new Vector3(-1, 1, -2)
                )
        );
        //multiplication
        assertTrue(
                new Vector3(5, 5, 5).multiply(2).equals(
                        new Vector3(10, 10, 10)
                )
        );
        assertTrue(
                new Vector3(5, 5, 5).multiply(new Vector3(1, 2, 3)).equals(
                        new Vector3(5, 10, 15)
                )
        );
        //division
        assertTrue(
                new Vector3(4, 2, 8).divide(2).equals(
                        new Vector3(2, 1, 4)
                )
        );
        //divide by vector
        assertTrue(
                new Vector3(4, 2, 8).divide(new Vector3(2, 2, 4)).equals(
                        new Vector3(2, 1, 2)
                )
        );
        //divide by zero should throw
        assertThrows(
                IllegalStateException.class,
                () -> new Vector3(1, 1, 1).divide(0)
        );
        assertThrows(
                IllegalStateException.class,
                () -> new Vector3(1, 1, 1).divide(new Vector3(1, 0, 1))
        );
        //Sum of components
        assertEquals(6, new Vector3(1, 2, 3).sum(), 0.0);
        assertEquals(0, new Vector3().sum(), 0.0);
        assertEquals(-3, new Vector3(-1, -2, 0).sum(), 0.0);
    }

    @Test
    void testMagnitude() {
        assertEquals(5, new Vector3(3, 4, 0).magnitude(), 0.0);
        assertEquals(Math.sqrt(3), new Vector3(1, 1, 1).magnitude(), 0.0);
        assertEquals(0, new Vector3().magnitude(), 0.0);
    }

    @Test
    void testDot() {
        //perpendicular vectors have a dot product of 0
        assertEquals(0, new Vector3(1, 0, 0).dot(new Vector3(0, 1, 0)), 0.0);
        //parallel vectors: 1*2 + 2*3 + 3*4 = 20
        assertEquals(20, new Vector3(1, 2, 3).dot(new Vector3(2, 3, 4)), 0.0);
    }

    @Test
    void testLineAndDistance() {
        assertTrue(
                new Vector3(1, 1, 1).line(new Vector3(4, 1, 5)).equals(
                        new Vector3(3, 0, 4)
                )
        );
        assertEquals(
                5,
                new Vector3(0, 0, 0).distance(new Vector3(3, 4, 0)),
                0.0
        );
        assertEquals(0, new Vector3(7, 8, 9).distance(new Vector3(7, 8, 9)), 0.0);
        assertEquals(
                new Vector3(1, 2, 3).distance(new Vector3(4, 6, 8)),
                new Vector3(4, 6, 8).distance(new Vector3(1, 2, 3)),
                0.0
        );
    }

    @Test
    void testNormalized() {
        Vector3 normalized = new Vector3(0, 3, 4).normalized();
        assertEquals(0, normalized.x, 1e-9);
        assertEquals(0.6, normalized.y, 1e-9);
        assertEquals(0.8, normalized.z, 1e-9);
        assertEquals(1, normalized.magnitude(), 1e-9);
        assertTrue(
                new Vector3().normalized().equals(new Vector3(0, 0, 0))
        );
    }

    @Test
    void testRotate2D() {
        Vector3 rotated = new Vector3(1, 0, 0).rotate2D(90);
        assertEquals(0, rotated.x, 1e-9);
        assertEquals(1, rotated.y, 1e-9);
        //z should be unaffected
        assertEquals(0, rotated.z, 0.0);
    }

    @Test
    void testUnrotate2D() {
        Vector3 unrotated = new Vector3(0, 1, 0).unrotate2D(90);
        assertEquals(1, unrotated.x, 1e-9);
        assertEquals(0, unrotated.y, 1e-9);
        //z should be unaffected
        assertEquals(0, unrotated.z, 0.0);
    }

    @Test
    void testClamp() {
        assertTrue(
                new Vector3(-5, -5, -5).clamp(new Vector3(0, 0, 0), new Vector3(10, 10, 10)).equals(
                        new Vector3(0, 0, 0)
                )
        );
        assertTrue(
                new Vector3(15, 15, 15).clamp(new Vector3(0, 0, 0), new Vector3(10, 10, 10)).equals(
                        new Vector3(10, 10, 10)
                )
        );
        assertTrue(
                new Vector3(5, -1, 11).clamp(new Vector3(0, 0, 0), new Vector3(10, 10, 10)).equals(
                        new Vector3(5, 0, 10)
                )
        );
        assertTrue(
                new Vector3(-5, -5, -5).clamp(0, 10).equals(
                        new Vector3(0, 0, 0)
                )
        );
        assertTrue(
                new Vector3(15, 15, 15).clamp(0, 10).equals(
                        new Vector3(10, 10, 10)
                )
        );
        assertTrue(
                new Vector3(5, 2, 8).clamp(0, 10).equals(
                        new Vector3(5, 2, 8)
                )
        );
        assertTrue(
                new Vector3(3, 4, 0).clamp(10).equals(
                        new Vector3(3, 4, 0)
                )
        );
        //magnitude is scaled down to the limit while keeping direction
        Vector3 clamped = new Vector3(0, 6, 8).clamp(1);
        assertEquals(1, clamped.magnitude(), 1e-9);
        assertEquals(0, clamped.x, 1e-9);
        assertEquals(0.6, clamped.y, 1e-9);
        assertEquals(0.8, clamped.z, 1e-9);
    }
}