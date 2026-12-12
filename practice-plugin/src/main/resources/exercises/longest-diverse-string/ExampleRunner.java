package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: three non-negative integers a,b,c, for example: 1,1,7";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args));
            return;
        }
        assertValid(Solution.buildLongest(1, 1, 7), 1, 1, 7, 8);
        assertValid(Solution.buildLongest(7, 1, 0), 7, 1, 0, 5);
        assertValid(Solution.buildLongest(2, 2, 1), 2, 2, 1, 5);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            String[] parts = input.trim().split(",");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Expected 3 integers");
            }
            int a = Integer.parseInt(parts[0].trim());
            int b = Integer.parseInt(parts[1].trim());
            int c = Integer.parseInt(parts[2].trim());
            System.out.println(Solution.buildLongest(a, b, c));
        } catch (RuntimeException exception) {
            System.out.println(USAGE);
        }
    }

    private static void assertValid(String s, int a, int b, int c, int expectedLen) {
        assertThat(s).isNotNull().hasSize(expectedLen);
        assertThat(s).doesNotContain("aaa").doesNotContain("bbb").doesNotContain("ccc");
        long ca = s.chars().filter(ch -> ch == 'a').count();
        long cb = s.chars().filter(ch -> ch == 'b').count();
        long cc = s.chars().filter(ch -> ch == 'c').count();
        assertThat(ca).isLessThanOrEqualTo(a);
        assertThat(cb).isLessThanOrEqualTo(b);
        assertThat(cc).isLessThanOrEqualTo(c);
    }
}
