package com.interview.coding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.interview.util.Printer.*;

/**
 * Classic array coding questions with optimal solutions and complexity notes.
 */
public class ArrayProblems {

    /** Two Sum - HashMap O(n). */
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            Integer j = seen.get(target - nums[i]);
            if (j != null) return new int[]{j, i};
            seen.put(nums[i], i);
        }
        return new int[0];
    }

    /** Missing number 1..n - sum formula (or XOR) O(n). */
    static int missingNumber(int[] nums, int n) {
        int expected = n * (n + 1) / 2;
        for (int x : nums) expected -= x;
        return expected;
    }

    /** Second largest in one pass. */
    static int secondLargest(int[] nums) {
        int first = Integer.MIN_VALUE, second = Integer.MIN_VALUE;
        for (int n : nums) {
            if (n > first) { second = first; first = n; }
            else if (n > second && n != first) second = n;
        }
        return second;
    }

    /** Kadane's algorithm - maximum subarray sum O(n). */
    static int maxSubarraySum(int[] nums) {
        int best = nums[0], current = nums[0];
        for (int i = 1; i < nums.length; i++) {
            current = Math.max(nums[i], current + nums[i]);
            best = Math.max(best, current);
        }
        return best;
    }

    /** Rotate right by k using three reversals, O(n) time O(1) space. */
    static void rotate(int[] a, int k) {
        k %= a.length;
        reverse(a, 0, a.length - 1);
        reverse(a, 0, k - 1);
        reverse(a, k, a.length - 1);
    }

    static void reverse(int[] a, int i, int j) {
        while (i < j) { int t = a[i]; a[i++] = a[j]; a[j--] = t; }
    }

    /** Move zeros to the end keeping order. */
    static void moveZeros(int[] a) {
        int pos = 0;
        for (int x : a) if (x != 0) a[pos++] = x;
        while (pos < a.length) a[pos++] = 0;
    }

    /** Remove duplicates from a SORTED array in-place; returns new length. */
    static int removeDuplicatesSorted(int[] a) {
        if (a.length == 0) return 0;
        int k = 1;
        for (int i = 1; i < a.length; i++) if (a[i] != a[k - 1]) a[k++] = a[i];
        return k;
    }

    /** Merge two sorted arrays. */
    static int[] mergeSorted(int[] a, int[] b) {
        int[] r = new int[a.length + b.length];
        int i = 0, j = 0, k = 0;
        while (i < a.length && j < b.length) r[k++] = a[i] <= b[j] ? a[i++] : b[j++];
        while (i < a.length) r[k++] = a[i++];
        while (j < b.length) r[k++] = b[j++];
        return r;
    }

    /** Find duplicates where values are 1..n - index marking O(n), O(1) extra space. */
    static List<Integer> findDuplicates(int[] input) {
        int[] a = input.clone();
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < a.length; i++) {
            int idx = Math.abs(a[i]) - 1;
            if (a[idx] < 0) res.add(idx + 1);
            else a[idx] = -a[idx];
        }
        return res;
    }

    /** Majority element (> n/2) - Boyer-Moore voting O(n), O(1). */
    static int majority(int[] a) {
        int candidate = 0, count = 0;
        for (int x : a) {
            if (count == 0) candidate = x;
            count += x == candidate ? 1 : -1;
        }
        return candidate;
    }

    /** Best time to buy and sell stock once. */
    static int maxProfit(int[] prices) {
        int min = Integer.MAX_VALUE, profit = 0;
        for (int p : prices) {
            min = Math.min(min, p);
            profit = Math.max(profit, p - min);
        }
        return profit;
    }

    /** Product of array except self, no division. */
    static int[] productExceptSelf(int[] a) {
        int[] res = new int[a.length];
        res[0] = 1;
        for (int i = 1; i < a.length; i++) res[i] = res[i - 1] * a[i - 1];
        int right = 1;
        for (int i = a.length - 1; i >= 0; i--) { res[i] *= right; right *= a[i]; }
        return res;
    }

    /** Dutch national flag: sort 0s,1s,2s in one pass. */
    static void sort012(int[] a) {
        int low = 0, mid = 0, high = a.length - 1;
        while (mid <= high) {
            if (a[mid] == 0) { int t = a[low]; a[low++] = a[mid]; a[mid++] = t; }
            else if (a[mid] == 1) mid++;
            else { int t = a[high]; a[high--] = a[mid]; a[mid] = t; }
        }
    }

    /** Leaders: elements greater than all to their right. */
    static List<Integer> leaders(int[] a) {
        List<Integer> res = new ArrayList<>();
        int maxRight = Integer.MIN_VALUE;
        for (int i = a.length - 1; i >= 0; i--) {
            if (a[i] > maxRight) { res.add(0, a[i]); maxRight = a[i]; }
        }
        return res;
    }

    public static void main(String[] args) {
        title("Array Coding Problems");
        qa("Two Sum: indices of numbers adding to target (O(n) with HashMap).",
                "[2,7,11,15], 9 -> " + Arrays.toString(twoSum(new int[]{2, 7, 11, 15}, 9)));
        qa("Find the missing number in 1..n.", "[1,2,4,5,6] -> " + missingNumber(new int[]{1, 2, 4, 5, 6}, 6));
        qa("Second largest element in one pass.", "[12,35,1,10,34,1] -> " + secondLargest(new int[]{12, 35, 1, 10, 34, 1}));
        qa("Maximum subarray sum (Kadane).", "[-2,1,-3,4,-1,2,1,-5,4] -> " + maxSubarraySum(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}));
        int[] r = {1, 2, 3, 4, 5, 6, 7};
        rotate(r, 3);
        qa("Rotate array right by k=3.", Arrays.toString(r));
        int[] z = {0, 1, 0, 3, 12};
        moveZeros(z);
        qa("Move zeros to the end.", Arrays.toString(z));
        int[] d = {1, 1, 2, 3, 3, 3, 4};
        int len = removeDuplicatesSorted(d);
        qa("Remove duplicates from sorted array in-place.", Arrays.toString(Arrays.copyOf(d, len)));
        qa("Merge two sorted arrays.", Arrays.toString(mergeSorted(new int[]{1, 4, 7}, new int[]{2, 3, 8, 9})));
        qa("Find all duplicates (values 1..n).", findDuplicates(new int[]{4, 3, 2, 7, 8, 2, 3, 1}).toString());
        qa("Majority element (Boyer-Moore).", "[2,2,1,1,1,2,2] -> " + majority(new int[]{2, 2, 1, 1, 1, 2, 2}));
        qa("Best time to buy and sell stock.", "[7,1,5,3,6,4] -> " + maxProfit(new int[]{7, 1, 5, 3, 6, 4}));
        qa("Product of array except self.", Arrays.toString(productExceptSelf(new int[]{1, 2, 3, 4})));
        int[] f = {2, 0, 2, 1, 1, 0};
        sort012(f);
        qa("Sort 0s, 1s and 2s (Dutch national flag).", Arrays.toString(f));
        qa("Leaders in an array.", "[16,17,4,3,5,2] -> " + leaders(new int[]{16, 17, 4, 3, 5, 2}));
        qa("Find max and min in an array.", "[3,9,-2,7] -> max=" + Arrays.stream(new int[]{3, 9, -2, 7}).max().getAsInt()
                + " min=" + Arrays.stream(new int[]{3, 9, -2, 7}).min().getAsInt());
    }
}
