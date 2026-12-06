package com.jinloes.practice;

import java.util.Random;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {256, 512, 1024, 2048, 4096};

    private Workload() {
    }

    private record State(String[] words, String[] prefixes, String[] suffixes, int[] minimums) {
    }

    static Object prepare(int size) {
        Random random = new Random(size);
        String[] words = new String[size];
        for (int i = 0; i < size; i++) {
            StringBuilder sb = new StringBuilder();
            int length = 3 + random.nextInt(6);
            for (int j = 0; j < length; j++) {
                sb.append((char) ('a' + random.nextInt(26)));
            }
            words[i] = sb.toString();
        }
        int queries = size;
        String[] prefixes = new String[queries];
        String[] suffixes = new String[queries];
        int[] minimums = new int[queries];
        for (int q = 0; q < queries; q++) {
            int index = random.nextInt(size);
            String w = words[index];
            prefixes[q] = w.substring(0, 1 + random.nextInt(w.length()));
            suffixes[q] = w.substring(w.length() - 1 - random.nextInt(w.length()));
            minimums[q] = index;
        }
        return new State(words, prefixes, suffixes, minimums);
    }

    static void run(Object state) {
        State s = (State) state;
        Solution solution = new Solution(s.words());
        for (int q = 0; q < s.prefixes().length; q++) {
            if (solution.find(s.prefixes()[q], s.suffixes()[q]) < s.minimums()[q]) {
                throw new IllegalStateException("Wrong result");
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
