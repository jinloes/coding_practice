package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public final class ExampleRunner {
    private static final String USAGE = "Input: operations separated by commas, for example: push 5, push 7, push 5, pop, pop";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        runExamples();
    }

    private static void runInput(String input) {
        String[] operations = input.trim().split(",");
        Solution stack = new Solution();
        StringBuilder popped = new StringBuilder();
        try {
            for (String raw : operations) {
                String[] tokens = raw.trim().split("\\s+");
                if (tokens.length == 2 && tokens[0].equals("push")) {
                    stack.push(Integer.parseInt(tokens[1]));
                } else if (tokens.length == 1 && tokens[0].equals("pop")) {
                    if (popped.length() > 0) {
                        popped.append(", ");
                    }
                    popped.append(stack.pop());
                } else {
                    System.out.println(USAGE);
                    return;
                }
            }
        } catch (NumberFormatException | IllegalStateException e) {
            System.out.println(USAGE);
            return;
        }
        System.out.println(popped);
    }

    private static void runExamples() {
        Solution first = new Solution();
        for (int value : new int[]{5, 7, 5, 7, 4, 5}) {
            first.push(value);
        }
        assertThat(new int[]{first.pop(), first.pop(), first.pop(), first.pop()}).containsExactly(5, 7, 5, 4);
        assertThatThrownBy(() -> new Solution().pop()).isInstanceOf(IllegalStateException.class);
        Solution third = new Solution();
        third.push(1);
        third.push(2);
        third.push(2);
        assertThat(new int[]{third.pop(), third.pop(), third.pop()}).containsExactly(2, 2, 1);
        System.out.println("Examples passed: 3");
    }
}
