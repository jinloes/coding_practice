package com.jinloes.practice;

/** Scaling workload for Count of Range Sums: a repeating pattern of small signed values and a narrow range. */
final class Workload {
    static final String UNIT = "element";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {}

    static Object prepare(int size) {
        int[] numbers = new int[size];
        for (int i = 0; i < size; i++) {
            numbers[i] = (i * 7) % 11 - 5;
        }
        return numbers;
    }

    static void run(Object state) {
        int[] numbers = (int[]) state;
        long count = Solution.countRangeSums(numbers, -5, 5);
        long all = (long) numbers.length * (numbers.length + 1) / 2;
        if (count < 0 || count > all) {
            throw new IllegalStateException("Count out of bounds");
        }
    }

    static int units(int size) {
        return 1;
    }
}
