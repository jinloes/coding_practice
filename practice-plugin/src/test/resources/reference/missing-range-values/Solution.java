package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    public static List<Integer> findMissing(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        for (int i = 0; i < numbers.length; i++) {
            int index = Math.abs(numbers[i]) - 1;
            if (numbers[index] > 0) {
                numbers[index] = -numbers[index];
            }
        }
        List<Integer> missing = new ArrayList<>();
        for (int i = 0; i < numbers.length; i++) {
            if (numbers[i] > 0) {
                missing.add(i + 1);
            }
        }
        return missing;
    }
}
