package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2048, 4096, 8192, 16384, 32768};

    private Workload() {
    }

    private record State(String text, int k) {
    }

    static Object prepare(int size) {
        StringBuilder builder = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            builder.append((char) ('a' + i % 5));
        }
        return new State(builder.toString(), 3);
    }

    static void run(Object state) {
        State input = (State) state;
        String result = new Solution().rearrange(input.text(), input.k());
        if (result.length() != input.text().length()) {
            throw new IllegalStateException("expected a rearrangement of length " + input.text().length());
        }
        for (int i = 0; i + 1 < result.length(); i += 97) {
            for (int j = i + 1; j < Math.min(result.length(), i + 3); j++) {
                if (result.charAt(i) == result.charAt(j)) {
                    throw new IllegalStateException("equal letters too close at " + i);
                }
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
