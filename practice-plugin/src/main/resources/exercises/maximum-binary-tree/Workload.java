package com.jinloes.practice;
import java.util.*;

final class Workload {
    static final String UNIT = "values";
    static final int[] SIZES = {2000, 4000, 8000, 16000};

    private Workload() {}

    static Object prepare(int size) {
        int[] values = new int[size];
        for (int i = 0; i < size; i++) values[i] = i;
        Random random = new Random(7L + size);
        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = values[i];
            values[i] = values[j];
            values[j] = t;
        }
        return values;
    }

    static void run(Object state) {
        int[] values = (int[]) state;
        if (Solution.buildMaxTree(values).value != values.length - 1) throw new IllegalStateException();
    }

    static int units(int size) {
        return 1;
    }
}
