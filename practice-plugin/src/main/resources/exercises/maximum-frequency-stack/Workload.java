package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {1000, 10000, 100000, 400000};

    private Workload() {
    }

    private record State(int size) {
    }

    static Object prepare(int size) {
        return new State(size);
    }

    static void run(Object state) {
        int size = ((State) state).size();
        Solution stack = new Solution();
        for (int i = 0; i < size; i++) {
            stack.push(i % 50);
        }
        if (stack.pop() != (size - 1) % 50) {
            throw new IllegalStateException("unexpected pop");
        }
        for (int i = 1; i < size; i++) {
            stack.pop();
        }
    }

    static int units(int size) {
        return 2 * size;
    }
}
