package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {1024, 2048, 4096, 8192, 16384};

    private Workload() {
    }

    private record State(String[] words, String expected) {
    }

    static Object prepare(int size) {
        String[] words = new String[size];
        String best = "";
        for (int i = 0; i < size; i++) {
            String word = Integer.toString(i + 1, 26);
            words[size - 1 - i] = word;
        }
        // Every base-26 numeral 1..size has all its prefixes present only when the prefix numeral is <= size.
        java.util.Set<String> set = new java.util.HashSet<>(java.util.Arrays.asList(words));
        for (String word : words) {
            boolean ok = true;
            for (int len = 1; len < word.length() && ok; len++) {
                ok = set.contains(word.substring(0, len));
            }
            if (ok && (word.length() > best.length()
                    || (word.length() == best.length() && word.compareTo(best) < 0))) {
                best = word;
            }
        }
        return new State(words, best);
    }

    static void run(Object state) {
        State s = (State) state;
        if (!new Solution().longestWord(s.words()).equals(s.expected())) {
            throw new IllegalStateException("Unexpected longest word");
        }
    }

    static int units(int size) {
        return 1;
    }
}
