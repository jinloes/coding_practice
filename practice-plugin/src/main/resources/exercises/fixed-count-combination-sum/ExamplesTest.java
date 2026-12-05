package com.jinloes.practice;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void threeDigitsSummingToSeven() {
        assertThat(Solution.digitCombinations(3, 7)).as("digitCombinations(3, 7)").containsExactly(List.of(1, 2, 4));
    }

    @Test
    void threeDigitsSummingToNine() {
        assertThat(Solution.digitCombinations(3, 9)).as("digitCombinations(3, 9)")
                .containsExactly(List.of(1, 2, 6), List.of(1, 3, 5), List.of(2, 3, 4));
    }

    @Test
    void impossibleTargetIsEmpty() {
        assertThat(Solution.digitCombinations(4, 1)).as("digitCombinations(4, 1)").isEmpty();
    }
}
