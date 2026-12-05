package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: the list values in order, for example: [1, 2, 2, 1]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.isPalindrome(build(1, 2, 2, 1))).as("Example 1").isTrue();
        assertThat(Solution.isPalindrome(build(1, 2, 3))).as("Example 2").isFalse();
        assertThat(Solution.isPalindrome(null)).as("Example 3").isTrue();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] values;
        try {
            values = parseInts(input);
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("isPalindrome(" + input + ") = " + Solution.isPalindrome(build(values)));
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
