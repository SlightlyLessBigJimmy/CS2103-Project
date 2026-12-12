package backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TransformTest {

    // constructors

    @Test
    void constructor1() {
        Transform t = new Transform();
        assertEquals(0.0, t.position.x);
        assertEquals(0.0, t.position.y);
        assertEquals(0.0, t.position.z);
        assertEquals(1.0, t.size.x);
        assertEquals(1.0, t.size.y);
        assertEquals(1.0, t.size.z);
        assertEquals(0.0, t.orientation);
    }

    @Test
    void constructor2() {
        Vector3 position = new Vector3(1, 2, 3);
        Vector3 size = new Vector3(4, 5, 6);
        Transform t = new Transform(position, size, 45);
        assertSame(position, t.position);
        assertSame(size, t.size);
        assertEquals(45.0, t.orientation);
    }

    @Test
    void constructor3() {
        Transform original = new Transform(new Vector3(1, 2, 3), new Vector3(4, 5, 6), 30);
        Transform copy = new Transform(original);
        assertEquals(1.0, copy.position.x);
        assertEquals(4.0, copy.size.x);
        assertEquals(30.0, copy.orientation);
    }

    @Test
    void constructor4() {
        Transform original = new Transform(new Vector3(1, 2, 3), new Vector3(4, 5, 6), 30);
        Transform copy = new Transform(original);
        assertNotSame(original.position, copy.position);
        assertNotSame(original.size, copy.size);

        copy.position = new Vector3(99, copy.position.y, copy.position.z);
        copy.size = new Vector3(99, copy.size.y, copy.size.z);
        assertEquals(1.0, original.position.x);
        assertEquals(4.0, original.size.x);
    }

    // up and right

    @Test
    void direction1() {
        Transform t = new Transform();
        assertEquals(1.0, t.up().y);
        assertEquals(1.0, t.right().x);
        assertEquals(0.0, t.right().y);
    }

    @Test
    void direction2() {
        Transform t = new Transform(new Vector3(0, 0, 0), new Vector3(1, 1, 1), 90);
        assertEquals(-1.0, t.up().x);
        assertEquals(1.0, t.right().y);
    }

    @Test
    void direction3() {
        Transform t = new Transform(new Vector3(0, 0, 0), new Vector3(1, 1, 1), 37);
        Vector3 up = t.up();
        Vector3 right = t.right();
        assertEquals(0.0, up.x * right.x + up.y * right.y);
    }

    @Test
    void direction4() {
        Transform t = new Transform(new Vector3(0, 0, 0), new Vector3(1, 1, 1), 123);
        assertEquals(0.0, t.up().z);
        assertEquals(0.0, t.right().z);
    }
}