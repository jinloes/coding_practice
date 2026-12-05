package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: words|prefix/suffix queries, for example: apple,apply,ample|ap/le;ap/ly;b/e";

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
        if (!input.matches("[a-z]+(,[a-z]+)*\\|([a-z]*/[a-z]*)(;[a-z]*/[a-z]*)*")) {
            System.out.println(USAGE);
            return;
        }
        String[] parts = input.split("\\|");
        Solution solution = new Solution(parts[0].split(","));
        List<Integer> results = new ArrayList<>();
        for (String query : parts[1].split(";", -1)) {
            String[] pair = query.split("/", -1);
            results.add(solution.find(pair[0], pair[1]));
        }
        System.out.println(results);
    }

    private static void runExamples() {
        String[] words = {"apple", "apply", "ample"};
        Solution solution = new Solution(words);
        assertThat(solution.find("a", "e")).isEqualTo(2);
        assertThat(solution.find("ap", "ly")).isEqualTo(1);
        assertThat(solution.find("b", "e")).isEqualTo(-1);
        System.out.println("Examples passed: 3");
    }
}
