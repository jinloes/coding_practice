package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: [nums] | op,op,... (sum l r, set i v), for example: [1,3,5] | sum 0 2,set 1 2,sum 0 2";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution s1 = new Solution(new int[]{1, 3, 5});
        assertThat(s1.sumRange(0, 2)).as("Example 1: initial sum").isEqualTo(9L);
        s1.update(1, 2);
        assertThat(s1.sumRange(0, 2)).as("Example 1: updated sum").isEqualTo(8L);

        Solution s2 = new Solution(new int[]{-2, 4, -1, 7});
        assertThat(s2.sumRange(1, 3)).as("Example 2: initial sum").isEqualTo(10L);
        s2.update(2, 5);
        assertThat(s2.sumRange(0, 2)).as("Example 2: updated sum").isEqualTo(7L);

        Solution s3 = new Solution(new int[]{10});
        s3.update(0, -4);
        assertThat(s3.sumRange(0, 0)).as("Example 3: updated single element").isEqualTo(-4L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        List<String> out = new ArrayList<>();
        try {
            String[] parts = input.split("\\|", -1);
            if (parts.length != 2) {
                throw new IllegalArgumentException("expected [nums] | ops");
            }
            int[] nums = parseInts(parts[0].trim());
            Solution bit = new Solution(nums);
            for (String raw : parts[1].split(",")) {
                String op = raw.trim();
                if (op.isEmpty()) {
                    continue;
                }
                String[] tokens = op.split("\\s+");
                if (tokens.length != 3) {
                    throw new IllegalArgumentException("bad op: " + op);
                }
                int a = Integer.parseInt(tokens[1]);
                int b = Integer.parseInt(tokens[2]);
                if (tokens[0].equals("sum")) {
                    out.add("sum(" + a + "," + b + ")=" + bit.sumRange(a, b));
                } else if (tokens[0].equals("set")) {
                    bit.update(a, b);
                    out.add("set(" + a + "," + b + ")");
                } else {
                    throw new IllegalArgumentException("unknown op: " + tokens[0]);
                }
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println(String.join(", ", out));
    }

    private static int[] parseInts(String text) {
        String cleaned = text.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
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
