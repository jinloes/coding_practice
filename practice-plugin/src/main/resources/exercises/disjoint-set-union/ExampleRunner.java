package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: count | op,op,... (union a b, conn a b, size x, count), for example: 5 | union 0 1,union 1 2,conn 0 2,size 2,count";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution d1 = new Solution(5);
        assertThat(d1.union(0, 1)).as("Example 1: union(0, 1)").isTrue();
        assertThat(d1.union(1, 2)).as("Example 1: union(1, 2)").isTrue();
        assertThat(d1.connected(0, 2)).as("Example 1: connected(0, 2)").isTrue();
        assertThat(d1.componentSize(2)).as("Example 1: componentSize(2)").isEqualTo(3);
        assertThat(d1.componentCount()).as("Example 1: componentCount").isEqualTo(3);

        assertThat(d1.union(0, 2)).as("Example 2: redundant union").isFalse();
        assertThat(d1.componentCount()).as("Example 2: componentCount").isEqualTo(3);
        assertThat(d1.connected(0, 4)).as("Example 2: connected(0, 4)").isFalse();

        Solution d3 = new Solution(4);
        assertThat(d3.union(0, 1)).as("Example 3: union(0, 1)").isTrue();
        assertThat(d3.union(2, 3)).as("Example 3: union(2, 3)").isTrue();
        assertThat(d3.union(1, 3)).as("Example 3: union(1, 3)").isTrue();
        assertThat(d3.componentSize(0)).as("Example 3: componentSize(0)").isEqualTo(4);
        assertThat(d3.componentCount()).as("Example 3: componentCount").isEqualTo(1);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        List<String> out = new ArrayList<>();
        try {
            String[] parts = input.split("\\|", -1);
            if (parts.length != 2) {
                throw new IllegalArgumentException("expected count | ops");
            }
            Solution dsu = new Solution(Integer.parseInt(parts[0].trim()));
            for (String raw : parts[1].split(",")) {
                String op = raw.trim();
                if (op.isEmpty()) {
                    continue;
                }
                String[] tokens = op.split("\\s+");
                switch (tokens[0]) {
                    case "union" -> {
                        if (tokens.length != 3) {
                            throw new IllegalArgumentException("bad union");
                        }
                        int a = Integer.parseInt(tokens[1]);
                        int b = Integer.parseInt(tokens[2]);
                        out.add("union(" + a + "," + b + ")=" + dsu.union(a, b));
                    }
                    case "conn" -> {
                        if (tokens.length != 3) {
                            throw new IllegalArgumentException("bad conn");
                        }
                        int a = Integer.parseInt(tokens[1]);
                        int b = Integer.parseInt(tokens[2]);
                        out.add("conn(" + a + "," + b + ")=" + dsu.connected(a, b));
                    }
                    case "size" -> {
                        if (tokens.length != 2) {
                            throw new IllegalArgumentException("bad size");
                        }
                        int x = Integer.parseInt(tokens[1]);
                        out.add("size(" + x + ")=" + dsu.componentSize(x));
                    }
                    case "count" -> out.add("count=" + dsu.componentCount());
                    default -> throw new IllegalArgumentException("unknown op: " + op);
                }
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println(String.join(", ", out));
    }
}
