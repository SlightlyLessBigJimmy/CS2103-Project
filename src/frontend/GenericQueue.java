package frontend;

import java.util.NoSuchElementException;

public class GenericQueue<T> {

    private static class Node<T>{
        T data;
        Node<T> next;

        Node(T data){
            this.data = data;
        }

    }

    private Node<T> head;
    private Node<T> tail;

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

    public T poll() {
        if(head == null) return null;

        T item = head.data;
        head = head.next;//removes the head basically

        if (head == null) tail = null;
        return item;
    }

    public void clear(){
        head = null;
        tail = null;
    }
}
