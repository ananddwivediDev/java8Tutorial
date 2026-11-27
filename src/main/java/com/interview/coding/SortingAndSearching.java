package com.interview.coding;

import java.util.Arrays;

import static com.interview.util.Printer.*;

/**
 * Sorting algorithms and binary search implemented by hand, with complexity table.
 */
public class SortingAndSearching {

    static void bubbleSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                if (a[j] > a[j + 1]) { swap(a, j, j + 1); swapped = true; }
            }
            if (!swapped) break;                   // already sorted -> O(n) best case
        }
    }

    static void selectionSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) if (a[j] < a[min]) min = j;
            swap(a, i, min);
        }
    }

    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
    }

    static void mergeSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, lo, mid);
        mergeSort(a, mid + 1, hi);
        int[] tmp = new int[hi - lo + 1];
        int i = lo, j = mid + 1, k = 0;
        while (i <= mid && j <= hi) tmp[k++] = a[i] <= a[j] ? a[i++] : a[j++];
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, 0, a, lo, tmp.length);
    }

    static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int pivot = a[hi], p = lo;                 // Lomuto partition
        for (int i = lo; i < hi; i++) if (a[i] < pivot) swap(a, i, p++);
        swap(a, p, hi);
        quickSort(a, lo, p - 1);
        quickSort(a, p + 1, hi);
    }

    static void heapSort(int[] a) {
        for (int i = a.length / 2 - 1; i >= 0; i--) heapify(a, a.length, i);
        for (int end = a.length - 1; end > 0; end--) {
            swap(a, 0, end);
            heapify(a, end, 0);
        }
    }

    static void heapify(int[] a, int n, int i) {
        int largest = i, l = 2 * i + 1, r = 2 * i + 2;
        if (l < n && a[l] > a[largest]) largest = l;
        if (r < n && a[r] > a[largest]) largest = r;
        if (largest != i) { swap(a, i, largest); heapify(a, n, largest); }
    }

    static int binarySearch(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;         // avoids int overflow of (lo+hi)/2
            if (a[mid] == target) return mid;
            if (a[mid] < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    static int firstOccurrence(int[] a, int target) {
        int lo = 0, hi = a.length - 1, ans = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] >= target) { if (a[mid] == target) ans = mid; hi = mid - 1; }
            else lo = mid + 1;
        }
        return ans;
    }

    static int searchRotated(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] == target) return mid;
            if (a[lo] <= a[mid]) {                 // left half sorted
                if (target >= a[lo] && target < a[mid]) hi = mid - 1; else lo = mid + 1;
            } else {                               // right half sorted
                if (target > a[mid] && target <= a[hi]) lo = mid + 1; else hi = mid - 1;
            }
        }
        return -1;
    }

    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        title("Sorting & Searching Algorithms");
        int[] data = {64, 25, 12, 22, 11, 90, 3};
        show("input", Arrays.toString(data));

        int[] a = data.clone(); bubbleSort(a); show("bubble sort", Arrays.toString(a));
        a = data.clone(); selectionSort(a); show("selection sort", Arrays.toString(a));
        a = data.clone(); insertionSort(a); show("insertion sort", Arrays.toString(a));
        a = data.clone(); mergeSort(a, 0, a.length - 1); show("merge sort", Arrays.toString(a));
        a = data.clone(); quickSort(a, 0, a.length - 1); show("quick sort", Arrays.toString(a));
        a = data.clone(); heapSort(a); show("heap sort", Arrays.toString(a));

        section("Searching");
        show("binarySearch(22)", binarySearch(a, 22));
        show("binarySearch(100)", binarySearch(a, 100));
        show("first occurrence of 2 in [1,2,2,2,3]", firstOccurrence(new int[]{1, 2, 2, 2, 3}, 2));
        show("search 0 in rotated [4,5,6,7,0,1,2]", searchRotated(new int[]{4, 5, 6, 7, 0, 1, 2}, 0));

        section("Interview questions");
        qa("Complexity of sorting algorithms?",
                "Algorithm   Best       Average    Worst      Space     Stable\n"
                        + "Bubble      O(n)       O(n^2)     O(n^2)     O(1)      yes\n"
                        + "Selection   O(n^2)     O(n^2)     O(n^2)     O(1)      no\n"
                        + "Insertion   O(n)       O(n^2)     O(n^2)     O(1)      yes\n"
                        + "Merge       O(nlogn)   O(nlogn)   O(nlogn)   O(n)      yes\n"
                        + "Quick       O(nlogn)   O(nlogn)   O(n^2)     O(logn)   no\n"
                        + "Heap        O(nlogn)   O(nlogn)   O(nlogn)   O(1)      no");
        qa("Merge sort vs quick sort?",
                "Merge: guaranteed O(n log n), stable, needs O(n) extra memory, good for linked lists/external sort.\n"
                        + "Quick: in-place and usually faster (cache friendly) but O(n^2) worst case with bad pivots.");
        qa("What is a stable sort?", "Equal elements keep their original relative order (important when sorting by multiple keys).");
        qa("Binary search precondition and complexity?", "Array must be sorted. O(log n) time, O(1) space iteratively.");
    }
}
