package com.jinloes.practice;

public class Solution {
    public static boolean contains(int[] numbers, int target) {
        int lo = 0;
        int hi = numbers.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (numbers[mid] == target) {
                return true;
            }
            if (numbers[lo] == numbers[mid] && numbers[mid] == numbers[hi]) {
                lo++;
                hi--;
            } else if (numbers[lo] <= numbers[mid]) {
                if (numbers[lo] <= target && target < numbers[mid]) {
                    hi = mid - 1;
                } else {
                    lo = mid + 1;
                }
            } else {
                if (numbers[mid] < target && target <= numbers[hi]) {
                    lo = mid + 1;
                } else {
                    hi = mid - 1;
                }
            }
        }
        return false;
    }
}
