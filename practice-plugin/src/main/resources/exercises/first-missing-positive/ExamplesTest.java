package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void skipsNegativesAndFindsGap() {
        assertThat(Solution.firstMissingPositive(new int[]{3, 4, -1, 1})).isEqualTo(2);
    }

    @Test
    void returnsLengthPlusOneWhenFullRunPresent() {
        assertThat(Solution.firstMissingPositive(new int[]{1, 2, 0})).isEqualTo(3);
    }

    @Test
    void returnsOneWhenOneIsAbsent() {
        assertThat(Solution.firstMissingPositive(new int[]{7, 8, 9})).isEqualTo(1);
    }
}
