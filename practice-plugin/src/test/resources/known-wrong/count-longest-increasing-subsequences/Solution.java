package com.jinloes.practice;

public class Solution {
    /** Bug: overwrites the count on a tie instead of adding the predecessor's count. */
    public static long countLongest(int[] numbers) {
        if (numbers == null || numbers.length == 0 || numbers.length > 5000) {
            throw new IllegalArgumentException("numbers must have 1 to 5000 elements");
        }
        int n = numbers.length;
        int[] length = new int[n];
        long[] count = new long[n];
        int best = 0;
        long total = 0;
        for (int i = 0; i < n; i++) {
            length[i] = 1;
            count[i] = 1;
            for (int j = 0; j < i; j++) {
                if (numbers[j] < numbers[i]) {
                    if (length[j] + 1 > length[i]) {
                        length[i] = length[j] + 1;
                        count[i] = count[j];
                    } else if (length[j] + 1 == length[i]) {
                        count[i] = count[j];
                    }
                }
            }
            if (length[i] > best) {
                best = length[i];
                total = count[i];
            } else if (length[i] == best) {
                total += count[i];
            }
        }
        return total;
    }
}
