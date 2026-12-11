package frontend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GenericQueueTest {
    private GenericQueue<Integer> queue;

    @BeforeEach
    void setup(){
        queue = new GenericQueue<>();
    }

    @Test
    void pollOnNewQueueReturnsNull() {
        assertNull(queue.poll());
    }

    @Test
    void pollOnEmptyQueueRepeatedlyKeepsReturningNull() {
        assertNull(queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void clearOnEmptyQueueDoesNotThrow() {
        assertDoesNotThrow(() -> queue.clear());
        assertNull(queue.poll());
    }

    @Test
    void elementsComeOutInInsertionOrder() {
        queue.add(1);
        queue.add(2);
        queue.add(3);
        assertEquals(1, queue.poll());
        assertEquals(2, queue.poll());
        assertEquals(3, queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void canAddAfterQueueWasFullyCleared() {
        queue.add(1);
        assertEquals(1, queue.poll());   // head and tail both become null here
        queue.add(2);                    // must start a fresh list
        queue.add(3);
        assertEquals(2, queue.poll());
        assertEquals(3, queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void clearRemovesEverything() {
        queue.add(1);
        queue.add(2);
        queue.add(3);
        queue.clear();
        assertNull(queue.poll());
    }

    @Test
    void queueIsUsableAfterClear() {
        queue.add(1);
        queue.add(2);
        queue.clear();
        queue.add(9);
        queue.add(10);
        assertEquals(9, queue.poll());
        assertEquals(10, queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void worksWithStrings() {
        GenericQueue<String> q = new GenericQueue<>();
        q.add("a");
        q.add("b");
        assertEquals("a", q.poll());
        assertEquals("b", q.poll());
    }


}