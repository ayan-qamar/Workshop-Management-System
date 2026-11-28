package algorithms;

import models.ServiceRecord;

import java.time.LocalDate;

/*
 * Binary search on services sorted by date.
 * Finds where a date range starts and ends, used by the From/To filter on Service Records.
 * O(log n) per search.
 */
public final class BinarySearch {
    private BinarySearch() {
    }

    // first index with date >= target
    public static int firstOnOrAfter(ServiceRecord[] sorted, LocalDate target) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (sorted[mid].getDate().isBefore(target)) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    // first index with date > target
    public static int firstAfter(ServiceRecord[] sorted, LocalDate target) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (!sorted[mid].getDate().isAfter(target)) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
}
