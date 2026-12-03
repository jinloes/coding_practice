package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: list values, for example: [1, 2, 3, 4, 5]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.middleNode(build(new int[]{1, 2, 3, 4, 5})).value).as("Example 1").isEqualTo(3);
        assertThat(Solution.middleNode(build(new int[]{1, 2, 3, 4, 5, 6})).value).as("Example 2").isEqualTo(4);
        assertThat(Solution.middleNode(build(new int[]{7})).value).as("Example 3").isEqualTo(7);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String cleaned = input.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) {
            System.out.println("middleNode([]) = null");
            return;
        }
        try {
            String[] tokens = cleaned.split("\\s+");
            int[] values = new int[tokens.length];
            for (int i = 0; i < tokens.length; i++) {
                values[i] = Integer.parseInt(tokens[i]);
            }
            Solution.ListNode mid = Solution.middleNode(build(values));
            System.out.println("middleNode = " + (mid == null ? "null" : mid.value));
        } catch (NumberFormatException exception) {
            System.out.println(USAGE);
        }
    }

    private static Solution.ListNode build(int[] values) {
        Solution.ListNode dummy = new Solution.ListNode(0);
        Solution.ListNode tail = dummy;
        for (int v : values) {
            tail.next = new Solution.ListNode(v);
            tail = tail.next;
        }
        return dummy.next;
    }
}
