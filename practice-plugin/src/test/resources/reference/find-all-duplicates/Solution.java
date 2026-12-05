package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    public static List<Integer> findDuplicates(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        int n = numbers.length;
        for (int i = 0; i < n; i++) {
            numbers[(numbers[i] - 1) % n] += n;
        }
        List<Integer> duplicates = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (numbers[i] > 2 * n) {
                duplicates.add(i + 1);
            }
        }
        return duplicates;
    }
}
