package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {512, 1024, 2048, 4096, 8192};

    private Workload() {
    }

    private record State(String[] words, int expected) {
    }

    static Object prepare(int size) {
        int half = size / 2;
        String[] words = new String[size];
        for (int i = 0; i < half; i++) {
            words[i] = encode(i);
        }
        for (int i = 0; i < half; i++) {
            words[half + i] = words[i] + words[(i + 1) % half];
        }
        return new State(words, half);
    }

    private static String encode(int value) {
        char[] chars = new char[4];
        int v = value;
        for (int i = 3; i >= 0; i--) {
            chars[i] = (char) ('a' + (v % 26));
            v /= 26;
        }
        return new String(chars);
    }

    static void run(Object state) {
        State s = (State) state;
        if (new Solution().findConcatenated(s.words()).size() != s.expected()) {
            throw new IllegalStateException("Wrong result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
