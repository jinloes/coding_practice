package com.jinloes.practice;

import java.util.List;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {1000, 10000, 100000, 400000};

    private Workload() {
    }

    private record State(int[] first, int[] second, int k) {
    }

    static Object prepare(int size) {
        int[] first = new int[size];
        int[] second = new int[size];
        for (int i = 0; i < size; i++) {
            first[i] = i * 3;
            second[i] = i * 2;
        }
        return new State(first, second, Math.min(size, 2000));
    }

    static void run(Object state) {
        State input = (State) state;
        List<int[]> result = new Solution().smallestPairs(input.first(), input.second(), input.k());
        if (result.size() != input.k()) {
            throw new IllegalStateException("expected " + input.k() + " pairs");
        }
        long previous = Long.MIN_VALUE;
        for (int[] pair : result) {
            long sum = (long) pair[0] + pair[1];
            if (sum < previous) {
                throw new IllegalStateException("pairs are not ordered by sum");
            }
            previous = sum;
        }
        int[] smallest = result.get(0);
        if (smallest[0] != 0 || smallest[1] != 0) {
            throw new IllegalStateException("expected [0, 0] first");
        }
    }

    static int units(int size) {
        return 1;
    }
}
