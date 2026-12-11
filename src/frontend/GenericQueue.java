package frontend;

/**
 * A generic queue for the frontend that matches the use cases of the project without the fluff
 * @param <T> a generic type that can be any object
 */
public class GenericQueue<T> {

    /** Private inner class helper that allows the queue to be a linked list of nodes with data and next
     * @param <T> comes from the generic type of the instance of the outer class
     */
    private static class Node<T>{
        T data;
        Node<T> next;

        Node(T data){
            this.data = data;
        }

    }

    private Node<T> head;
    private Node<T> tail;

    /**
     * Adds a new element to the end of the queue
     * @param data the data element to be added
     */
    public void add(T data){
        Node<T> node = new Node<>(data);
        if(tail == null){
            head = node;
            tail = node;
        }else{
            tail.next = node;
            tail = node;
        }
    }

    /**
     * Retreives and removes the head of the list
     * @return the data at the head of the list
     */
    public T poll() {
        if(head == null) return null;

        T item = head.data;
        head = head.next;//removes the head basically

        if (head == null) tail = null;
        return item;
    }

    /**
     * clears the queue by setting the pointers to null
     */
    public void clear(){
        head = null;
        tail = null;
    }
}
