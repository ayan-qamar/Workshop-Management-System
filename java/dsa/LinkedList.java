package dsa;

import java.util.Iterator;
import java.util.NoSuchElementException;

/*
 * Doubly linked list. Used as the list type all over the app.
 * Car history uses addFirst so the newest service comes first without shifting.
 *
 * addFirst / add / removeFirst / removeLast : O(1)
 * get(i)                                   : O(n)
 */
public class LinkedList<T> implements Iterable<T> {

    private static class Node<T> {
        T value;
        Node<T> prev, next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head, tail;
    private int size;

    public void addFirst(T value) {
        Node<T> n = new Node<>(value);
        if (head == null) {
            head = tail = n;
        } else {
            n.next = head;
            head.prev = n;
            head = n;
        }
        size++;
    }

    public void add(T value) {
        Node<T> n = new Node<>(value);
        if (tail == null) {
            head = tail = n;
        } else {
            tail.next = n;
            n.prev = tail;
            tail = n;
        }
        size++;
    }

    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("List is empty");
        }
        T v = head.value;
        head = head.next;
        if (head == null) tail = null; else head.prev = null;
        size--;
        return v;
    }

    public T removeLast() {
        if (tail == null) {
            throw new NoSuchElementException("List is empty");
        }
        T v = tail.value;
        tail = tail.prev;
        if (tail == null) head = null; else tail.next = null;
        size--;
        return v;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + ", size " + size);
        }
        Node<T> cur = head;
        for (int i = 0; i < index; i++) {
            cur = cur.next;
        }
        return cur.value;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    @SuppressWarnings("unchecked")
    public T[] toArray(T[] type) {
        T[] arr = (T[]) java.lang.reflect.Array.newInstance(type.getClass().getComponentType(), size);
        int i = 0;
        for (T v : this) {
            arr[i++] = v;
        }
        return arr;
    }

    public static <T> LinkedList<T> of(T[] arr) {
        LinkedList<T> list = new LinkedList<>();
        for (T v : arr) {
            list.add(v);
        }
        return list;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            Node<T> cur = head;

            public boolean hasNext() { return cur != null; }

            public T next() {
                if (cur == null) throw new NoSuchElementException();
                T v = cur.value;
                cur = cur.next;
                return v;
            }
        };
    }
}
