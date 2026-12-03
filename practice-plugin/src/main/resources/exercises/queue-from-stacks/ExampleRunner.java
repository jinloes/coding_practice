package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: comma-separated ops (push <n>, pop, peek, empty), for example: push 1, push 2, peek, pop, empty";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution q1 = new Solution();
        q1.push(1);
        q1.push(2);
        assertThat(q1.peek()).as("Example 1 peek").isEqualTo(1);
        assertThat(q1.pop()).as("Example 1 pop").isEqualTo(1);
        assertThat(q1.isEmpty()).as("Example 1 empty").isFalse();

        Solution q2 = new Solution();
        q2.push(5);
        assertThat(q2.pop()).as("Example 2 pop").isEqualTo(5);
        assertThat(q2.isEmpty()).as("Example 2 empty").isTrue();

        Solution q3 = new Solution();
        q3.push(1);
        q3.push(2);
        assertThat(q3.pop()).as("Example 3 first pop").isEqualTo(1);
        q3.push(3);
        assertThat(q3.pop()).as("Example 3 second pop").isEqualTo(2);
        assertThat(q3.pop()).as("Example 3 third pop").isEqualTo(3);

        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        if (input.isEmpty()) {
            System.out.println(USAGE);
            return;
        }
        Solution queue = new Solution();
        List<String> outputs = new ArrayList<>();
        try {
            for (String raw : input.split(",")) {
                String op = raw.trim();
                if (op.startsWith("push ")) {
                    queue.push(Integer.parseInt(op.substring(5).trim()));
                } else if ("pop".equals(op)) {
                    outputs.add(Integer.toString(queue.pop()));
                } else if ("peek".equals(op)) {
                    outputs.add(Integer.toString(queue.peek()));
                } else if ("empty".equals(op)) {
                    outputs.add(Boolean.toString(queue.isEmpty()));
                } else {
                    System.out.println("Unknown operation '" + op + "'. " + USAGE);
                    return;
                }
            }
        } catch (RuntimeException exception) {
            System.out.println("Could not run '" + input + "': " + exception.getMessage() + ". " + USAGE);
            return;
        }
        System.out.println(outputs);
    }
}
