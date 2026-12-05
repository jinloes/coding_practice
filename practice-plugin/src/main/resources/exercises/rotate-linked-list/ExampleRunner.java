package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the list values, a semicolon, then the step count, for example: [1, 2, 3, 4, 5]; 2";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(collect(Solution.rotateRight(build(1, 2, 3, 4, 5), 2))).as("Example 1").hasToString("[4, 5, 1, 2, 3]");
        assertThat(collect(Solution.rotateRight(build(0, 1, 2), 4))).as("Example 2").hasToString("[2, 0, 1]");
        assertThat(Solution.rotateRight(null, 3)).as("Example 3").isNull();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] values;
        int steps;
        try {
            String[] parts = input.split(";");
            if (parts.length != 2) {
                throw new NumberFormatException("expected two parts");
            }
            values = parseInts(parts[0]);
            steps = Integer.parseInt(parts[1].trim());
            if (steps < 0) {
                throw new NumberFormatException("negative steps");
            }
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("rotateRight(" + input + ") = " + collect(Solution.rotateRight(build(values), steps)));
    }

    private static Solution.ListNode build(int... values) {
        Solution.ListNode head = null;
        for (int i = values.length - 1; i >= 0; i--) {
            Solution.ListNode node = new Solution.ListNode(values[i]);
            node.next = head;
            head = node;
        }
        return head;
    }

    private static List<Integer> collect(Solution.ListNode head) {
        List<Integer> values = new ArrayList<>();
        for (Solution.ListNode node = head; node != null && values.size() <= 1000; node = node.next) {
            values.add(node.value);
        }
        return values;
    }

    private static int[] parseInts(String input) {
        String cleaned = input.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) {
            return new int[0];
        }
        String[] tokens = cleaned.split("\\s+");
        int[] values = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            values[i] = Integer.parseInt(tokens[i]);
        }
        return values;
    }
}
