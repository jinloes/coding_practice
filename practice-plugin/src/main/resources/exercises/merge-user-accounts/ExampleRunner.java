package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: Name:email1,email2 | ... (or empty), for example: Ana:a@x,b@x | Ana:b@x,c@x | Ana:d@x";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.mergeAccounts(List.of(
                List.of("Ana", "a@x", "b@x"),
                List.of("Ana", "b@x", "c@x"),
                List.of("Ana", "d@x")))).as("Example 1").containsExactly(
                List.of("Ana", "a@x", "b@x", "c@x"),
                List.of("Ana", "d@x"));
        assertThat(Solution.mergeAccounts(List.of(List.of("Bob", "x@y"))))
                .as("Example 2").containsExactly(List.of("Bob", "x@y"));
        assertThat(Solution.mergeAccounts(List.of())).as("Example 3").isEmpty();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        if ("empty".equalsIgnoreCase(input)) {
            System.out.println(Solution.mergeAccounts(List.of()));
            return;
        }
        List<List<String>> accounts = new ArrayList<>();
        for (String chunk : input.split("\\|")) {
            String[] pair = chunk.trim().split(":", 2);
            if (pair.length != 2 || pair[0].isBlank() || pair[1].isBlank()) {
                System.out.println(USAGE);
                return;
            }
            List<String> row = new ArrayList<>();
            row.add(pair[0].trim());
            for (String email : pair[1].split(",")) {
                if (!email.isBlank()) {
                    row.add(email.trim());
                }
            }
            accounts.add(row);
        }
        System.out.println(Solution.mergeAccounts(accounts));
    }
}
