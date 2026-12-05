package com.jinloes.practice;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: one group per person, each a list of [start, end] pairs, for example: [[[1, 3], [6, 7]], [[2, 4]], [[2, 5], [9, 12]]]";

    private ExampleRunner() {}

    public static void main(String[] args) {
        if (args.length > 0) { runInput(String.join(" ", args).trim()); return; }
        {
            assertThat(show(Solution.commonFreeTime(List.of(p(1, 3, 6, 7), p(2, 4), p(2, 5, 9, 12))))).isEqualTo("[[5, 6], [7, 9]]");
        }
        {
            assertThat(show(Solution.commonFreeTime(List.of(p(1, 2), p(2, 3))))).isEqualTo("[]");
        }
        {
            assertThat(show(Solution.commonFreeTime(List.of(p(4, 5))))).isEqualTo("[]");
        }
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            System.out.println("commonFreeTime = " + Arrays.deepToString(Solution.commonFreeTime(parseSchedules(input)).toArray()));
        } catch (RuntimeException e) {
            System.out.println("Could not read input. " + USAGE);
        }
    }

    private static List<int[]> p(int... flat) {
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < flat.length; i += 2) out.add(new int[] {flat[i], flat[i + 1]});
        return out;
    }

    private static String show(List<int[]> intervals) {
        return Arrays.deepToString(intervals.toArray());
    }

    private static List<List<int[]>> parseSchedules(String text) {
        List<List<int[]>> people = new ArrayList<>();
        List<int[]> person = null;
        int[] pair = null;
        int count = 0;
        int depth = 0;
        StringBuilder num = new StringBuilder();
        for (int i = 0; i <= text.length(); i++) {
            char c = i < text.length() ? text.charAt(i) : ' ';
            if (c == '-' || Character.isDigit(c)) { num.append(c); continue; }
            if (num.length() > 0) {
                if (depth != 3 || count >= 2) throw new IllegalArgumentException("bad number");
                pair[count++] = Integer.parseInt(num.toString());
                num.setLength(0);
            }
            if (c == '[') {
                depth++;
                if (depth == 2) { person = new ArrayList<>(); people.add(person); }
                else if (depth == 3) { pair = new int[2]; count = 0; }
                else if (depth != 1) throw new IllegalArgumentException("bad depth");
            } else if (c == ']') {
                if (depth == 3) { if (count != 2) throw new IllegalArgumentException("bad pair"); person.add(pair); }
                depth--;
                if (depth < 0) throw new IllegalArgumentException("bad depth");
            } else if (c != ',' && !Character.isWhitespace(c)) {
                throw new IllegalArgumentException("bad character");
            }
        }
        if (depth != 0 || people.isEmpty() && !text.trim().equals("[]")) throw new IllegalArgumentException("bad shape");
        return people;
    }
}
