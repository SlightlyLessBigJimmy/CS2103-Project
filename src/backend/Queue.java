package backend;

/**
 * A queue implemented to lazily iterate over a singly-linked list.
 */
public class Queue<T> {

    private Node<T> head; // the front of the queue (next to be dequeued)
    private Node<T> tail; // the back of the queue (next to be enqueued)
    private int size;

    /**
     * A single node holding data and a reference to its next node.
     */
    private static class Node<T> {
        private final T data;
        private Node<T> next;

        /**
         * A single element in the queue
         * @param data the data of the element which will be read when the element is polled
         */
        public Node(T data) {
            this.data = data;
        }
    }

    /**
     * Adds an item to the end of the queue.
     * @param item the item to add
     */
    public void add(T item) {
        Node<T> newNode = new Node<>(item);
        if (tail != null) {
            tail.next = newNode;
        } else {
            head = newNode;
        }
        tail = newNode;
        size++;
    }

    /**
     * Removes and returns the item at the top of the queue.
     * @return the item, or null if the queue doesn't have any items.
     */
    public T poll() {
        if (head == null) return null;
        T temp = head.data;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return temp;
    }

    /**
     * Returns the element at the front of the queue without removing it.
     * @return the front element, or null if empty
     */
    public T peek() {
        return head == null ? null : head.data;
    }

    /**
     * Determines whether the queue has anything left
     * @return whether the queue contains no elements
     */
    public boolean isEmpty() {
        return head == null;
    }

    /**
     * Get the amount of items left in the queue
     * @return the number of elements currently in the queue
     */
    public int size() {
        return size;
    }

    /**
     * Empty the queue
     */
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }
}
