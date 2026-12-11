package frontend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.awt.Component;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class InputManagerTest {

    private static final Component SOURCE = new Component() {};

    /** Records every onAction call as "action:pressed".
     * creates our own listener
     * */
    private static class Recorder implements InputListener {
        final List<String> calls = new ArrayList<>();
        @Override public void onAction(String action, boolean pressed) {
            calls.add(action + ":" + pressed);
        }
    }

    private InputManager inputManager;
    private Recorder recorder;

    @BeforeEach
    void setUp() {
        inputManager = new InputManager();
        recorder = new Recorder();
        InputManager.addListener(recorder);
    }

    private static KeyEvent event(int id, int keyCode) {
        return new KeyEvent(SOURCE, id, System.currentTimeMillis(), 0, keyCode, KeyEvent.CHAR_UNDEFINED);
    }
    private void press(int keyCode)   { inputManager.keyPressed(event(KeyEvent.KEY_PRESSED, keyCode)); }
    private void release(int keyCode) { inputManager.keyReleased(event(KeyEvent.KEY_RELEASED, keyCode)); }


    @Test
    void defaultBindingsMapToExpectedActions() {
        int[] keys = {KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D, KeyEvent.VK_ESCAPE, KeyEvent.VK_H};
        String[] actions = {"w", "a", "s", "d", "esc", "h"};
        for (int i = 0; i < keys.length; i++) {
            press(keys[i]);
            inputManager.runActions();
            assertTrue(inputManager.isHeld(actions[i]), actions[i] + " should be held");
        }
        assertEquals(6, recorder.calls.size());
    }

    @Test
    void nothingHappensUntilRunActionsIsCalled() {
        press(KeyEvent.VK_W);
        assertTrue(recorder.calls.isEmpty());
        assertFalse(inputManager.isHeld("w"));
        inputManager.runActions();
        assertEquals(List.of("w:true"), recorder.calls);
        assertTrue(inputManager.isHeld("w"));
    }

    @Test
    void runActionsOnEmptyQueueDoesNothing() {
        assertDoesNotThrow(() -> inputManager.runActions());
        assertTrue(recorder.calls.isEmpty());
    }

    @Test
    void eventsAreConsumedSoSecondRunActionsDoesNotRefire() {
        press(KeyEvent.VK_W);
        inputManager.runActions();
        inputManager.runActions();
        assertEquals(1, recorder.calls.size());
    }

    @Test
    void releaseClearsHeldAndNotifiesListener() {
        press(KeyEvent.VK_W);
        inputManager.runActions();
        release(KeyEvent.VK_W);
        inputManager.runActions();
        assertFalse(inputManager.isHeld("w"));
        assertEquals(List.of("w:true", "w:false"), recorder.calls);
    }

    @Test
    void autoRepeatPressesDoNotRefireListeners() {
        press(KeyEvent.VK_W);
        press(KeyEvent.VK_W);
        press(KeyEvent.VK_W);
        inputManager.runActions();
        assertEquals(List.of("w:true"), recorder.calls);
    }

    @Test
    void releaseWithoutPriorPressIsIgnored() {
        release(KeyEvent.VK_W);
        inputManager.runActions();
        assertTrue(recorder.calls.isEmpty());
        assertFalse(inputManager.isHeld("w"));
    }

    @Test
    void pressAndReleaseInSameFrameBothFireInOrder() {
        press(KeyEvent.VK_H);
        release(KeyEvent.VK_H);
        inputManager.runActions();
        assertEquals(List.of("h:true", "h:false"), recorder.calls);
        assertFalse(inputManager.isHeld("h"));
    }

    @Test
    void differentKeysAreTrackedIndependently() {
        press(KeyEvent.VK_W);
        press(KeyEvent.VK_D);
        inputManager.runActions();
        release(KeyEvent.VK_W);
        inputManager.runActions();
        assertFalse(inputManager.isHeld("w"));
        assertTrue(inputManager.isHeld("d"));
    }

    @Test
    void isHeldIsFalseForUnknownAction() {
        assertFalse(inputManager.isHeld("nonexistent"));
        assertFalse(inputManager.isHeld(null));
    }

    @Test
    void unboundKeyIsIgnored() {
        press(KeyEvent.VK_Q);
        inputManager.runActions();
        assertTrue(recorder.calls.isEmpty());
    }

    @Test
    void newBindingWorks() {
        inputManager.bind(KeyEvent.VK_SPACE, "honk");
        press(KeyEvent.VK_SPACE);
        inputManager.runActions();
        assertEquals(List.of("honk:true"), recorder.calls);
        assertTrue(inputManager.isHeld("honk"));
    }

    @Test
    void rebindingAKeyReplacesItsOldAction() {
        inputManager.bind(KeyEvent.VK_W, "jump");
        press(KeyEvent.VK_W);
        inputManager.runActions();
        assertEquals(List.of("jump:true"), recorder.calls);
        assertFalse(inputManager.isHeld("w"));
    }

}