package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: capacity | op,op,... (enq <v>, deq, front, rear, size), for example: 3 | enq 10,enq 20,enq 30,deq,enq 40,front,rear";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution q1 = new Solution(3);
        assertThat(q1.enqueue(10)).as("Example 1: enqueue(10)").isTrue();
        assertThat(q1.enqueue(20)).as("Example 1: enqueue(20)").isTrue();
        assertThat(q1.enqueue(30)).as("Example 1: enqueue(30)").isTrue();
        assertThat(q1.enqueue(40)).as("Example 1: enqueue(40)").isFalse();
        assertThat(q1.peekRear()).as("Example 1: peekRear").isEqualTo(30);
        assertThat(q1.isFull()).as("Example 1: isFull").isTrue();

        assertThat(q1.dequeue()).as("Example 2: dequeue").isEqualTo(10);
        assertThat(q1.enqueue(40)).as("Example 2: enqueue(40)").isTrue();
        assertThat(q1.peekFront()).as("Example 2: peekFront").isEqualTo(20);
        assertThat(q1.peekRear()).as("Example 2: peekRear").isEqualTo(40);

        Solution q3 = new Solution(2);
        assertThat(q3.isEmpty()).as("Example 3: isEmpty").isTrue();
        assertThat(q3.peekFront()).as("Example 3: peekFront").isNull();
        assertThat(q3.peekRear()).as("Example 3: peekRear").isNull();
        assertThat(q3.dequeue()).as("Example 3: dequeue").isNull();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        List<String> outputs = new ArrayList<>();
        try {
            String[] parts = input.split("\\|", -1);
            if (parts.length != 2) {
                throw new IllegalArgumentException("expected capacity | ops");
            }
            int capacity = Integer.parseInt(parts[0].trim());
            Solution queue = new Solution(capacity);
            for (String raw : parts[1].split(",")) {
                String op = raw.trim();
                if (op.isEmpty()) {
                    continue;
                }
                if (op.startsWith("enq ")) {
                    int val = Integer.parseInt(op.substring(4).trim());
                    outputs.add("enq(" + val + ")=" + queue.enqueue(val));
                } else if (op.equals("deq")) {
                    outputs.add("deq=" + queue.dequeue());
                } else if (op.equals("front")) {
                    outputs.add("front=" + queue.peekFront());
                } else if (op.equals("rear")) {
                    outputs.add("rear=" + queue.peekRear());
                } else if (op.equals("size")) {
                    outputs.add("size=" + queue.size());
                } else {
                    throw new IllegalArgumentException("unknown op: " + op);
                }
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println(String.join(", ", outputs));
    }
}
