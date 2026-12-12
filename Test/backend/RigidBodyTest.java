package backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RigidBodyTest {

    @Test
    void constructor1() {
        RigidBody rb = new RigidBody();
        assertEquals(1.0, rb.getMass());
        assertEquals(1.0, rb.getInertia());
        assertEquals(1.0, rb.getBounciness());
    }

    @Test
    void constructor2() {
        RigidBody rb = new RigidBody(new GameObject());
        assertEquals(0.2, rb.getBounciness());
    }

    @Test
    void getCenter1() {
        GameObject g = new GameObject();
        g.getTransform().position = new Vector3(1, 2, 3);
        RigidBody rb = new RigidBody(g);
        assertSame(g.getTransform().position, rb.getCenter());
    }

    @Test
    void mass1() {
        RigidBody rb = new RigidBody();
        rb.setMass(4);
        assertEquals(4.0, rb.getMass());
    }

    @Test
    void mass2() {
        RigidBody rb = new RigidBody();
        rb.setMass(0);
        assertEquals(Double.POSITIVE_INFINITY, rb.getMass());
        rb.setMass(-3);
        assertEquals(Double.POSITIVE_INFINITY, rb.getMass());
        rb.setMass(Double.POSITIVE_INFINITY);
        assertEquals(Double.POSITIVE_INFINITY, rb.getMass());
    }

    @Test
    void inertia1() {
        RigidBody rb = new RigidBody();
        rb.setInertia(4);
        assertEquals(4.0, rb.getInertia());
    }

    @Test
    void inertia2() {
        RigidBody rb = new RigidBody();
        rb.setInertia(0);
        assertEquals(Double.POSITIVE_INFINITY, rb.getInertia());
        rb.setInertia(-3);
        assertEquals(Double.POSITIVE_INFINITY, rb.getInertia());
        rb.setInertia(Double.POSITIVE_INFINITY);
        assertEquals(Double.POSITIVE_INFINITY, rb.getInertia());
    }

    @Test
    void impulse1() {
        RigidBody rb = new RigidBody();
        rb.setMass(4);
        rb.addImpulse(new Vector3(4, 8, 0));
        assertEquals(1.0, rb.linearVelocity.x);
        assertEquals(2.0, rb.linearVelocity.y);
    }

    @Test
    void impulse2() {
        RigidBody rb = new RigidBody();
        rb.addImpulse(new Vector3(1, 0, 0));
        rb.addImpulse(new Vector3(2, 0, 0));
        assertEquals(3.0, rb.linearVelocity.x);
    }

    @Test
    void impulse3() {
        RigidBody rb = new RigidBody();
        rb.setMass(0);
        rb.addImpulse(new Vector3(5, 5, 0));
        assertEquals(0.0, rb.linearVelocity.x);
        assertEquals(0.0, rb.linearVelocity.y);
    }

    @Test
    void angularImpulse1() {
        RigidBody rb = new RigidBody();
        rb.setInertia(4);
        rb.addAngularImpulse(8);
        assertEquals(2.0, rb.angularVelocity);
    }

    @Test
    void angularImpulse2() {
        RigidBody rb = new RigidBody();
        rb.setInertia(0);
        rb.addAngularImpulse(8);
        assertEquals(0.0, rb.angularVelocity);
    }

    @Test
    void locationalImpulse1() {
        RigidBody rb = new RigidBody();
        rb.addLocationalImpulse(new Vector3(0, 2, 0), new Vector3(3, 0, 0), new Vector3());
        assertEquals(2.0, rb.linearVelocity.y);
        assertEquals(6.0, rb.angularVelocity);
    }

    @Test
    void locationalImpulse2() {
        RigidBody rb = new RigidBody();
        rb.addLocationalImpulse(new Vector3(2, 0, 0), new Vector3(0, 3, 0), new Vector3());
        assertEquals(-6.0, rb.angularVelocity);
    }

    @Test
    void locationalImpulse3() {
        RigidBody rb = new RigidBody();
        rb.addLocationalImpulse(new Vector3(5, 0, 0), new Vector3(), new Vector3());
        assertEquals(0.0, rb.angularVelocity);
    }

    @Test
    void magnitude1() {
        RigidBody rb = new RigidBody();
        rb.addImpulse(new Vector3(3, 4, 0));
        assertEquals(5.0, rb.getSpeed());
    }

    @Test
    void update1(){
        RigidBody rb = new RigidBody();
        rb.update();

        assertEquals(0.0, rb.linearVelocity.x);
        assertEquals(0.0, rb.linearVelocity.y);
        assertEquals(0.0, rb.angularVelocity);

    }

    @Test
    void update2(){
        RigidBody rb = new RigidBody();
        rb.linearDrag = 0;
        rb.addForce(new Vector3(10,0,0));
        rb.update();
        assertEquals(10.0, rb.parentObject.getTransform().position.x);
        rb.update();
        assertEquals(20.0, rb.parentObject.getTransform().position.x);
    }

    @Test
    void update3(){
        RigidBody rb = new RigidBody();
        rb.angularDrag = 0;
        rb.addTorque(10);
        rb.update();
        assertEquals(10, rb.parentObject.getTransform().orientation);
        rb.update();
        assertEquals(20, rb.parentObject.getTransform().orientation);
    }

    @Test
    void update4(){
        RigidBody rb = new RigidBody();
        rb.linearDrag = 0;
        rb.addForce(new Vector3(10,0,0));
        rb.update();
        assertEquals(10.0, rb.parentObject.getTransform().position.x);

        rb.linearDrag = 1;
        rb.update();
        assertEquals(10 + (10 * Math.exp(-1)), rb.parentObject.getTransform().position.x);
    }




}