package dsa;

import java.util.Comparator;
import java.util.NoSuchElementException;

/*
 * Array based min heap (priority queue).
 * Reminders go in here so the most urgent one (overdue / fewest days left) comes out first.
 *
 * insert / extractMin : O(log n)
 * peek               : O(1)
 */
public class MinHeap<T> {
    private Object[] data = new Object[16];
    private int size;
    private final Comparator<T> cmp;

    public MinHeap(Comparator<T> cmp) {
        this.cmp = cmp;
    }

    public void insert(T value) {
        if (size == data.length) {
            data = java.util.Arrays.copyOf(data, size * 2);
        }
        data[size] = value;
        int i = size++;
        // sift up
        while (i > 0 && cmp.compare(at(i), at((i - 1) / 2)) < 0) {
            swap(i, (i - 1) / 2);
            i = (i - 1) / 2;
        }
    }

    public T extractMin() {
        if (size == 0) throw new NoSuchElementException("Heap is empty");
        T min = at(0);
        data[0] = data[--size];
        data[size] = null;
        // sift down
        int i = 0;
        while (true) {
            int l = 2 * i + 1, r = l + 1, small = i;
            if (l < size && cmp.compare(at(l), at(small)) < 0) small = l;
            if (r < size && cmp.compare(at(r), at(small)) < 0) small = r;
            if (small == i) break;
            swap(i, small);
            i = small;
        }
        return min;
    }

    public T peek() {
        if (size == 0) throw new NoSuchElementException("Heap is empty");
        return at(0);
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    @SuppressWarnings("unchecked")
    private T at(int i) { return (T) data[i]; }

    private void swap(int a, int b) {
        Object t = data[a];
        data[a] = data[b];
        data[b] = t;
    }
}
