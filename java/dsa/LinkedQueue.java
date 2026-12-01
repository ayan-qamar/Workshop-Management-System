package dsa;

import java.util.Iterator;
import java.util.NoSuchElementException;

/*
 * FIFO queue on top of LinkedList.
 * Used for a mechanic's job queue: pending jobs in the order they were logged,
 * the one at the front is the next job.
 *
 * enqueue / dequeue / peek : O(1)
 */
public class LinkedQueue<T> implements Iterable<T> {
    private final LinkedList<T> list = new LinkedList<>();

    public void enqueue(T value) { list.add(value); }

    public T dequeue() {
        if (list.isEmpty()) throw new NoSuchElementException("Queue is empty");
        return list.removeFirst();
    }

    public T peek() {
        if (list.isEmpty()) throw new NoSuchElementException("Queue is empty");
        return list.get(0);
    }

    public boolean isEmpty() { return list.isEmpty(); }
    public int size() { return list.size(); }

    @Override
    public Iterator<T> iterator() { return list.iterator(); }
}
