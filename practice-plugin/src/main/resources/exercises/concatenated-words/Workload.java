package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {50, 200, 500, 1000};

    private Workload() {
    }

    private record State(String[] words) {
    }

    static Object prepare(int size) {
        String[] words = new String[size];
        for (int i = 0; i < size; i++) {
            words[i] = "a".repeat(i + 1);
        }
        return new State(words);
    }

    static void run(Object state) {
        State s = (State) state;
        if (new Solution().findConcatenated(s.words()).size() != s.words().length - 1) {
            throw new IllegalStateException("Wrong result");
        }
    }

    static int units(int size) {
        return size;
    }
}
