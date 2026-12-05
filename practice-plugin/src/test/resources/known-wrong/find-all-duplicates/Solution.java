package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    public static List<Integer> findDuplicates(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        List<Integer> duplicates = new ArrayList<>();
        for (int value : numbers) {
            int index = Math.abs(value) - 1;
            if (numbers[index] < 0) {
                duplicates.add(Math.abs(value));
            } else {
                numbers[index] = -numbers[index];
            }
        }
        // Wrong: duplicates stay in discovery order instead of ascending order.
        return duplicates;
    }
}
