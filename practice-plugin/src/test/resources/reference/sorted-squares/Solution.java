package com.jinloes.practice;

public class Solution {
    public static int[] sortedSquares(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        int[] result = new int[numbers.length];
        int left = 0;
        int right = numbers.length - 1;
        for (int write = result.length - 1; write >= 0; write--) {
            int leftSquare = numbers[left] * numbers[left];
            int rightSquare = numbers[right] * numbers[right];
            if (leftSquare > rightSquare) {
                result[write] = leftSquare;
                left++;
            } else {
                result[write] = rightSquare;
                right--;
            }
        }
        return result;
    }
}
