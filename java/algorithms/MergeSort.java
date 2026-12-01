package algorithms;

import java.util.Comparator;

/*
 * Merge sort. Used when a table column header is clicked and to order services by date.
 * Stable, so equal rows keep their old order. O(n log n) always, O(n) extra space.
 */
public final class MergeSort {
    private MergeSort() {
    }

    public static <T> void sort(T[] arr, Comparator<? super T> cmp) {
        if (arr.length < 2) return;
        T[] tmp = arr.clone();
        sort(arr, tmp, 0, arr.length - 1, cmp);
    }

    private static <T> void sort(T[] a, T[] tmp, int lo, int hi, Comparator<? super T> cmp) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        sort(a, tmp, lo, mid, cmp);
        sort(a, tmp, mid + 1, hi, cmp);
        // merge the two halves
        System.arraycopy(a, lo, tmp, lo, hi - lo + 1);
        int i = lo, j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) a[k] = tmp[j++];
            else if (j > hi) a[k] = tmp[i++];
            else if (cmp.compare(tmp[j], tmp[i]) < 0) a[k] = tmp[j++];
            else a[k] = tmp[i++];
        }
    }
}
