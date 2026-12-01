package dsa;

/*
 * Hash table with separate chaining, doubles when load factor passes 0.75.
 * Used for O(1) duplicate checks (owner phone, car reg no, username)
 * and for looking cars up by id.
 *
 * put / get / containsKey / remove : O(1) average, O(n) worst case
 */
public class HashTable<K, V> {

    private static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets = newArray(16);
    private int size;

    public void put(K key, V value) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        int i = index(key, buckets.length);
        for (Entry<K, V> e = buckets[i]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                e.value = value;
                return;
            }
        }
        buckets[i] = new Entry<>(key, value, buckets[i]);
        if (++size > buckets.length * 0.75) {
            resize();
        }
    }

    public V get(K key) {
        if (key == null) return null;
        for (Entry<K, V> e = buckets[index(key, buckets.length)]; e != null; e = e.next) {
            if (e.key.equals(key)) return e.value;
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public void remove(K key) {
        if (key == null) return;
        int i = index(key, buckets.length);
        Entry<K, V> prev = null;
        for (Entry<K, V> e = buckets[i]; e != null; prev = e, e = e.next) {
            if (e.key.equals(key)) {
                if (prev == null) buckets[i] = e.next; else prev.next = e.next;
                size--;
                return;
            }
        }
    }

    public int size() { return size; }

    private void resize() {
        Entry<K, V>[] old = buckets;
        buckets = newArray(old.length * 2);
        for (Entry<K, V> head : old) {
            for (Entry<K, V> e = head; e != null; ) {
                Entry<K, V> next = e.next;
                int i = index(e.key, buckets.length);
                e.next = buckets[i];
                buckets[i] = e;
                e = next;
            }
        }
    }

    private int index(K key, int capacity) {
        return (key.hashCode() & 0x7fffffff) % capacity;
    }

    @SuppressWarnings("unchecked")
    private static <K, V> Entry<K, V>[] newArray(int n) {
        return (Entry<K, V>[]) new Entry[n];
    }
}
