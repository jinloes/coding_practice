package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void mergesTransitiveChainAcrossThreeAccountsAndDeduplicatesEmails() {
        List<List<String>> accounts = List.of(
                List.of("Sam", "c@x", "b@x"),
                List.of("Sam", "d@x", "e@x"),
                List.of("Sam", "a@x", "b@x", "d@x"));
        assertThat(Solution.mergeAccounts(accounts))
                .containsExactly(List.of("Sam", "a@x", "b@x", "c@x", "d@x", "e@x"));
    }

    @Test
    void keepsDistinctPeopleWithSameNameSeparate() {
        List<List<String>> accounts = List.of(
                List.of("Lee", "z@x"),
                List.of("Lee", "a@x"));
        assertThat(Solution.mergeAccounts(accounts)).containsExactly(
                List.of("Lee", "a@x"),
                List.of("Lee", "z@x"));
    }
}
