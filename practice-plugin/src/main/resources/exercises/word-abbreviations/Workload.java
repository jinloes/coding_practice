package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

/**
 * Scaling workload for Generalized Word Abbreviations. One fixed word is abbreviated "size" times
 * and every result list is kept; time and retained output grow linearly with size.
 */
final class Workload {
    static final String UNIT = "run";
    static final int[] SIZES = {16, 32, 64, 128, 256};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int repeats = (Integer) state;
        List<List<String>> results = new ArrayList<>(repeats);
        for (int i = 0; i < repeats; i++) {
            results.add(Solution.abbreviations("scaling"));
        }
        for (List<String> list : results) {
            if (list.size() != 128) {
                throw new IllegalStateException("Unexpected abbreviation count");
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
