package algorithms;

import dsa.LinkedList;

import java.util.function.Function;

/*
 * Linear search for the search boxes: keeps items whose text contains the query.
 * O(n), fine for one workshop's records and it matches anywhere in the text.
 */
public final class LinearSearch {
    private LinearSearch() {
    }

    public static <T> LinkedList<T> filter(LinkedList<T> items, String query, Function<T, String> text) {
        if (query == null || query.trim().isEmpty()) return items;
        String q = query.trim().toLowerCase();
        LinkedList<T> out = new LinkedList<>();
        for (T item : items) {
            if (text.apply(item).toLowerCase().contains(q)) {
                out.add(item);
            }
        }
        return out;
    }
}
