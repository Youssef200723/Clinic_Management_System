package clinic.ds;


public class QueueDS<T> {

    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) { this.data = data; }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    public QueueDS() {
        front = null;
        rear = null;
        size = 0;
    }


    public void enqueue(T value) {
        Node<T> node = new Node<>(value);
        if (isEmpty()) {
            front = node;
            rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }


    public T dequeue() {
        if (isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }
        T value = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return value;
    }

    public boolean remove(T value) {
        Node<T> prev = null;
        for (Node<T> cur = front; cur != null; prev = cur, cur = cur.next) {
            if (cur.data == value) {
                if (prev == null) front = cur.next;
                else prev.next = cur.next;
                if (cur == rear) rear = prev;
                size--;
                return true;
            }
        }
        return false;
    }

    public T peek() {
        if (isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }
        return front.data;
    }

    /** @return true if empty. */
    public boolean isEmpty() {
        return size == 0;
    }

    /** @return number of elements. */
    public int size() {
        return size;
    }

    /** Puts a value right after the front element (walk-in jumps the line). */
    public void insertAfterFirst(T value) {
        if (isEmpty()) {
            enqueue(value);
            return;
        }
        Node<T> node = new Node<>(value);
        node.next = front.next;
        front.next = node;
        if (rear == front) {
            rear = node;
        }
        size++;
    }
}
