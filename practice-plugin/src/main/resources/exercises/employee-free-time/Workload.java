package com.jinloes.practice;
import java.util.*;

final class Workload {
    static final String UNIT = "intervals";
    static final int[] SIZES = {1000, 2000, 4000, 8000};
    private static final int PEOPLE = 10;

    private Workload() {}

    static Object prepare(int size) {
        int blocks = size / PEOPLE;
        List<List<int[]>> schedules = new ArrayList<>();
        for (int person = 0; person < PEOPLE; person++) {
            List<int[]> intervals = new ArrayList<>();
            for (int b = 0; b < blocks; b++) intervals.add(new int[] {12 * b + person, 12 * b + person + 1});
            schedules.add(intervals);
        }
        return schedules;
    }

    @SuppressWarnings("unchecked")
    static void run(Object state) {
        List<List<int[]>> schedules = (List<List<int[]>>) state;
        int blocks = schedules.get(0).size();
        if (Solution.commonFreeTime(schedules).size() != blocks - 1) throw new IllegalStateException();
    }

    static int units(int size) {
        return 1;
    }
}
