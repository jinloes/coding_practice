package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2048, 4096, 16384, 32768};
    private static final int WINDOW = 256;

    private Workload() {
    }

    private record State(int[] numbers) {
    }

    static Object prepare(int size) {
        int[] numbers = new int[size];
        for (int i = 0; i < size; i++) {
            numbers[i] = i;
        }
        return new State(numbers);
    }

    static void run(Object state) {
        int[] numbers = ((State) state).numbers();
        double[] result = new Solution().medianSlidingWindow(numbers, WINDOW);
        if (result.length != numbers.length - WINDOW + 1) {
            throw new IllegalStateException("wrong result length");
        }
        for (int i = 0; i < result.length; i++) {
            if (result[i] != i + (WINDOW - 1) / 2.0) {
                throw new IllegalStateException("wrong median at " + i);
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
