package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the sorted letters followed by the target letter, for example: [c, f, j] a";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        char[] letters = {'c', 'f', 'j'};
        assertThat(Solution.nextLetter(letters, 'a'))
                .as("Example 1: nextLetter([c, f, j], a)").isEqualTo('c');
        assertThat(Solution.nextLetter(letters, 'c'))
                .as("Example 2: nextLetter([c, f, j], c)").isEqualTo('f');
        assertThat(Solution.nextLetter(letters, 'j'))
                .as("Example 3: nextLetter([c, f, j], j)").isEqualTo('c');
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String cleaned = input.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) {
            System.out.println("Expected letters and a target. " + USAGE);
            return;
        }
        String[] parts = cleaned.split("\\s+");
        if (parts.length < 2) {
            System.out.println("Expected letters and a target. " + USAGE);
            return;
        }
        char[] letters = new char[parts.length - 1];
        for (int i = 0; i < letters.length; i++) {
            if (parts[i].length() != 1) {
                System.out.println("Each letter must be a single character. " + USAGE);
                return;
            }
            letters[i] = parts[i].charAt(0);
        }
        String last = parts[parts.length - 1];
        if (last.length() != 1) {
            System.out.println("The target must be a single character. " + USAGE);
            return;
        }
        System.out.println("nextLetter(" + new String(letters) + ", " + last + ") = "
                + Solution.nextLetter(letters, last.charAt(0)));
    }
}
