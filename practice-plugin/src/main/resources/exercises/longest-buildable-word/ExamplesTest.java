package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    private final Solution solution = new Solution();

    @Test
    void chainOfGrowingPrefixes() {
        assertThat(solution.longestWord(new String[]{"w", "wo", "wor", "worl", "world"})).isEqualTo("world");
    }

    @Test
    void lengthTieGoesToSmallerWord() {
        assertThat(solution.longestWord(new String[]{"a", "banana", "app", "appl", "ap", "apply", "apple"}))
                .isEqualTo("apple");
    }

    @Test
    void noBuildableWordReturnsEmpty() {
        assertThat(solution.longestWord(new String[]{"cat", "dog"})).isEmpty();
    }
}
