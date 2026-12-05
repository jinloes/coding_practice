package com.jinloes.practice;

/**
 * Scaling workload for Rotated Array Search With Duplicates. Input construction happens in
 * prepare, outside the timed region. Values repeat at most twice so the search stays logarithmic.
 */
final class Workload {
    static final String UNIT = "query";
    static final int[] SIZES = {20_000, 40_000, 80_000, 160_000, 320_000};

    private Workload() {}

    static Object prepare(int size) {
        int shift = size / 3;
        int[] rotated = new int[size];
        for (int i = 0; i < size; i++) {
            rotated[i] = ((i + shift) % size) / 2;
        }
        return rotated;
    }

    static void run(Object state) {
        int[] numbers = (int[]) state;
        int size = numbers.length;
        for (int i = 0; i < size; i++) {
            if (!Solution.contains(numbers, numbers[i])) {
                throw new IllegalStateException("Expected to find " + numbers[i]);
            }
        }
    }

    static int units(int size) {
        return size;
    }
}
