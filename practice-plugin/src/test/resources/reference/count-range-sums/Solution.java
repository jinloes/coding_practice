package com.jinloes.practice;

public class Solution {
    public static long countRangeSums(int[] numbers, long lower, long upper) {
        if (numbers == null || numbers.length == 0 || numbers.length > 100_000 || lower > upper) {
            throw new IllegalArgumentException("invalid input");
        }
        int n = numbers.length;
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + numbers[i];
        }
        return sort(prefix, new long[n + 1], 0, n + 1, lower, upper);
    }

    private static long sort(long[] a, long[] buffer, int from, int to, long lower, long upper) {
        if (to - from <= 1) {
            return 0;
        }
        int mid = (from + to) >>> 1;
        long count = sort(a, buffer, from, mid, lower, upper) + sort(a, buffer, mid, to, lower, upper);
        int lo = mid;
        int hi = mid;
        for (int i = from; i < mid; i++) {
            while (lo < to && a[lo] - a[i] < lower) {
                lo++;
            }
            while (hi < to && a[hi] - a[i] <= upper) {
                hi++;
            }
            count += hi - lo;
        }
        int left = from;
        int right = mid;
        int k = from;
        while (left < mid && right < to) {
            buffer[k++] = a[left] <= a[right] ? a[left++] : a[right++];
        }
        while (left < mid) {
            buffer[k++] = a[left++];
        }
        while (right < to) {
            buffer[k++] = a[right++];
        }
        System.arraycopy(buffer, from, a, from, to - from);
        return count;
    }
}
