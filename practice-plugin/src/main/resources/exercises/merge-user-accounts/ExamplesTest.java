package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        List<List<String>> accounts = List.of(
                List.of("Ana", "a@x", "b@x"),
                List.of("Ana", "b@x", "c@x"),
                List.of("Ana", "d@x"));
        assertThat(Solution.mergeAccounts(accounts)).containsExactly(
                List.of("Ana", "a@x", "b@x", "c@x"),
                List.of("Ana", "d@x"));
    }

    @Test
    void example2() {
        assertThat(Solution.mergeAccounts(List.of(List.of("Bob", "x@y"))))
                .containsExactly(List.of("Bob", "x@y"));
    }

    @Test
    void example3() {
        assertThat(Solution.mergeAccounts(List.of())).isEmpty();
    }
}
