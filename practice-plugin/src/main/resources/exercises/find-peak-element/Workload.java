package com.jinloes.practice;

/**
 * Scaling workload for Find Peak Element. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "query";
    static final int[] SIZES = {20_000, 40_000, 80_000, 160_000, 320_000};

    private Workload() {}

    static Object prepare(int size) {
        int[] numbers = new int[size];
        int peak = size * 2 / 3;
        for (int i = 0; i < size; i++) {
            numbers[i] = i <= peak ? i : 2 * peak - i;
        }
        return numbers;
    }

    static void run(Object state) {
        int[] numbers = (int[]) state;
        int size = numbers.length;
        for (int i = 0; i < size; i++) {
            int index = Solution.findPeak(numbers);
            boolean leftOk = index == 0 || numbers[index] > numbers[index - 1];
            boolean rightOk = index == size - 1 || numbers[index] > numbers[index + 1];
            if (!leftOk || !rightOk) {
                throw new IllegalStateException("Index " + index + " is not a peak");
            }
        }
    }

    static int units(int size) {
        return size;
    }
}
