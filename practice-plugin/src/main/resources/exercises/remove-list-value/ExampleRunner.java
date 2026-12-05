package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the list values, a semicolon, then the target value, for example: [1, 2, 6, 3, 6]; 6";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(collect(Solution.removeValue(build(1, 2, 6, 3, 6), 6))).as("Example 1").hasToString("[1, 2, 3]");
        assertThat(Solution.removeValue(build(7, 7, 7), 7)).as("Example 2").isNull();
        assertThat(Solution.removeValue(null, 1)).as("Example 3").isNull();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] values;
        int target;
        try {
            String[] parts = input.split(";");
            if (parts.length != 2) {
                throw new NumberFormatException("expected two parts");
            }
            values = parseInts(parts[0]);
            target = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("removeValue(" + input + ") = " + collect(Solution.removeValue(build(values), target)));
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
